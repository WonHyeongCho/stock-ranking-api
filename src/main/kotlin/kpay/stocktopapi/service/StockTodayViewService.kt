package kpay.stocktopapi.service

import kpay.stocktopapi.dto.StockTodayViewCreateParam
import kpay.stocktopapi.dto.StockTodayViewDto
import kpay.stocktopapi.dto.StockTodayViewFindParam
import kpay.stocktopapi.entity.StockTodayView
import kpay.stocktopapi.repository.StockTodayViewRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service

@Service
class StockTodayViewService(
    private val repository: StockTodayViewRepository,
) {
    fun getTopStockTodayView(param: StockTodayViewFindParam): Page<StockTodayViewDto> {
        val sort = Sort.by(Sort.Direction.DESC, StockTodayView::viewCount.name)
        val pageRequest = param.toPageable(sort)
        return repository.findAll(pageRequest).map { it.toDto() }
    }

    fun createStockTodayViews(params: List<StockTodayViewCreateParam>) {
        val stockTodayViews = params.map { StockTodayView.from(it) }
        repository.saveAll(stockTodayViews)
    }
}
