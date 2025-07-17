package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.data.RankingValue

data class TestRankingValue(
    private val value: Double,
) : RankingValue<Double> {
    override fun getSortValue(): Double = value
}
