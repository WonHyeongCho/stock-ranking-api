package kpay.stocktopapi.domain

import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.cache.StockVolumeRankingCache
import kpay.stocktopapi.dto.StockTopQueryRequest
import kpay.stocktopapi.dto.StockTopQueryResponse
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.ErrorCodes
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.exception.StockTopApiException
import kpay.stocktopapi.service.StockService
import kpay.stocktopapi.util.toTwoDecimalString
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service

@Service
class StockRankingService(
    private val stockService: StockService,
    private val viewRankingCache: StockViewRankingCache,
    private val changeRateRankingCache: StockChangeRateRankingCache,
    private val volumeRankingCache: StockVolumeRankingCache,
) {
    fun getTopStocksByTag(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> =
        when (request.tag) {
            TopTags.POPULAR -> getPopularStocks(request)
            TopTags.RISING -> getChangeRateTopStocks(request, Sort.Direction.DESC)
            TopTags.FALLING -> getChangeRateTopStocks(request, Sort.Direction.ASC)
            TopTags.VOLUME -> getVolumeTopStocks(request)
        }

    fun getPopularStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val page = viewRankingCache.getPage(request)
        return buildTopStockPage(page)
    }

    private fun getVolumeTopStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val page = volumeRankingCache.getPage(request)
        return buildTopStockPage(page)
    }

    private fun getChangeRateTopStocks(
        request: StockTopQueryRequest,
        direction: Sort.Direction,
    ): PageResponse<StockTopQueryResponse> {
        val page = changeRateRankingCache.getPage(request.copy(order = direction))
        return buildTopStockPage(page)
    }

    private fun <T> buildTopStockPage(page: PageResponse<Pair<String, T>>): PageResponse<StockTopQueryResponse> {
        val stockCodes = page.content.map { it.first }
        val stockBasicInfoMap = stockService.getStockBasicInfoMapByCodes(stockCodes)

        val responses =
            stockCodes.map { code ->
                val stockInfo =
                    stockBasicInfoMap[code]
                        ?: throw StockTopApiException(
                            errorCode = ErrorCodes.STOCK_NOT_FOUND,
                            errorMessage = "주식 정보를 찾을 수 없습니다. 코드: $code",
                        )

                val viewCount = viewRankingCache.getValue(code)?.getSortValue() ?: 0
                val volume = volumeRankingCache.getValue(code)?.getSortValue() ?: 0
                val changeRate = changeRateRankingCache.getValue(code)

                StockTopQueryResponse(
                    id = stockInfo.id,
                    code = stockInfo.code,
                    name = stockInfo.name,
                    currentPrice = changeRate?.currentPrice ?: 0.0,
                    viewCount = viewCount,
                    volume = volume,
                    changeRate = changeRate?.getSortValue()?.toTwoDecimalString() ?: "0.00",
                )
            }

        return PageResponse(
            page = page.page,
            size = page.size,
            total = page.total,
            totalPages = page.totalPages,
            content = responses,
        )
    }
}
