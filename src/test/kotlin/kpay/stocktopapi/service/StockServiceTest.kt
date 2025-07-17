package kpay.stocktopapi.service

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kpay.stocktopapi.dto.StockCreateParam
import kpay.stocktopapi.dto.StockDailyInfoDto
import kpay.stocktopapi.entity.Stock
import kpay.stocktopapi.repository.StockRepository
import java.time.LocalDate
import java.util.UUID

class StockServiceTest :
    FunSpec({
        val repository = mockk<StockRepository>()
        val stockService = StockService(repository)

        beforeEach {
            clearAllMocks()
        }

        test("createStocks는 StockCreateParam을 Stock으로 변환하여 모두 저장해야 한다.") {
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

        test("getStockBasicInfoMapByCodes는 주어진 코드를 사용하여 DB에서 데이터를 조회하고, StockBasicInfoDto Map으로 반환해야 한다.") {
            val codes = listOf("12345", "67890")
            val stockEntities =
                listOf(
                    Stock(
                        id = UUID.randomUUID(), // 필요시 실제 엔티티의 필드값에 맞게 코드 수정
                        code = "12345",
                        name = "StockA",
                    ),
                    Stock(
                        id = UUID.randomUUID(),
                        code = "67890",
                        name = "StockB",
                    ),
                )
            every { repository.findAllByCodeIn(codes) } returns stockEntities

            val result = stockService.getStockBasicInfoMapByCodes(codes)

            result.size shouldBe 2
            result["12345"]?.code shouldBe "12345"
            result["12345"]?.name shouldBe "StockA"
            result["67890"]?.code shouldBe "67890"
            result["67890"]?.name shouldBe "StockB"
        }

        test("getStockBasicInfoMapByCodes는 DB 조회할 때 데이터가 없으면 빈 Map을 반환한다.") {
            val codes = listOf("12345", "67890")
            every { repository.findAllByCodeIn(codes) } returns emptyList()

            val result = stockService.getStockBasicInfoMapByCodes(codes)

            result.size shouldBe 0
        }
    })
