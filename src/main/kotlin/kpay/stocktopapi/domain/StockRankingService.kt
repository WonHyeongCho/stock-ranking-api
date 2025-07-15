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
            TopTags.VOLUME -> TODO()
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
                    changeRate = String.format("%.2f", changeRate?.getSortValue()),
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

//    private fun getTopStocksByChangeRate(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
//        require(request.tag == TopTags.RISING || request.tag == TopTags.FALLING) {
//            "등락률 조회는 RISING, FALLING 태그로만 조회 가능합니다. 입력 태그: ${request.tag}"
//        }
//
//        request.order = if (request.tag == TopTags.RISING) Sort.Direction.DESC else Sort.Direction.ASC
//
//        val changeRatePage = changeRateRankingCache.getPage(request)
//        val stockCodes = changeRatePage.content.map { it.first }
//        return convertToStockTopPage(changeRatePage, stockCodes, stockService::getStocksForRanking)
//    }
//
//    private fun getTopVolumeStocks(request: StockTopQueryRequest): PageResponse<StockTopQueryResponse> {
//        val volumePage = volumeRankingCache.getPage(request)
//        val stockCodes = volumePage.content.map { it.first }
//        return convertToStockTopPage(volumePage, stockCodes, stockService::getStocksForRanking)
//    }

//    // TODO - 해당 기능을 좀더 리팩토링 해야함 정렬 기능을 추가
//    private fun convertToStockTopPage(
//        pageResponse: PageResponse<*>,
//        stockCodes: List<String>,
//        stockFetcher: (List<String>) -> List<StockBasicInfoDto>,
//    ): PageResponse<StockTopQueryResponse> {
//        val stocks = stockFetcher(stockCodes)
//        val stockMap = stocks.associateBy { it.code }
//        // DB에서 조회된 데이터를 정렬함
//        val sortedContent =
//            stockCodes.mapNotNull { code ->
//                stockMap[code]?.let { StockTopQueryResponse.from(it) }
//            }
//
//        return PageResponse(
//            page = pageResponse.page,
//            size = pageResponse.size,
//            total = pageResponse.total,
//            totalPages = pageResponse.totalPages,
//            content = sortedContent,
//        )
//    }
}
