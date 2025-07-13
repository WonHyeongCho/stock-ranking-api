package kpay.stocktopapi.dto

import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort

data class StockTodayViewFindParam(
    val page: Int = 1,
    val size: Int = 10,
) {
    fun toPageable(sort: Sort): Pageable =
        PageRequest.of(
            page.coerceAtLeast(1) - 1,
            size,
            sort,
        )
}
