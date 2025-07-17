package kpay.stocktopapi.exception

import kpay.stocktopapi.dto.common.ErrorResponse
import kpay.stocktopapi.enum.ErrorCodes
import kpay.stocktopapi.util.logger
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ExceptionHandler {
    /**
     * 정의하지 않은 에러가 발생했을 때 처리하는 핸들러입니다.
     */
    @ExceptionHandler(Exception::class)
    fun handleException(e: Exception): ResponseEntity<ErrorResponse> {
        logger().error("정의하지 않은 에러가 발생했습니다.", e)
        return ResponseEntity
            .status(ErrorCodes.INTERNAL_SERVER_ERROR.httpStatusCode)
            .body(
                ErrorResponse(ErrorCodes.INTERNAL_SERVER_ERROR),
            )
    }

    /**
     * StockTopApiException이 발생했을 때 처리하는 핸들러입니다.
     * StockTopApiException에 정의된 HTTP 상태 코드를 응답하며
     * 사용자 에러 메시지가 있을 경우 해당 메시지를, 없을 경우 기본 에러 메시지를 응답합니다.
     */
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

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleStockTopApiException(e: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        logger().error("MethodArgumentNotValidException 발생했습니다.", e)
        return ResponseEntity
            .status(ErrorCodes.INVALID_PARAMETER.httpStatusCode)
            .body(
                ErrorResponse(ErrorCodes.INVALID_PARAMETER),
            )
    }
}
