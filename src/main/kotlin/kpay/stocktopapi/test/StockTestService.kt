package kpay.stocktopapi.test

import kpay.stocktopapi.cache.StockChangeRateRankingCache
import kpay.stocktopapi.cache.StockViewRankingCache
import kpay.stocktopapi.cache.StockVolumeRankingCache
import kpay.stocktopapi.cache.data.StockChangeRate
import kpay.stocktopapi.cache.data.StockView
import kpay.stocktopapi.cache.data.StockVolume
import kpay.stocktopapi.dto.StockBasicInfoDto
import org.springframework.stereotype.Service
import java.security.SecureRandom
import kotlin.random.Random

@Service
class StockTestService(
    private val repository: StockTestRepository,
    private val viewRankingCache: StockViewRankingCache,
    private val volumeRankingCache: StockVolumeRankingCache,
    private val changeRateRankingCache: StockChangeRateRankingCache,
) {
    private val random = SecureRandom()

    fun getAllStocks(): List<StockBasicInfoDto> = repository.findAll().map { it.toBasicInfoDto() }

    fun updateViewCount(
        code: String,
        count: Int,
    ) {
        viewRankingCache.update(code, StockView(count))
    }

    fun updateVolume(
        code: String,
        volume: Int,
    ) {
        volumeRankingCache.update(code, StockVolume(volume))
    }

    fun updatePrice(
        code: String,
        currentPrice: Double,
        yesterdayPrice: Double? = null,
    ) {
        changeRateRankingCache.update(code, StockChangeRate(currentPrice, yesterdayPrice))
    }

    fun randomizeAll() {
        val codes = repository.findAll().map { it.code }
        codes.forEach {
            viewRankingCache.update(it, StockView(random.nextInt(1000)))
            volumeRankingCache.update(it, StockVolume(random.nextInt(1_000_000)))
            changeRateRankingCache.update(it, StockChangeRate(random.nextDouble(1000.0), Random.nextDouble(1000.0)))
        }
    }

    fun resetCaches() {
        viewRankingCache.reset()
        volumeRankingCache.reset()
        changeRateRankingCache.reset()
    }
}
