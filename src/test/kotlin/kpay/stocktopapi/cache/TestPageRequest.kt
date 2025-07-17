package kpay.stocktopapi.cache

import kpay.stocktopapi.dto.common.PageRequest
import org.springframework.data.domain.Sort

data class TestPageRequest(
    override val page: Int,
    override val size: Int,
    override val order: Sort.Direction,
) : PageRequest
