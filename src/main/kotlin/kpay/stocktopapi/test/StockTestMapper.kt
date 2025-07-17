package kpay.stocktopapi.test

import kpay.stocktopapi.dto.StockDailyInfoDto
import kpay.stocktopapi.entity.Stock

object StockTestMapper {
    fun Stock.toDto() =
        StockDto(
            id = id,
            code = code,
            name = name,
            dailyInfos =
                dailyInfos.map { dailyInfo ->
                    StockDailyInfoDto(
                        id = dailyInfo.id,
                        price = dailyInfo.price,
                        volume = dailyInfo.volume,
                        tradeDate = dailyInfo.tradeDate,
                    )
                },
        )
}
