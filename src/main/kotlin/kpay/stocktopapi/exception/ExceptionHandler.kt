package kpay.stocktopapi.exception

import kpay.stocktopapi.dto.common.ErrorResponse
import kpay.stocktopapi.enum.ErrorCodes
import kpay.stocktopapi.util.logger
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ExceptionHandler {
    @ExceptionHandler(Exception::class)
    fun handleException(e: Exception): ResponseEntity<ErrorResponse> {
        logger().error("정의하지 않은 에러가 발생했습니다.", e)
        return ResponseEntity
            .status(ErrorCodes.INTERNAL_SERVER_ERROR.httpStatusCode)
            .body(
                ErrorResponse(ErrorCodes.INTERNAL_SERVER_ERROR),
            )
    }

    @ExceptionHandler(StockTopApiException::class)
    fun handleStockTopApiException(e: StockTopApiException): ResponseEntity<ErrorResponse> {
        logger().error("StockTopApiException이 발생했습니다.", e)
        val errorMessage = e.errorMessageForClient ?: e.errorCode.errorMessage
        return ResponseEntity
            .status(e.errorCode.httpStatusCode)
            .body(
                ErrorResponse(
                    e.errorCode.name,
                    errorMessage,
                ),
            )
    }
}
