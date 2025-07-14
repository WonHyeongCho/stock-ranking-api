package kpay.stocktopapi.init

data class StockData(
    val code: String,
    val name: String,
    val todayPrice: Double,
    val yesterdayPrice: Double,
    val volume: Int,
) {
    companion object {
        fun fromCsv(csvLine: String): StockData {
            val columns = csvLine.split(",")
            return StockData(
                columns[1],
                columns[2],
                columns[3].toDouble(),
                columns[4].toDouble(),
                columns[2].toInt(),
            )
        }
    }
}
