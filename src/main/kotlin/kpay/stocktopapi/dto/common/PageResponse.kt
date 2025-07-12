package kpay.stocktopapi.dto.common

data class PageResponse<T>(
    val page: Int,
    val size: Int,
    val total: Int,
    val totalPages: Int,
    val content: List<T>,
)
