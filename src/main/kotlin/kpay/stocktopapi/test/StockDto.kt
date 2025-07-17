package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockDailyInfoDto
import java.util.UUID

data class StockDto(
    val id: UUID,
    val code: String,
    val name: String,
    val dailyInfos: List<StockDailyInfoDto>,
)
