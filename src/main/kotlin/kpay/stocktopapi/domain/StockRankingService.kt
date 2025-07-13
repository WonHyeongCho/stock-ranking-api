package kpay.stocktopapi.domain

import kpay.stocktopapi.dto.StockTopQueryRequest
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.service.StockService
import kpay.stocktopapi.service.StockTodayViewService
import org.springframework.stereotype.Service

@Service
class StockRankingService(
    private val stockService: StockService,
    private val stockTodayViewService: StockTodayViewService,
) {
    fun getTopStocksByTag(request: StockTopQueryRequest) {
        when (request.tag) {
            TopTags.POPULAR -> getPopularStocks(request)
            TopTags.RISING -> TODO()
            TopTags.FALLING -> TODO()
            TopTags.VOLUME -> TODO()
        }
    }

    private fun getPopularStocks(request: StockTopQueryRequest) {
        val popularStocks = stockTodayViewService.getTopStockTodayView(request.toStockTodayViewFindParam())
        // - TODO Stock 정보 조회 로직 개발
    }
}
