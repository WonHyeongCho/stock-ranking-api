package kpay.stocktopapi.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "stock_today_views")
class StockTodayView (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L,
    var viewCount: Int = 0,

    @OneToOne
    @JoinColumn(name = "stock_id")
    var stock: Stock
) {
}
