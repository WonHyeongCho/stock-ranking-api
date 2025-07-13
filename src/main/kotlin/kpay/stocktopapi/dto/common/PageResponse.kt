package kpay.stocktopapi.dto.common

import org.springframework.data.domain.Page

data class PageResponse<T>(
    val page: Int,
    val size: Int,
    val total: Long,
    val totalPages: Int,
    val content: List<T>,
) {
    companion object {
        fun <T> from(page: Page<T>): PageResponse<T> =
            PageResponse(
                page = page.number,
                size = page.size,
                total = page.totalElements,
                totalPages = page.totalPages,
                content = page.content,
            )
    }
}
