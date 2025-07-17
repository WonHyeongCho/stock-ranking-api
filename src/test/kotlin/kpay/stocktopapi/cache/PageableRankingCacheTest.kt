package kpay.stocktopapi.cache

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.springframework.data.domain.Sort

class PageableRankingCacheTest :
    FunSpec({
        lateinit var cache: PageableRankingCache<String, Double, TestRankingValue>

        beforeTest {
            cache = object : PageableRankingCache<String, Double, TestRankingValue>() {}
        }

        context("캐시 조회 테스트") {
            test("getValue는 키에 맞는 캐시에 값을 반환한다.") {
                val key = "testKey"
                val value = TestRankingValue(123.45)

                cache.update(key, value)

                val result: TestRankingValue? = cache.getValue(key)

                result?.getSortValue() shouldBe value.getSortValue()
            }

            test("getValue는 키에 매핑된 값이 없으면 NULL을 반환한다.") {
                val key = "nullKey"

                val result: TestRankingValue? = cache.getValue(key)

                result shouldBe null
            }
        }

        context("캐시 업데이트 테스트") {
            test("새로운 키로 값을 업데이트하면 캐시에 저장되어야 한다.") {
                val key = "STOCK_001"
                val value = TestRankingValue(100.0)

                cache.update(key, value)

                val result = cache.getValue(key)
                result shouldNotBe null
                result!!.getSortValue() shouldBe 100.0
            }

            test("기존 키의 값을 업데이트하면 새로운 값으로 덮어써져야 한다.") {
                val key = "STOCK_001"
                val oldValue = TestRankingValue(100.0)
                val newValue = TestRankingValue(200.0)

                cache.update(key, oldValue)
                cache.update(key, newValue)

                val result = cache.getValue(key)
                result shouldNotBe null
                result!!.getSortValue() shouldBe 200.0
            }
        }

        context("캐시 초기화 테스트") {
            test("데이터가 있는 캐시에서 reset 호출하면 모든 데이터가 삭제되어야 한다") {
                cache.update("STOCK_001", TestRankingValue(1000.0))
                cache.update("STOCK_002", TestRankingValue(900.0))
                cache.update("STOCK_003", TestRankingValue(800.0))

                val beforeReset = cache.getValue("STOCK_001")
                beforeReset?.getSortValue() shouldBe 1000.0

                cache.reset()

                val afterReset = cache.getValue("STOCK_001")
                afterReset?.getSortValue() shouldBe null

                val pageRequest = TestPageRequest(page = 1, size = 3, order = Sort.Direction.DESC)
                val pageResult = cache.getPage(pageRequest)
                pageResult.total shouldBe 0
                pageResult.content.size shouldBe 0
            }
        }
    })
