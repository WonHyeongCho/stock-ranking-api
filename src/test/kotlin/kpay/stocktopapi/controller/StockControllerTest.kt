package kpay.stocktopapi.controller

import io.kotest.core.spec.style.FunSpec
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kpay.stocktopapi.domain.StockRankingService
import kpay.stocktopapi.dto.StockTopRequest
import kpay.stocktopapi.dto.StockTopResponse
import kpay.stocktopapi.dto.common.PageResponse
import kpay.stocktopapi.enum.ErrorCodes
import kpay.stocktopapi.enum.TopTags
import kpay.stocktopapi.exception.StockTopApiException
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.util.UUID

class StockControllerTest :
    FunSpec({
        val stockRankingService = mockk<StockRankingService>()
        val stockController = StockController(stockRankingService)

        val mockMvc: MockMvc =
            MockMvcBuilders
                .standaloneSetup(stockController)
                .setControllerAdvice(kpay.stocktopapi.exception.ExceptionHandler())
                .build()

        beforeEach {
            clearAllMocks()
        }

        test("조회 태그로 랭킹 주식을 조회한다.") {
            val request =
                StockTopRequest(
                    tag = TopTags.POPULAR,
                    page = 1,
                    size = 10,
                )

            val response =
                PageResponse(
                    page = 1,
                    size = 10,
                    total = 2,
                    totalPages = 1,
                    content =
                        listOf(
                            StockTopResponse(
                                id = UUID.randomUUID(),
                                name = "삼성전자",
                                code = "005930",
                                currentPrice = 75000.0,
                                changeRate = "2.50",
                                volume = 1000000,
                                viewCount = 12345,
                            ),
                            StockTopResponse(
                                id = UUID.randomUUID(),
                                name = "SK하이닉스",
                                code = "000660",
                                currentPrice = 125000.0,
                                changeRate = "1.20",
                                volume = 800000,
                                viewCount = 9876,
                            ),
                        ),
                )

            every { stockRankingService.getTopStocksByTag(request) } returns response

            mockMvc
                .perform(
                    get("/v1/stocks/top")
                        .queryParam("tag", "POPULAR")
                        .queryParam("page", "1")
                        .queryParam("size", "10"),
                ).andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.content").isArray)
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("삼성전자"))
                .andExpect(jsonPath("$.content[0].code").value("005930"))
                .andExpect(jsonPath("$.content[0].currentPrice").value(75000.0))
                .andExpect(jsonPath("$.content[0].changeRate").value("2.50"))
                .andExpect(jsonPath("$.content[0].volume").value(1000000))
                .andExpect(jsonPath("$.content[0].viewCount").value(12345))
        }

        test("잘못된 파라미터로 전달되면 400 Bad Request를 응답한다.") {
            // when & then
            mockMvc
                .perform(
                    get("/v1/stocks/top")
                        .param("tag", "INVALID_TAG")
                        .param("page", "1")
                        .param("size", "10"),
                ).andExpect(status().isBadRequest)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errorCode").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.errorMessage").value("잘못된 입력입니다."))
        }

        test("서비스에서 FIND_STOCK_FAILED 예외가 발생하면 500을 응답한다") {
            val request =
                StockTopRequest(
                    tag = TopTags.POPULAR,
                    page = 1,
                    size = 10,
                )

            every { stockRankingService.getTopStocksByTag(request) } throws
                StockTopApiException(
                    errorCode = ErrorCodes.FIND_STOCK_FAILED,
                    errorMessage = "주식 조회 중 오류가 발생했습니다",
                )

            mockMvc
                .perform(
                    get("/v1/stocks/top")
                        .param("tag", "POPULAR")
                        .param("page", "1")
                        .param("size", "10"),
                ).andExpect(status().isInternalServerError)
                .andExpect(jsonPath("$.errorCode").value("FIND_STOCK_FAILED"))
                .andExpect(jsonPath("$.errorMessage").value("요청한 주식을 찾는데 실패했습니다."))
        }
    })
