package kpay.stocktopapi.dto

import java.util.UUID

data class TopStockResponse(
    val id: UUID,
    val name: String,
    val code: String,
    val currentPrice: Double,
    val changeRate: String,
    val volume: Int,
    val viewCount: Int,
)
