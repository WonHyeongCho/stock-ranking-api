package kpay.stocktopapi.cache.data

data class StockVolume(
    private val volume: Int,
) : RankingValue<Int> {
    override fun getSortValue(): Int = volume
}
