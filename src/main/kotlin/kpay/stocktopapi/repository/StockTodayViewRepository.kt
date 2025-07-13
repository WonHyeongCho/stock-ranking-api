package kpay.stocktopapi.repository

import kpay.stocktopapi.entity.StockTodayView
import org.springframework.data.jpa.repository.JpaRepository

interface StockTodayViewRepository : JpaRepository<StockTodayView, Long>
