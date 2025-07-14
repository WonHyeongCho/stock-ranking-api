package kpay.stocktopapi.dto.common

import org.springframework.data.domain.Sort

interface PageRequest {
    val page: Int
    val size: Int
    val order: Sort.Direction
}
