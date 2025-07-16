package kpay.stocktopapi.controller

import kpay.stocktopapi.domain.StockRankingService
import kpay.stocktopapi.dto.TopStockRequest
import kpay.stocktopapi.dto.TopStockResponse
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
        @ModelAttribute request: TopStockRequest,
    ): PageResponse<TopStockResponse> = stockRankingService.getTopStocksByTag(request)
}
