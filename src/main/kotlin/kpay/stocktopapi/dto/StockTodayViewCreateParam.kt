package kpay.stocktopapi.dto

import java.util.UUID

data class StockTodayViewCreateParam(
    val stockId: UUID,
    val viewCount: Int = 0,
)
