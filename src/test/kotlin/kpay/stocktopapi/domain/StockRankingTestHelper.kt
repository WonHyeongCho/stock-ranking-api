package kpay.stocktopapi.domain

import kpay.stocktopapi.cache.data.StockChangeRate
import kpay.stocktopapi.cache.data.StockView
import kpay.stocktopapi.cache.data.StockVolume
import kpay.stocktopapi.dto.StockBasicInfoDto
import java.security.SecureRandom
import java.util.UUID

object StockRankingTestHelper {
    private val random = SecureRandom()

    private val stockCodes =
        listOf(
            "66570",
            "323410",
            "15760",
            "34020",
            "3550",
            "259960",
            "3670",
            "32830",
            "329180",
            "11200",
        )

    private val companyNames =
        mapOf(
            "66570" to "LG전자",
            "323410" to "카카오뱅크",
            "15760" to "한국전력",
            "34020" to "두산에너빌리티",
            "3550" to "LG",
            "259960" to "크래프톤",
            "3670" to "포스코케미칼",
            "32830" to "삼성생명",
            "329180" to "현대중공업",
            "11200" to "HMM",
        )

    fun getStockRanking(): StockRanking {
        val randomCode = stockCodes.random()
        val randomName = companyNames[randomCode]!!
        val randomVolume = random.nextInt(1000, 100000)
        val randomView = random.nextInt(100, 10000)
        val randomCurrentPrice = random.nextDouble(10.0, 1000.0)
        val randomYesterdayPrice = random.nextDouble(10.0, 1000.0)

        return StockRanking(
            code = randomCode,
            name = randomName,
            volume = randomVolume,
            view = randomView,
            currentPrice = randomCurrentPrice,
            yesterdayPrice = randomYesterdayPrice,
        )
    }
}

data class StockRanking(
    val stockBasicInfoDto: StockBasicInfoDto,
    val stockVolume: StockVolume,
    val stockChangeRate: StockChangeRate,
    val stockView: StockView,
) {
    constructor(
        code: String,
        name: String,
        volume: Int,
        view: Int,
        currentPrice: Double,
        yesterdayPrice: Double,
    ) : this(
        stockBasicInfoDto =
            StockBasicInfoDto(
                id = UUID.randomUUID(),
                code = code,
                name = name,
            ),
        stockVolume =
            StockVolume(
                volume = volume,
            ),
        stockChangeRate =
            StockChangeRate(
                currentPrice = currentPrice,
                yesterdayPrice = yesterdayPrice,
            ),
        stockView =
            StockView(
                viewCount = view,
            ),
    )

    fun getStockCode(): String = stockBasicInfoDto.code
}
