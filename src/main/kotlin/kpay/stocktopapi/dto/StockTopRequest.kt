package kpay.stocktopapi.dto

import jakarta.validation.constraints.Min
import kpay.stocktopapi.dto.common.PageRequest
import kpay.stocktopapi.enum.TopTags
import org.springframework.data.domain.Sort

data class StockTopRequest(
    val tag: TopTags,
    @field:Min(value = 1, message = "페이지는 1 이상이어야 합니다")
    override val page: Int = 1,
    @field:Min(value = 1, message = "사이즈는 1 이상이어야 합니다")
    override val size: Int = 10,
    override var order: Sort.Direction = Sort.Direction.DESC,
) : PageRequest
