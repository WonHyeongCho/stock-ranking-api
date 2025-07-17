package kpay.stocktopapi.domain

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.cache.StockVolumeRankingCache
import kpay.stocktopapi.dto.StockTopRequest
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.ErrorCodes
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.exception.StockTopApiException
import kpay.stocktopapi.service.StockService

class StockRankingServiceErrorTest :
    FunSpec({
        val stockService = mockk<StockService>()
        val viewRankingCache = mockk<StockViewRankingCache>()
        val changeRateRankingCache = mockk<StockChangeRateRankingCache>()
        val volumeRankingCache = mockk<StockVolumeRankingCache>()
        val stockRankingService =
            StockRankingService(
                stockService,
                viewRankingCache,
                changeRateRankingCache,
                volumeRankingCache,
            )

        beforeEach {
            clearAllMocks()
        }

        test("캐시에는 있지만 DB에는 데이터가 없으면 FIND_STOCK_FAILED 에러를 가진 예외를 응답한다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.POPULAR,
                    page = 1,
                    size = 10,
                )

            val stockRanking = StockRankingTestHelper.getStockRanking()
            val stockCode = stockRanking.stockBasicInfoDto.code

            val popularStocks =
                PageResponse(
                    page = 1,
                    size = 10,
                    total = 1,
                    totalPages = 1,
                    content = listOf(stockCode to stockRanking.stockView),
                )

            // Mock 설정: 캐시에는 데이터가 있지만 DB에는 없는 상황
            every { viewRankingCache.getPage(request) } returns popularStocks
            every { stockService.getStockBasicInfoMapByCodes(listOf(stockCode)) } returns emptyMap() // DB에 데이터 없음
            every { viewRankingCache.getValue(stockCode) } returns stockRanking.stockView
            every { volumeRankingCache.getValue(stockCode) } returns stockRanking.stockVolume
            every { changeRateRankingCache.getValue(stockCode) } returns stockRanking.stockChangeRate

            val exception =
                shouldThrow<StockTopApiException> {
                    stockRankingService.getTopStocksByTag(request)
                }

            exception.errorCode shouldBe ErrorCodes.FIND_STOCK_FAILED
        }

        test("조회 도중 에러가 발생하면 FIND_STOCK_FAILED 에러를 가진 예외를 응답한다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.POPULAR,
                    page = 1,
                    size = 10,
                )

            val originalException = RuntimeException("Database connection failed")

            every { viewRankingCache.getPage(request) } throws originalException

            val exception =
                shouldThrow<StockTopApiException> {
                    stockRankingService.getTopStocksByTag(request)
                }

            exception.errorCode shouldBe ErrorCodes.FIND_STOCK_FAILED
        }
    })
