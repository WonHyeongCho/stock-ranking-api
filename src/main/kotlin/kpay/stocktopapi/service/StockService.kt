package kpay.stocktopapi.service

import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.entity.Stock
import kpay.stocktopapi.repository.StockRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StockService(
    private val repository: StockRepository,
) {
    fun createStocks(params: List<StockCreateParam>) {
        val stocks = params.map { Stock.from(it) }
        repository.saveAll(stocks)
    }

    fun getAllStockIds(): List<UUID> = repository.findAll().map { it.id }
}
