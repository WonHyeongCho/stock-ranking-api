package kpay.stocktopapi.dto

data class StockTopQueryResponse(
    val name: String,
    val code: String,
    val currentPrice: Double,
    val changeRate: String,
) {
    companion object {
        fun from(
            dto: StockDto,
            currentPrice: Double,
            changeRate: Double,
        ): StockTopQueryResponse =
            StockTopQueryResponse(
                name = dto.name,
                code = dto.code,
                currentPrice = currentPrice,
                changeRate = String.format("%.2f", changeRate),
            )
    }
}
