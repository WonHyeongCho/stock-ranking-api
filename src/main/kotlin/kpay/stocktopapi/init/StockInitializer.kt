package kpay.stocktopapi.init

import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockDailyInfoDto
import kpay.stocktopapi.dto.StockSummaryDto
import kpay.stocktopapi.service.StockService
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.io.BufferedReader
import java.io.InputStreamReader
import java.security.SecureRandom
import java.time.LocalDate

@Component
class StockInitializer(
    private val stockService: StockService,
    private val viewRankingCache: StockViewRankingCache,
    private val changeRateRankingCache: StockChangeRateRankingCache,
) : CommandLineRunner {
    private val today = LocalDate.now()
    private val yesterday = today.minusDays(1)
    private val random = SecureRandom()
    private val stockDataPath: String = "/init/stocks.csv"

    override fun run(vararg args: String?) {
        val inputStream = javaClass.getResourceAsStream(stockDataPath) ?: throw Exception() // TODO - inputStream Null 일시 에러 Throw
        val reader = BufferedReader(InputStreamReader(inputStream))

        reader.useLines { lines ->
            val stockData =
                lines
                    .drop(1) // Header 제거
                    .map { StockData.fromCsv(it) }
                    .toList()
            createStocks(stockData)
        }
        val stockSummaries = stockService.getAllStockSummaries()
        cacheStockSummaries(stockSummaries)
    }

    private fun createStocks(stockData: List<StockData>) {
        val createParams = stockData.map { makeStockCreateParam(it) }
        stockService.createStocks(createParams)
    }

    private fun makeStockCreateParam(stockData: StockData): StockCreateParam {
        val todayInfo =
            StockDailyInfoDto(
                price = stockData.todayPrice,
                volume = stockData.volume,
                tradeDate = today,
            )
        val yesterdayInfo =
            StockDailyInfoDto(
                price = stockData.yesterdayPrice,
                volume = 0, // 어제 정보는 알 수 없음
                tradeDate = yesterday,
            )
        return StockCreateParam(
            code = stockData.code,
            name = stockData.name,
            dailyInfos = listOf(todayInfo, yesterdayInfo),
        )
    }

    private fun cacheStockSummaries(stocks: List<StockSummaryDto>) {
        stocks.forEach {
            cacheStockChangeRate(it)
            cacheStockTodayViews(it)
        }
    }

    private fun cacheStockChangeRate(stock: StockSummaryDto) {
        changeRateRankingCache.update(stock.id, stock.todayChangeRate)
    }

    private fun cacheStockTodayViews(stock: StockSummaryDto) {
        val randomViewCount = random.nextInt(10000)
        viewRankingCache.update(stock.id, randomViewCount)
    }
}
