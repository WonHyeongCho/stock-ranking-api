package kpay.stocktopapi.dto

import java.util.UUID

data class StockBasicInfoDto(
    val id: UUID,
    val code: String,
    val name: String,
)
