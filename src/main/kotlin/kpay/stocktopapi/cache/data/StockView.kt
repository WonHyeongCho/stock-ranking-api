package kpay.stocktopapi.cache.data

import kpay.stocktopapi.cache.core.RankingValue

data class StockView(
    private val viewCount: Int,
) : RankingValue<Int> {
    override fun getSortValue(): Int = viewCount
}
