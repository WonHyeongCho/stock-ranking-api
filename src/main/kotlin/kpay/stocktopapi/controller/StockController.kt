package kpay.stocktopapi.controller

import jakarta.validation.Valid
import kpay.stocktopapi.domain.StockRankingService
import kpay.stocktopapi.dto.StockTopRequest
import kpay.stocktopapi.dto.StockTopResponse
import kpay.stocktopapi.dto.common.PageResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/stocks")
class StockController(
    private val stockRankingService: StockRankingService,
) {
    @GetMapping("top")
    fun getTopStockByTag(
        @Valid @ModelAttribute request: StockTopRequest,
    ): PageResponse<StockTopResponse> = stockRankingService.getTopStocksByTag(request)
}
