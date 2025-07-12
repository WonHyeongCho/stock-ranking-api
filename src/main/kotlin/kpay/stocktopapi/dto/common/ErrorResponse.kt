package kpay.stocktopapi.dto.common

import kpay.stocktopapi.enum.ErrorCodes

data class ErrorResponse(
    val errorCode: String,
    val errorMessage: String,
) {
    constructor(errorCode: ErrorCodes) : this(errorCode.name, errorCode.errorMessage)
}
