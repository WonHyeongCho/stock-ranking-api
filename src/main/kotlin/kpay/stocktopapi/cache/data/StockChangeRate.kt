package kpay.stocktopapi.cache.data

data class StockChangeRate(
    val currentPrice: Double,
    val yesterdayPrice: Double?,
) : RankingValue<Double> {
    override fun getSortValue(): Double =
        if (yesterdayPrice != null && yesterdayPrice != 0.0) {
            ((currentPrice - yesterdayPrice) / yesterdayPrice) * 100
        } else {
            0.0
        }
}
