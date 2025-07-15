package kpay.stocktopapi.exception

import kpay.stocktopapi.enum.ErrorCodes

class StockTopApiException(
    val errorCode: ErrorCodes,
    val errorMessageForClient: String? = null,
    errorMessage: String,
    cause: Throwable? = null,
) : RuntimeException(errorMessage, cause)
