package kpay.stocktopapi.domain

import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.cache.StockVolumeRankingCache
import kpay.stocktopapi.cache.data.StockChangeRate
import kpay.stocktopapi.dto.StockBasicInfoDto
import kpay.stocktopapi.dto.StockTopRequest
import kpay.stocktopapi.dto.StockTopResponse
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
    /**
     * 주어진 태그에 따라 상위 주식 목록을 조회한다.
     */
    fun getTopStocksByTag(request: StockTopRequest): PageResponse<StockTopResponse> =
        try {
            when (request.tag) {
                TopTags.POPULAR -> getPopularStocks(request)
                TopTags.RISING -> getChangeRateTopStocks(request, Sort.Direction.DESC)
                TopTags.FALLING -> getChangeRateTopStocks(request, Sort.Direction.ASC)
                TopTags.VOLUME -> getVolumeTopStocks(request)
            }
        } catch (e: Exception) {
            throw StockTopApiException(ErrorCodes.FIND_STOCK_FAILED, errorMessage = "Stock 조회 실패", cause = e)
        }

    fun getPopularStocks(request: StockTopRequest): PageResponse<StockTopResponse> {
        val page = viewRankingCache.getPage(request)
        return buildTopStockPage(page)
    }

    private fun getVolumeTopStocks(request: StockTopRequest): PageResponse<StockTopResponse> {
        val page = volumeRankingCache.getPage(request)
        return buildTopStockPage(page)
    }

    private fun getChangeRateTopStocks(
        request: StockTopRequest,
        direction: Sort.Direction,
    ): PageResponse<StockTopResponse> {
        val page = changeRateRankingCache.getPage(request.copy(order = direction))
        return buildTopStockPage(page)
    }

    /**
     * 주어진 PageResponse를 기반으로 StockTopQueryResponse 리스트를 생성한다.
     */
    private fun <T> buildTopStockPage(page: PageResponse<Pair<String, T>>): PageResponse<StockTopResponse> {
        val stockCodes = page.content.map { it.first }
        val stockBasicInfoMap = stockService.getStockBasicInfoMapByCodes(stockCodes)
        val responses = buildStockTopResponses(stockCodes, stockBasicInfoMap)

        return createPageResponse(page, responses)
    }

    /**
     * 주식 코드들을 기반으로 StockTopQueryResponse 리스트를 생성한다.
     */
    private fun buildStockTopResponses(
        stockCodes: List<String>,
        stockBasicInfoMap: Map<String, StockBasicInfoDto>,
    ): List<StockTopResponse> =
        stockCodes.map { code ->
            val stockInfo = getStockInfoOrThrow(code, stockBasicInfoMap)
            val rankingData = collectRankingData(code)

            createStockTopResponse(stockInfo, rankingData)
        }

    /**
     * 주식 기본 정보를 조회하고, 없으면 예외를 발생시킨다.
     */
    private fun getStockInfoOrThrow(
        code: String,
        stockBasicInfoMap: Map<String, StockBasicInfoDto>,
    ): StockBasicInfoDto =
        stockBasicInfoMap[code]
            ?: throw StockTopApiException(
                errorCode = ErrorCodes.STOCK_NOT_FOUND,
                errorMessage = "주식 정보를 찾을 수 없습니다. 코드: $code",
            )

    /**
     * 특정 주식 코드에 대한 랭킹 데이터를 수집한다.
     */
    private fun collectRankingData(code: String): StockRankingData {
        val viewCount = viewRankingCache.getValue(code)?.getSortValue() ?: 0
        val volume = volumeRankingCache.getValue(code)?.getSortValue() ?: 0
        val changeRate = changeRateRankingCache.getValue(code)

        return StockRankingData(
            viewCount = viewCount,
            volume = volume,
            changeRate = changeRate,
        )
    }

    /**
     * StockTopQueryResponse 객체를 생성한다.
     */
    private fun createStockTopResponse(
        stockInfo: StockBasicInfoDto,
        rankingData: StockRankingData,
    ): StockTopResponse =
        StockTopResponse(
            id = stockInfo.id,
            code = stockInfo.code,
            name = stockInfo.name,
            currentPrice = rankingData.changeRate?.currentPrice ?: 0.0,
            viewCount = rankingData.viewCount,
            volume = rankingData.volume,
            changeRate = rankingData.changeRate?.getSortValue()?.toTwoDecimalString() ?: "0.00",
        )

    /**
     * 최종 PageResponse를 생성한다.
     */
    private fun <T> createPageResponse(
        originalPage: PageResponse<Pair<String, T>>,
        responses: List<StockTopResponse>,
    ): PageResponse<StockTopResponse> =
        PageResponse(
            page = originalPage.page,
            size = originalPage.size,
            total = originalPage.total,
            totalPages = originalPage.totalPages,
            content = responses,
        )

    /**
     * 주식의 랭킹 관련 데이터를 담는 데이터 클래스
     */
    private data class StockRankingData(
        val viewCount: Int,
        val volume: Int,
        val changeRate: StockChangeRate?,
    )
}
