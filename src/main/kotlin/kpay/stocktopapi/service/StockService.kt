package kpay.stocktopapi.service

import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockSummaryDto
import kpay.stocktopapi.entity.Stock
import kpay.stocktopapi.repository.StockRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class StockService(
    private val repository: StockRepository,
) {
    fun createStocks(params: List<StockCreateParam>) {
        val stocks = params.map { Stock.from(it) }
        repository.saveAll(stocks)
    }

    fun getAllStockSummaries(): List<StockSummaryDto> = repository.findAllStocks().map { it.toSummaryDto() }

    fun getStocksForRanking(ids: List<UUID>): List<StockSummaryDto> =
        repository
            .findStocksWithDailyInfoBetween(
                ids = ids,
                startDate = LocalDate.now().minusDays(1),
                endDate = LocalDate.now(),
            ).map { it.toSummaryDto() }
}
