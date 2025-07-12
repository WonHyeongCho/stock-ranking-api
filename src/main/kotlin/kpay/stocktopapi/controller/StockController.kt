package kpay.stocktopapi.controller

import kpay.stocktopapi.dto.StockTopQueryRequest
import kpay.stocktopapi.enum.TopTags
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/stocks")
class StockController {

    @GetMapping("top")
    fun getTopStockByTag(
        @ModelAttribute request: StockTopQueryRequest
    ) {
        TODO("태그별로 Top 주식 조회")
    }
}