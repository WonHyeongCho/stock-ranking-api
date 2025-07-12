package kpay.stocktopapi.enum

import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode

enum class ErrorCodes(
    val errorMessage: String,
    val httpStatusCode: HttpStatusCode,
) {
    INTERNAL_SERVER_ERROR("예상치 못한 에러가 발생했습니다. 관리자에게 문의해주세요.", HttpStatus.INTERNAL_SERVER_ERROR),
}
