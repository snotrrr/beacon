package com.snotradev.msunclasses.data.network

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element

object HTMLTableParser {
    fun Parse(table: String): Array<Array<Element?>> {
        val parsedTableHtml = Ksoup.parse(table)
            .select("tbody > tr").ifEmpty { return emptyArray() }

        var columns = 0
        for (cell in parsedTableHtml[0].children()){
            columns += cell.attribute("colspan")?.value?.toInt() ?: 1
        }
        val parsedTable = Array(parsedTableHtml.size){ arrayOfNulls<Element>(columns) }

        parsedTableHtml.forEachIndexed { rowIndex, tr ->
            tr.children().forEach { cell ->
                val colspan = cell.attribute("colspan")?.value?.toInt()?.minus(1) ?: 0
                val rowspan = cell.attribute("rowspan")?.value?.toInt()?.minus(1) ?: 0

                val cellIndex = parsedTable[rowIndex].indexOfFirst{it == null}
                for (i in rowIndex..rowIndex+rowspan){
                    for (j in cellIndex..cellIndex+colspan){
                        parsedTable[i][j] = cell
                    }
                }
            }
        }
        return parsedTable
    }
}