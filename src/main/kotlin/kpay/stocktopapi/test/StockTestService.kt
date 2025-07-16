package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockBasicInfoDto
import org.springframework.stereotype.Service

@Service
class StockTestService(
    private val repository: StockTestRepository,
) {
    fun getAllStocks(): List<StockBasicInfoDto> = repository.findAll().map { it.toBasicInfoDto() }
}
