package kpay.stocktopapi.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import kpay.stocktopapi.dto.StockTodayViewCreateParam
import kpay.stocktopapi.dto.StockTodayViewDto
import java.util.UUID

@Entity
@Table(name = "stock_today_views")
class StockTodayView(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L,
    var stockId: UUID,
    var viewCount: Int = 0,
) {
    companion object {
        fun from(param: StockTodayViewCreateParam): StockTodayView =
            StockTodayView(
                stockId = param.stockId,
                viewCount = param.viewCount,
            )
    }

    fun toDto(): StockTodayViewDto =
        StockTodayViewDto(
            id = id,
            stockId = stockId,
            viewCount = viewCount,
        )
}
