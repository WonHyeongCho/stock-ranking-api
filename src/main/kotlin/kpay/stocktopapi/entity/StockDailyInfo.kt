package kpay.stocktopapi.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import kpay.stocktopapi.dto.StockDailyInfoDto
import java.time.LocalDate

@Entity
@Table(name = "stock_daily_infos")
class StockDailyInfo(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L,
    var price: Double = 0.0,
    var volume: Int = 0,
    var tradeDate: LocalDate = LocalDate.now(),
) {
    @ManyToOne
    @JoinColumn(name = "stock_id")
    lateinit var stock: Stock

    companion object {
        fun from(
            dto: StockDailyInfoDto,
            stock: Stock,
        ): StockDailyInfo =
            StockDailyInfo(
                price = dto.price,
                volume = dto.volume,
                tradeDate = dto.tradeDate,
            ).apply {
                this.stock = stock
            }
    }

    fun toDto(): StockDailyInfoDto =
        StockDailyInfoDto(
            id = id,
            price = price,
            volume = volume,
            tradeDate = tradeDate,
        )
}
