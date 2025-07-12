package kpay.stocktopapi.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import kpay.stocktopapi.dto.StockCreateParam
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
    @OneToOne(mappedBy = "stock", cascade = [CascadeType.ALL], orphanRemoval = true)
    lateinit var todayView: StockTodayView

    companion object {
        fun from(param: StockCreateParam): Stock {
            return Stock(
                code = param.code,
                name = param.name,
            ).apply {
                dailyInfos.addAll(param.dailyInfos.map { StockDailyInfo.from(it, this)})
                todayView = StockTodayView(stock = this)
            }
        }
    }
}