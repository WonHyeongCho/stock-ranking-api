package kpay.stocktopapi.domain

import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.dto.StockSummaryDto
import kpay.stocktopapi.dto.StockTopQueryRequest
import kpay.stocktopapi.dto.StockTopQueryResponse
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.service.StockService
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StockRankingService(
    private val stockService: StockService,
    private val stockViewRankingCache: StockViewRankingCache,
    private val changeRateRankingCache: StockChangeRateRankingCache,
) {
    fun getTopStocksByTag(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> =
        when (request.tag) {
            TopTags.POPULAR -> getPopularStocks(request)
            TopTags.RISING, TopTags.FALLING -> getTopStocksByChangeRate(request)
            TopTags.VOLUME -> TODO()
        }

    private fun getPopularStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val popularPage = stockViewRankingCache.getPage(request)
        val stockIds = popularPage.content.map { it.first }
        return convertToStockTopPage(popularPage, stockIds, stockService::getStocksForRanking)
    }

    private fun getTopStocksByChangeRate(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        require(request.tag == TopTags.RISING || request.tag == TopTags.FALLING) {
            "등락률 조회는 RISING, FALLING 태그로만 조회 가능합니다. 입력 태그: ${request.tag}"
        }

        request.order = if (request.tag == TopTags.RISING) Sort.Direction.DESC else Sort.Direction.ASC

        val changeRatePage = changeRateRankingCache.getPage(request)
        val stockIds = changeRatePage.content.map { it.first }
        return convertToStockTopPage(changeRatePage, stockIds, stockService::getStocksForRanking)
    }

    // TODO - 해당 기능을 좀더 리팩토링 해야함
    private fun convertToStockTopPage(
        pageResponse: PageResponse<*>,
        stockIds: List<UUID>,
        stockFetcher: (List<UUID>) -> List<StockSummaryDto>,
    ): PageResponse<StockTopQueryResponse> {
        val stocks = stockFetcher(stockIds)
        val content = stocks.map { StockTopQueryResponse.from(it) }

        return PageResponse(
            page = pageResponse.page,
            size = pageResponse.size,
            total = pageResponse.total,
            totalPages = pageResponse.totalPages,
            content = content,
        )
    }
}
