package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockSummaryDto
import kpay.stocktopapi.repository.StockRepository
import org.springframework.stereotype.Service

@Service
class StockTestService(
    private val repository: StockRepository,
) {
    fun getAllStocks(): List<StockSummaryDto> = repository.findAll().map { it.toSummaryDto() }
}
