package com.snotradev.msunclasses.data.network

import com.fleeksoft.ksoup.Ksoup
import com.snotradev.msunclasses.data.models.DailySchedule
import com.snotradev.msunclasses.data.models.Lesson
import com.snotradev.msunclasses.data.models.Link
import com.snotradev.msunclasses.data.models.LinkGroup
import com.snotradev.msunclasses.data.models.SelectorData
import com.snotradev.msunclasses.data.models.SelectorOption
import com.snotradev.msunclasses.data.models.WeeklySchedule
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

class MSUNApi(private val client: HttpClient) {
    class BadHttpStatusCodeException(val code: Int): Exception("Bad HTTP response code! Code $code")

    companion object {
        const val MSUN_URL = "https://msun.ru"
        const val RASP = "/rasp"
        const val EXAM = "/rasp_exam/exam"
        const val RU = "/ru"
        private const val EDU_CADET = "/edu_cadet"
        private const val RASP2 = "/rasp2"
        private const val RASP2_DAY_COL = 0
        private const val RASP2_TIME_COL = 1
        private const val RASP2_CLASS_DATA_COL = 2
    }

    private suspend fun HttpClient.statusSafeRequest(block: HttpRequestBuilder.() -> Unit): HttpResponse {
        val request = this.request(block)
        if (request.status.value !in 200..299)
            throw BadHttpStatusCodeException(request.status.value)
        return request
    }

    suspend fun isWeekOdd(): Boolean{
        val response = client.statusSafeRequest {
            url("$MSUN_URL$RU")
        }
        return Ksoup.parse(response.bodyAsText()).selectFirst(".text-primary.text-uppercase") == null
    }

    suspend fun getRasp2(selectorRasp: String): WeeklySchedule {
        val response = client.statusSafeRequest {
            url("$MSUN_URL$RU$RASP2")
            contentType(ContentType.Application.FormUrlEncoded)
            setBody("selector_rasp=$selectorRasp")
            method = HttpMethod.Companion.Post
        }

        val rasp2Table = HTMLTableParser.Parse(response.bodyAsText())
        if (rasp2Table.isEmpty()) throw InvalidRaspSelector()

        val groupName = rasp2Table[0][2]?.text() ?: throw InvalidRasp2DataException()

        val trNums = mutableListOf<Int>()
        var trIndex = 2
        do {
            trNums.add(rasp2Table[trIndex][RASP2_DAY_COL]?.attribute("rowspan")?.value?.toInt()
                ?: throw NoRowspanException())
            trIndex += trNums.last()
        }while (trIndex < rasp2Table.size - 1)

        var dropIndex = 2
        val days = mutableListOf<DailySchedule>()
        trNums.forEach { trNum ->
            val classes = mutableListOf<Lesson>()

            var trIndex = dropIndex
            while (trIndex < dropIndex + trNum) {
                var oddData = ""
                var time = ""
                do {
                    oddData += "${rasp2Table[trIndex][RASP2_CLASS_DATA_COL]?.text()
                        ?: throw InvalidRasp2DataException()} "
                    time = rasp2Table[trIndex][RASP2_TIME_COL]?.text()
                        ?: throw InvalidRasp2DataException()
                    trIndex++
                }while ((rasp2Table[trIndex-1][RASP2_TIME_COL] === rasp2Table[trIndex][RASP2_TIME_COL]) || time.isEmpty())
                var evenData = ""
                var num = ""
                do {
                    evenData += "${rasp2Table[trIndex][RASP2_CLASS_DATA_COL]?.text()
                        ?: throw InvalidRasp2DataException()} "
                    num = rasp2Table[trIndex][RASP2_TIME_COL]?.text()
                        ?: throw InvalidRasp2DataException()
                    trIndex++
                }while ((rasp2Table[trIndex-1][RASP2_TIME_COL] === rasp2Table.getOrNull(trIndex)?.get(RASP2_TIME_COL)) || num.isEmpty())

                classes.add(
                    Lesson(
                        num = num.toIntOrNull() ?: -1,
                        oddData = oddData,
                        evenData = evenData
                    )
                )
            }

            days.add(DailySchedule(classes))
            dropIndex += trNum
        }

        return WeeklySchedule(groupName, days)
    }

    suspend fun getSelectorRasp2(selectorRasp: String = ""): SelectorData {
        val response = client.statusSafeRequest{
            url("$MSUN_URL$RU$RASP2")
            if (selectorRasp.isNotEmpty()) {
                method = HttpMethod.Companion.Post
                contentType(ContentType.Application.FormUrlEncoded)
                setBody("selector_rasp=$selectorRasp")
            }
        }

        val selectorGroup = Ksoup.parse(response.bodyAsText()).selectFirst(".form-group")
            ?: throw NoSuchElementException("No elements found for '.form-group' css selector")

        return SelectorData(
            selectorName = selectorGroup.children()[0].text(),
            options = selectorGroup.children()[1].children().eachText().drop(1).mapIndexed { index, optionName ->
                SelectorOption(
                    name = optionName,
                    value = selectorGroup.children()[1].children().eachAttr("value")[index]
                )
            }
        )
    }

    suspend fun getGroupedLinksFromPage(pageURL: String): List<LinkGroup>{
        val response = client.statusSafeRequest {
            url(pageURL)
        }

        val titledLinksElement = Ksoup.parse(response.bodyAsText()).select(".w-100")
        val groupedLinksElements = titledLinksElement.select("p")
        val linkGroupList = mutableListOf<LinkGroup>()
        titledLinksElement.select("h3").forEachIndexed { index, titleElement ->
            val links = mutableListOf<Link>()
            for (linkElement in groupedLinksElements[index].select("a")) {
                links.add(Link(
                    name = linkElement.text(),
                    value = "$MSUN_URL${linkElement.attribute("href")?.value ?: continue}"
                ))
            }
            linkGroupList.add(LinkGroup(
                categoryTitle = titleElement.text(),
                links = links
            ))
        }

        return linkGroupList
    }

    class InvalidRasp2DataException: Exception("Invalid data in rasp2 table")
    class NoRowspanException: Exception("Can't get rowspan value")
    class InvalidRaspSelector: Exception("No data available for this selector")
}