package kpay.stocktopapi.dto

data class StockCreateParam (
    val code: String,
    val name: String,
    val dailyInfos: List<StockDailyInfoDto>
)

