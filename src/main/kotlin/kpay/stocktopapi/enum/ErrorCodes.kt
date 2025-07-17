package kpay.stocktopapi.enum

import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode

enum class ErrorCodes(
    val errorMessage: String,
    val httpStatusCode: HttpStatusCode,
) {
    INVALID_PARAMETER("잘못된 입력입니다.", HttpStatus.BAD_REQUEST),
    STOCK_NOT_FOUND("요청한 주식을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    FIND_STOCK_FAILED("요청한 주식을 찾는데 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    INTERNAL_SERVER_ERROR("예상치 못한 에러가 발생했습니다. 관리자에게 문의해주세요.", HttpStatus.INTERNAL_SERVER_ERROR),
}
