package kpay.stocktopapi.service

import kpay.stocktopapi.dto.StockBasicInfoDto
import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.entity.Stock
import kpay.stocktopapi.repository.StockRepository
import org.springframework.stereotype.Service

@Service
class StockService(
    private val repository: StockRepository,
) {
    fun createStocks(params: List<StockCreateParam>) {
        val stocks = params.map { Stock.from(it) }
        repository.saveAll(stocks)
    }

    fun getStockBasicInfoMapByCodes(codes: List<String>): Map<String, StockBasicInfoDto> =
        repository.findAllByCodeIn(codes).map { it.toBasicInfoDto() }.associateBy { it.code }
}
