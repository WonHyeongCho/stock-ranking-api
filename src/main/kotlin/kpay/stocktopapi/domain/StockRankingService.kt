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
            TopTags.RISING, TopTags.FALLING -> TODO()
            TopTags.VOLUME -> getVolumeTopStocks(request)
        }

    private fun getPopularStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val popularPage = viewRankingCache.getPage(request)
        val stockCodes = popularPage.content.map { it.first }
        val stockBasicInfoMap = stockService.getStockBasicInfoMapByCodes(stockCodes)
        val responses = mutableListOf<StockTopQueryResponse>()
        stockCodes.forEach {
            val stockInfo =
                stockBasicInfoMap[it]
                    ?: throw StockTopApiException(
                        errorCode = ErrorCodes.STOCK_NOT_FOUND,
                        errorMessage = "주식 정보를 찾을 수 없습니다. 코드: $it",
                    )
            val viewCount = viewRankingCache.getValue(it)?.getSortValue() ?: 0
            val volume = volumeRankingCache.getValue(it)?.getSortValue() ?: 0
            val changeRate = changeRateRankingCache.getValue(it)

            responses.add(
                StockTopQueryResponse(
                    id = stockInfo.id,
                    code = stockInfo.code,
                    name = stockInfo.name,
                    currentPrice = changeRate?.currentPrice ?: 0.0,
                    viewCount = viewCount,
                    volume = volume,
                    changeRate = changeRate?.getSortValue()?.toTwoDecimalString() ?: "0.00",
                ),
            )
        }

        return PageResponse(
            page = popularPage.page,
            size = popularPage.size,
            total = popularPage.total,
            totalPages = popularPage.totalPages,
            content = responses,
        )
    }

    private fun getVolumeTopStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
        val volumePage = volumeRankingCache.getPage(request)
        val stockCodes = volumePage.content.map { it.first }
        val stockBasicInfoMap = stockService.getStockBasicInfoMapByCodes(stockCodes)
        val responses = mutableListOf<StockTopQueryResponse>()

        stockCodes.forEach {
            val stockInfo =
                stockBasicInfoMap[it]
                    ?: throw StockTopApiException(
                        errorCode = ErrorCodes.STOCK_NOT_FOUND,
                        errorMessage = "주식 정보를 찾을 수 없습니다. 코드: $it",
                    )
            val viewCount = viewRankingCache.getValue(it)?.getSortValue() ?: 0
            val volume = volumeRankingCache.getValue(it)?.getSortValue() ?: 0
            val changeRate = changeRateRankingCache.getValue(it)

            responses.add(
                StockTopQueryResponse(
                    id = stockInfo.id,
                    code = stockInfo.code,
                    name = stockInfo.name,
                    currentPrice = changeRate?.currentPrice ?: 0.0,
                    viewCount = viewCount,
                    volume = volume,
                    changeRate = changeRate?.getSortValue()?.toTwoDecimalString() ?: "0.00",
                ),
            )
        }

        return PageResponse(
            page = volumePage.page,
            size = volumePage.size,
            total = volumePage.total,
            totalPages = volumePage.totalPages,
            content = responses,
        )
    }
}
