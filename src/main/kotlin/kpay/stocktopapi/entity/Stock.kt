package kpay.stocktopapi.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockSummaryDto
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "stocks")
class Stock(
    @Id
    var id: UUID = UUID.randomUUID(),
    var code: String = "",
    var name: String = "",
    @OneToMany(mappedBy = "stock", cascade = [CascadeType.ALL], orphanRemoval = true)
    var dailyInfos: MutableList<StockDailyInfo> = mutableListOf(),
) {
    companion object {
        fun from(param: StockCreateParam): Stock =
            Stock(
                code = param.code,
                name = param.name,
            ).apply {
                dailyInfos.addAll(param.dailyInfos.map { StockDailyInfo.from(it, this) })
            }
    }

    fun toSummaryDto(): StockSummaryDto {
        val todayPrice =
            dailyInfos
                .firstOrNull {
                    it.tradeDate == LocalDate.now()
                }?.price ?: 0.0
        return StockSummaryDto(
            id = id,
            code = code,
            name = name,
            price = todayPrice,
            todayChangeRate = getTodayChangeRate(todayPrice),
        )
    }

    private fun getTodayChangeRate(todayPrice: Double): Double {
        val yesterdayPrice =
            dailyInfos
                .firstOrNull {
                    it.tradeDate == LocalDate.now().minusDays(1)
                }?.price
        // TODO - 둘다 Null 일경우에 대한 처리, 1. 전날 가격이 없을 수 있음 -> 최초가???, 오늘 가격이 없는 경우 시작 안했으므로 0.0
        val changeRate =
            yesterdayPrice?.let { yesterday ->
                if (todayPrice != 0.0) {
                    ((todayPrice - yesterday) / yesterday) * 100
                } else {
                    null
                }
            } ?: 0.0
        return changeRate
    }
}
