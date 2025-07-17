package kpay.stocktopapi.service

import io.kotest.core.spec.style.FunSpec
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockDailyInfoDto
import kpay.stocktopapi.entity.Stock
import kpay.stocktopapi.repository.StockRepository
import java.time.LocalDate

class StockServiceTest :
    FunSpec({
        val repository = mockk<StockRepository>()
        val stockService = StockService(repository)

        beforeEach {
            clearAllMocks()
        }

        test("createStocks는 StockCreateParam을 Stock으로 변환하여 모두 저장해야 한다") {
            val params =
                listOf(
                    StockCreateParam(
                        "12330",
                        "현대모비스",
                        listOf(
                            StockDailyInfoDto(
                                price = 10000.0,
                                volume = 1000,
                                tradeDate = LocalDate.of(2025, 7, 17),
                            ),
                            StockDailyInfoDto(
                                price = 9000.0,
                                volume = 4432,
                                tradeDate = LocalDate.of(2025, 7, 16),
                            ),
                        ),
                    ),
                    StockCreateParam(
                        "96770",
                        "SK이노베이션",
                        listOf(
                            StockDailyInfoDto(
                                price = 95400.0,
                                volume = 5000,
                                tradeDate = LocalDate.of(2025, 7, 17),
                            ),
                            StockDailyInfoDto(
                                price = 85430.0,
                                volume = 1255,
                                tradeDate = LocalDate.of(2025, 7, 16),
                            ),
                        ),
                    ),
                )
            val stocks = params.map { Stock.from(it) }
            every { repository.saveAll(any<List<Stock>>()) } returns stocks

            stockService.createStocks(params)

            verify(exactly = 1) { repository.saveAll<Stock>(any()) }
        }

//        test("createStocks should handle empty params list") {
//            // given
//            val mockRepository = mockk<StockRepository>()
//            val stockService = StockService(mockRepository)
//
//            val emptyParams = emptyList<StockCreateParam>()
//
//            every { mockRepository.saveAll(any()) } returns emptyList()
//
//            // when
//            stockService.createStocks(emptyParams)
//
//            // then
//            verify(exactly = 1) { mockRepository.saveAll(emptyList()) }
//        }
    })
