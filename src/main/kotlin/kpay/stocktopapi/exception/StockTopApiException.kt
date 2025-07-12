package kpay.stocktopapi.exception

import kpay.stocktopapi.enum.ErrorCodes

class StockTopApiException(
    val errorCode: ErrorCodes,
    val errorMessageForClient: String? = null,
    errorMessage: String,
    cause: Throwable,
) : RuntimeException(errorMessage, cause)
