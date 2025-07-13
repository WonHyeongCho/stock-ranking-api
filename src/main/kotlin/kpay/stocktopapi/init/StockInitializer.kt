package kpay.stocktopapi.init

import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockDailyInfoDto
import kpay.stocktopapi.dto.StockTodayViewCreateParam
import kpay.stocktopapi.service.StockService
import kpay.stocktopapi.service.StockTodayViewService
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.io.BufferedReader
import java.io.InputStreamReader
import java.security.SecureRandom
import java.time.LocalDate
import java.util.UUID

@Component
class StockInitializer(
    private val stockService: StockService,
    private val stockTodayViewService: StockTodayViewService,
) : CommandLineRunner {
    private val today = LocalDate.now()
    private val yesterday = today.minusDays(1)
    private val random = SecureRandom()
    private val stockDataPath: String = "/init/stocks.csv"

    override fun run(vararg args: String?) {
        val inputStream = javaClass.getResourceAsStream(stockDataPath) ?: throw Exception() // TODO - inputStream Null 일시 에러 Throw
        val reader = BufferedReader(InputStreamReader(inputStream))

        reader.useLines { lines ->
            val createParams =
                lines
                    .drop(1) // Header 제거
                    .map { makeStockCreateParam(it) }
                    .toList()

            stockService.createStocks(createParams)
        }
        val allStockIds = stockService.getAllStockIds()
        saveStockTodayViews(allStockIds)
    }

    private fun makeStockCreateParam(line: String): StockCreateParam {
        val columns = line.split(",")
        val todayInfo =
            StockDailyInfoDto(
                price = columns[3].toDouble(),
                volume = columns[5].toDouble(),
                tradeDate = today,
            )
        val yesterdayInfo =
            StockDailyInfoDto(
                price = columns[4].toDouble(),
                volume = 0.0, // 어제 정보는 알 수 없음
                tradeDate = yesterday,
            )
        return StockCreateParam(
            code = columns[1],
            name = columns[2],
            dailyInfos = listOf(todayInfo, yesterdayInfo),
        )
    }

    private fun saveStockTodayViews(stockIds: List<UUID>) {
        val params =
            stockIds.map {
                val randomViewCount = random.nextInt(10000)
                StockTodayViewCreateParam(it, randomViewCount)
            }
        stockTodayViewService.createStockTodayViews(params)
    }
}
