package kpay.stocktopapi.dto

import java.time.LocalDate

data class StockDailyInfoDto(
    val price: Double,
    val volume: Double,
    val tradeDate: LocalDate,
)