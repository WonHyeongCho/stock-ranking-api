package kpay.stocktopapi.dto

data class StockTopQueryResponse(
    val name: String,
    val code: String,
    val currentPrice: Double,
    val changeRate: Double,
)
