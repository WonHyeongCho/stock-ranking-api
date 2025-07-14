package kpay.stocktopapi.domain

import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.dto.StockTopQueryRequest
import kpay.stocktopapi.dto.StockTopQueryResponse
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.service.StockService
import org.springframework.stereotype.Service

@Service
class StockRankingService(
    private val stockService: StockService,
    private val stockViewRankingCache: StockViewRankingCache,
) {
    fun getTopStocksByTag(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> =
        when (request.tag) {
            TopTags.POPULAR -> getPopularStocks(request)
            TopTags.RISING -> TODO()
            TopTags.FALLING -> TODO()
            TopTags.VOLUME -> TODO()
        }

    private fun getPopularStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val popularStocks = stockViewRankingCache.getPage(request)
        val stockIds = popularStocks.content.map { it.first }.toList()
        val stocks = stockService.getStocksForRanking(stockIds)
        val stockTopQueryResponses = stocks.map { StockTopQueryResponse.from(it) }
        // TODO - 확장함수로 빼서 PageResponse 로 변경하도록 수정
        return PageResponse(
            page = popularStocks.page,
            size = popularStocks.size,
            total = popularStocks.total,
            totalPages = popularStocks.totalPages,
            content = stockTopQueryResponses,
        )
    }
}
