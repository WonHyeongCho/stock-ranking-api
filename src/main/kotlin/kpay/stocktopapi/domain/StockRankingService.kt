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
            TopTags.VOLUME -> getTopVolumeStocks(request)
        }

    private fun getPopularStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val popularPage = stockViewRankingCache.getPage(request)
        val stockCodes = popularPage.content.map { it.first }
        return convertToStockTopPage(popularPage, stockCodes, stockService::getStocksForRanking)
    }

    private fun getTopStocksByChangeRate(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        require(request.tag == TopTags.RISING || request.tag == TopTags.FALLING) {
            "등락률 조회는 RISING, FALLING 태그로만 조회 가능합니다. 입력 태그: ${request.tag}"
        }

        request.order = if (request.tag == TopTags.RISING) Sort.Direction.DESC else Sort.Direction.ASC

        val changeRatePage = changeRateRankingCache.getPage(request)
        val stockCodes = changeRatePage.content.map { it.first }
        return convertToStockTopPage(changeRatePage, stockCodes, stockService::getStocksForRanking)
    }

    private fun getTopVolumeStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val volumePage = stockViewRankingCache.getPage(request)
        val stockCodes = volumePage.content.map { it.first }
        return convertToStockTopPage(volumePage, stockCodes, stockService::getStocksForRanking)
    }

    // TODO - 해당 기능을 좀더 리팩토링 해야함 정렬 기능을 추가
    private fun convertToStockTopPage(
        pageResponse: PageResponse<*>,
        stockCodes: List<String>,
        stockFetcher: (List<String>) -> List<StockSummaryDto>,
    ): PageResponse<StockTopQueryResponse> {
        val stocks = stockFetcher(stockCodes)
        val stockMap = stocks.associateBy { it.code }
        // DB에서 조회된 데이터를 정렬함
        val sortedContent =
            stockCodes.mapNotNull { code ->
                stockMap[code]?.let { StockTopQueryResponse.from(it) }
            }

        return PageResponse(
            page = pageResponse.page,
            size = pageResponse.size,
            total = pageResponse.total,
            totalPages = pageResponse.totalPages,
            content = sortedContent,
        )
    }
}
