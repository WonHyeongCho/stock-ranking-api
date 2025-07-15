package kpay.stocktopapi.cache.data

data class StockView(
    private val viewCount: Int,
) : RankingValue<Int> {
    override fun getSortValue(): Int = viewCount
}
