package com.snotradev.msunclasses.data

import com.fleeksoft.ksoup.Ksoup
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

    suspend fun getRasp2(selectorRasp: String): ClassWeek{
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
        val days = mutableListOf<ClassDay>()
        trNums.forEach { trNum ->
            val dayName = rasp2Table[dropIndex][RASP2_DAY_COL]?.text() ?: ""
            val classes = mutableListOf<StudyClass>()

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

                classes.add(StudyClass(
                    num = num.toIntOrNull() ?: -1,
                    oddData = oddData,
                    evenData = evenData,
                    time = time,
                ))
            }

            days.add(ClassDay(dayName, classes))
            dropIndex += trNum
        }

        return ClassWeek(groupName, days)
    }

    suspend fun getSelectorRasp2(selectorRasp: String = ""): SelectorData{
        val response = client.statusSafeRequest{
            url("$MSUN_URL$RU$RASP2")
            if (selectorRasp.isNotEmpty()) {
                method = HttpMethod.Post
                contentType(ContentType.Application.FormUrlEncoded)
                setBody("selector_rasp=$selectorRasp")
            }
        }

        val selectorGroup = Ksoup.parse(response.bodyAsText()).selectFirst(".form-group")
            ?: throw NoSuchElementException("No elements found for '.form-group' css selector")

        return SelectorData(
            selectorName = selectorGroup.children()[0].text(),
            optionNamesList = selectorGroup.children()[1].children().eachText().drop(1),
            optionValuesList = selectorGroup.children()[1].children().eachAttr("value"),
        )
    }

    suspend fun getEduCadetLinks(): Map<String, String> {
        val response = client.statusSafeRequest {
            url("$MSUN_URL$RU$EDU_CADET")
        }

        val linkElements = Ksoup.parse(response.bodyAsText()).select(".card-block")[1].select("p > a")
        val linksMap = mutableMapOf<String, String>()

        for (element in linkElements){
            linksMap[element.text()] = "$MSUN_URL${element.attribute("href")?.value ?: continue}"
        }

        return linksMap
    }

    suspend fun getTitledLinksFromPage(pageURL: String): Map<String, Map<String, String>> {
        val response = client.statusSafeRequest {
            url(pageURL)
        }

        val titledLinksElement = Ksoup.parse(response.bodyAsText()).select(".w-100")
        val groupedLinksElements = titledLinksElement.select("p")
        val titledLinksMap = mutableMapOf<String, Map<String, String>>()
        titledLinksElement.select("h3").forEachIndexed { index, titleElement ->
            val links = mutableMapOf<String, String>()
            for (linkElement in groupedLinksElements[index].select("a")) {
                links[linkElement.text()] = "$MSUN_URL${linkElement.attribute("href")?.value ?: continue}"
            }
            titledLinksMap[titleElement.text()] = links
        }

        return titledLinksMap
    }

    class InvalidRasp2DataException: Exception("Invalid data in rasp2 table")
    class NoRowspanException: Exception("Can't get rowspan value")
    class InvalidRaspSelector: Exception("No data available for this selector")
}