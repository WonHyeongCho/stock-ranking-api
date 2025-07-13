package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockDto
import kpay.stocktopapi.repository.StockRepository
import org.springframework.stereotype.Service

@Service
class StockTestService(
    private val repository: StockRepository,
) {
    fun getAllStocks(): List<StockDto> = repository.findAll().map { it.toDto() }
}
