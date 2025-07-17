package kpay.stocktopapi.cache.data

import kpay.stocktopapi.cache.core.RankingValue

data class StockVolume(
    private val volume: Int,
) : RankingValue<Int> {
    override fun getSortValue(): Int = volume
}
