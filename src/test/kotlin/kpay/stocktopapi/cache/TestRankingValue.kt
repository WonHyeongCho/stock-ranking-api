package kpay.stocktopapi.cache

import kpay.stocktopapi.cache.core.RankingValue

data class TestRankingValue(
    private val value: Double,
) : RankingValue<Double> {
    override fun getSortValue(): Double = value
}
