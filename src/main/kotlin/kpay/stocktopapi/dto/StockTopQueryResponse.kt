package kpay.stocktopapi.dto

data class StockTopQueryResponse(
    val name: String,
    val code: String,
    val currentPrice: Double,
    val changeRate: String,
) {
    companion object {
        fun from(dto: StockSummaryDto): StockTopQueryResponse =
            StockTopQueryResponse(
                name = dto.name,
                code = dto.code,
                currentPrice = dto.price,
                changeRate = String.format("%.2f", dto.todayChangeRate),
            )
    }
}
