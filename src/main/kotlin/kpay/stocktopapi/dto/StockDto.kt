package kpay.stocktopapi.dto

import java.util.UUID

data class StockDto(
    val id: UUID,
    val code: String,
    val name: String,
    val dailyInfos: List<StockDailyInfoDto>,
)
