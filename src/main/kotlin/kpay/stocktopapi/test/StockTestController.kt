package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockBasicInfoDto
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/test/stocks")
class StockTestController(
    private val service: StockTestService,
) {
    @GetMapping
    fun getAllStocks(): List<StockBasicInfoDto> = service.getAllStocks()
}
