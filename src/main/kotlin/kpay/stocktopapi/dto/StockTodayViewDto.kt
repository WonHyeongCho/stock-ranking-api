package kpay.stocktopapi.dto

import java.util.UUID

data class StockTodayViewDto(
    val id: Long,
    val stockId: UUID,
    val viewCount: Int,
)
