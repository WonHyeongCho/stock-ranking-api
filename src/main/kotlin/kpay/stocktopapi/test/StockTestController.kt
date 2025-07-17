package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockBasicInfoDto
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/test/stocks")
class StockTestController(
    private val service: StockTestService,
) {
    @GetMapping
    fun getAllStocks(): List<StockBasicInfoDto> = service.getAllStocks()

    @PutMapping("/{code}/view")
    fun updateViewCount(
        @PathVariable code: String,
        @RequestBody request: StockViewUpdateRequest,
    ) {
        service.updateViewCount(code, request.count)
    }

    @PutMapping("/{code}/volume")
    fun updateVolume(
        @PathVariable code: String,
        @RequestBody request: StockVolumeUpdateRequest,
    ) {
        service.updateVolume(code, request.volume)
    }

    @PutMapping("/{code}/price")
    fun updatePrice(
        @PathVariable code: String,
        @RequestBody request: StockChangeRateUpdateRequest,
    ) {
        service.updatePrice(code, request.currentPrice, request.yesterdayPrice)
    }

    @PostMapping("/randomize")
    fun randomizeAll() {
        service.randomizeAll()
    }

    @PostMapping("/reset")
    fun resetCaches() {
        service.resetCaches()
    }

    data class StockViewUpdateRequest(
        val count: Int,
    )

    data class StockVolumeUpdateRequest(
        val volume: Int,
    )

    data class StockChangeRateUpdateRequest(
        val currentPrice: Double,
        val yesterdayPrice: Double? = null,
    )
}
