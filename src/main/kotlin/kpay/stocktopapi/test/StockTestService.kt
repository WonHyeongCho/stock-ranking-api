package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockBasicInfoDto
import kpay.stocktopapi.repository.StockRepository
import org.springframework.stereotype.Service

@Service
class StockTestService(
    private val repository: StockRepository,
) {
    fun getAllStocks(): List<StockBasicInfoDto> = repository.findAll().map { it.toBasicInfoDto() }
}
