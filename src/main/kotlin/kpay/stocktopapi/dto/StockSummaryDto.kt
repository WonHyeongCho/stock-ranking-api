package kpay.stocktopapi.dto

import java.util.UUID

data class StockSummaryDto(
    val id: UUID,
    val code: String,
    val name: String,
    val price: Double,
    val todayChangeRate: Double,
)
