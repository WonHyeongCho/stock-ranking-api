package kpay.stocktopapi.dto

import java.time.LocalDate

data class StockDailyInfoDto(
    val id: Long = 0,
    val price: Double,
    val volume: Int,
    val tradeDate: LocalDate,
)
