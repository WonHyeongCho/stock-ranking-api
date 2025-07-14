package kpay.stocktopapi.dto

import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.enum.TopTags
import org.springframework.data.domain.Sort

data class StockTopQueryRequest(
    val tag: TopTags,
    override val page: Int = 1,
    override val size: Int = 10,
    override var order: Sort.Direction = Sort.Direction.DESC,
) : PageRequest
