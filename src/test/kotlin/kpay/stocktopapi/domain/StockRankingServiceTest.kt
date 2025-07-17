package kpay.stocktopapi.domain

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.cache.StockVolumeRankingCache
import kpay.stocktopapi.dto.StockTopRequest
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.service.StockService
import kpay.stocktopapi.util.toTwoDecimalString
import org.springframework.data.domain.Sort

class StockRankingServiceTest :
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

        test("POPULAR 태그로 인기 주식을 조회할 수 있다. 페이지 정보를 포함한 응답을 리턴한다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.POPULAR,
                    page = 1,
                    size = 10,
                )
            val stockRanking = StockRankingTestHelper.getStockRanking()
            val stockCode = stockRanking.getStockCode()
            val popularStocks =
                PageResponse(
                    page = 1,
                    size = 10,
                    total = 1,
                    totalPages = 1,
                    content = listOf(stockRanking.getStockCode() to stockRanking.stockView),
                )

            every { viewRankingCache.getPage(request) } returns popularStocks
            every { stockService.getStockBasicInfoMapByCodes(any()) } returns mapOf(stockCode to stockRanking.stockBasicInfoDto)
            every { viewRankingCache.getValue(stockCode) } returns stockRanking.stockView
            every { volumeRankingCache.getValue(stockCode) } returns stockRanking.stockVolume
            every { changeRateRankingCache.getValue(stockCode) } returns stockRanking.stockChangeRate

            val result = stockRankingService.getTopStocksByTag(request)

            result.page shouldBe 1
            result.size shouldBe 10
            result.total shouldBe 1
            result.totalPages shouldBe 1
            result.content.size shouldBe 1

            val firstStock = result.content[0]
            firstStock.code shouldBe stockCode
            firstStock.name shouldBe stockRanking.stockBasicInfoDto.name
            firstStock.viewCount shouldBe stockRanking.stockView.getSortValue()
            firstStock.volume shouldBe stockRanking.stockVolume.getSortValue()
            firstStock.currentPrice shouldBe stockRanking.stockChangeRate.currentPrice
            firstStock.changeRate shouldBe stockRanking.stockChangeRate.getSortValue().toTwoDecimalString()
        }

        test("RISING 태그로 상승 주식을 조회할 수 있다. 페이지 정보를 포함한 정렬된 컨텐츠를 가진 응답을 리턴한다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.RISING,
                    page = 1,
                    size = 10,
                )
            val firstStock = StockRankingTestHelper.getStockRanking()
            val firstStockCode = firstStock.getStockCode()
            val secondStock = StockRankingTestHelper.getStockRanking()
            val secondStockCode = secondStock.getStockCode()
            val ranking =
                listOf(
                    firstStock.stockBasicInfoDto.code to firstStock.stockChangeRate,
                    secondStock.stockBasicInfoDto.code to secondStock.stockChangeRate,
                ).sortedByDescending { it.second }
            val risingStocks =
                PageResponse(
                    page = 1,
                    size = 10,
                    total = 2,
                    totalPages = 1,
                    content = ranking,
                )

            every { changeRateRankingCache.getPage(request) } returns risingStocks
            every { stockService.getStockBasicInfoMapByCodes(any()) } returns
                mapOf(firstStockCode to firstStock.stockBasicInfoDto, secondStockCode to secondStock.stockBasicInfoDto)

            // 첫 번째 주식 Mock 설정
            every { viewRankingCache.getValue(firstStockCode) } returns firstStock.stockView
            every { volumeRankingCache.getValue(firstStockCode) } returns firstStock.stockVolume
            every { changeRateRankingCache.getValue(firstStockCode) } returns firstStock.stockChangeRate

            // 두 번째 주식 Mock 설정
            every { viewRankingCache.getValue(secondStockCode) } returns secondStock.stockView
            every { volumeRankingCache.getValue(secondStockCode) } returns secondStock.stockVolume
            every { changeRateRankingCache.getValue(secondStockCode) } returns secondStock.stockChangeRate

            val sortedStocks =
                listOf(firstStock, secondStock).sortedByDescending {
                    it.stockChangeRate.getSortValue()
                }

            val result = stockRankingService.getTopStocksByTag(request)

            // 1. 페이지 정보 검증
            result.page shouldBe 1
            result.size shouldBe 10
            result.total shouldBe 2
            result.totalPages shouldBe 1
            result.content.size shouldBe 2

            // 3. 첫 번째 주식 검증 (변동률이 더 높은 주식)
            val firstResultStock = result.content[0]
            val expectedFirstStock = sortedStocks[0]

            firstResultStock.id shouldBe expectedFirstStock.stockBasicInfoDto.id
            firstResultStock.code shouldBe expectedFirstStock.stockBasicInfoDto.code
            firstResultStock.name shouldBe expectedFirstStock.stockBasicInfoDto.name
            firstResultStock.currentPrice shouldBe expectedFirstStock.stockChangeRate.currentPrice
            firstResultStock.viewCount shouldBe expectedFirstStock.stockView.getSortValue()
            firstResultStock.volume shouldBe expectedFirstStock.stockVolume.getSortValue()
            firstResultStock.changeRate shouldBe expectedFirstStock.stockChangeRate.getSortValue().toTwoDecimalString()

            // 4. 두 번째 주식 검증 (변동률이 더 낮은 주식)
            val secondResultStock = result.content[1]
            val expectedSecondStock = sortedStocks[1]

            secondResultStock.id shouldBe expectedSecondStock.stockBasicInfoDto.id
            secondResultStock.code shouldBe expectedSecondStock.stockBasicInfoDto.code
            secondResultStock.name shouldBe expectedSecondStock.stockBasicInfoDto.name
            secondResultStock.currentPrice shouldBe expectedSecondStock.stockChangeRate.currentPrice
            secondResultStock.viewCount shouldBe expectedSecondStock.stockView.getSortValue()
            secondResultStock.volume shouldBe expectedSecondStock.stockVolume.getSortValue()
            secondResultStock.changeRate shouldBe expectedSecondStock.stockChangeRate.getSortValue().toTwoDecimalString()

            // 첫번째 주식의 상승률이 더 커야함
            firstResultStock.changeRate.toDouble() shouldBeGreaterThanOrEqualTo secondResultStock.changeRate.toDouble()
        }

        test("FALLING 태그로 하락 주식을 조회할 수 있다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.FALLING,
                    page = 1,
                    size = 10,
                )

            val fallingStock = StockRankingTestHelper.getStockRanking()
            val stockCode = fallingStock.stockBasicInfoDto.code
            val fallingStocks =
                PageResponse(
                    page = 1,
                    size = 10,
                    total = 1,
                    totalPages = 1,
                    content = listOf(stockCode to fallingStock.stockChangeRate),
                )

            every { changeRateRankingCache.getPage(request.copy(order = Sort.Direction.ASC)) } returns fallingStocks
            every { stockService.getStockBasicInfoMapByCodes(listOf(stockCode)) } returns
                mapOf(
                    stockCode to fallingStock.stockBasicInfoDto,
                )
            every { viewRankingCache.getValue(stockCode) } returns fallingStock.stockView
            every { volumeRankingCache.getValue(stockCode) } returns fallingStock.stockVolume
            every { changeRateRankingCache.getValue(stockCode) } returns fallingStock.stockChangeRate

            val result = stockRankingService.getTopStocksByTag(request)

            result.page shouldBe 1
            result.size shouldBe 10
            result.total shouldBe 1
            result.totalPages shouldBe 1
            result.content.size shouldBe 1

            val resultStock = result.content[0]
            resultStock.id shouldBe fallingStock.stockBasicInfoDto.id
            resultStock.code shouldBe fallingStock.stockBasicInfoDto.code
            resultStock.name shouldBe fallingStock.stockBasicInfoDto.name
            resultStock.currentPrice shouldBe fallingStock.stockChangeRate.currentPrice
            resultStock.viewCount shouldBe fallingStock.stockView.getSortValue()
            resultStock.volume shouldBe fallingStock.stockVolume.getSortValue()
            resultStock.changeRate shouldBe fallingStock.stockChangeRate.getSortValue().toTwoDecimalString()
        }

        test("VOLUME 태그로 거래량 상위 주식을 조회할 수 있다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.VOLUME,
                    page = 1,
                    size = 10,
                )

            val highVolumeStock = StockRankingTestHelper.getStockRanking()
            val stockCode = highVolumeStock.stockBasicInfoDto.code

            val volumeStocks =
                PageResponse(
                    page = 1,
                    size = 10,
                    total = 1,
                    totalPages = 1,
                    content = listOf(stockCode to highVolumeStock.stockVolume),
                )

            every { volumeRankingCache.getPage(request) } returns volumeStocks
            every { stockService.getStockBasicInfoMapByCodes(listOf(stockCode)) } returns
                mapOf(
                    stockCode to highVolumeStock.stockBasicInfoDto,
                )
            every { viewRankingCache.getValue(stockCode) } returns highVolumeStock.stockView
            every { volumeRankingCache.getValue(stockCode) } returns highVolumeStock.stockVolume
            every { changeRateRankingCache.getValue(stockCode) } returns highVolumeStock.stockChangeRate

            val result = stockRankingService.getTopStocksByTag(request)

            result.page shouldBe 1
            result.size shouldBe 10
            result.total shouldBe 1
            result.totalPages shouldBe 1
            result.content.size shouldBe 1

            // 2. 주식 정보 검증
            val resultStock = result.content[0]
            resultStock.id shouldBe highVolumeStock.stockBasicInfoDto.id
            resultStock.code shouldBe highVolumeStock.stockBasicInfoDto.code
            resultStock.name shouldBe highVolumeStock.stockBasicInfoDto.name
            resultStock.currentPrice shouldBe highVolumeStock.stockChangeRate.currentPrice
            resultStock.viewCount shouldBe highVolumeStock.stockView.getSortValue()
            resultStock.volume shouldBe highVolumeStock.stockVolume.getSortValue()
            resultStock.changeRate shouldBe highVolumeStock.stockChangeRate.getSortValue().toTwoDecimalString()
        }
    })
