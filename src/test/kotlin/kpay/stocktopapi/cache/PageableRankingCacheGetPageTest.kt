package kpay.stocktopapi.cache

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.springframework.data.domain.Sort

class PageableRankingCacheGetPageTest :
    FunSpec({
        lateinit var cache: PageableRankingCache<String, Double, TestRankingValue>

        beforeTest {
            cache = object : PageableRankingCache<String, Double, TestRankingValue>() {}
            cache.update("STOCK_001", TestRankingValue(1000.0))
            cache.update("STOCK_002", TestRankingValue(900.0))
            cache.update("STOCK_003", TestRankingValue(800.0))
            cache.update("STOCK_004", TestRankingValue(700.0))
            cache.update("STOCK_005", TestRankingValue(600.0))
            cache.update("STOCK_006", TestRankingValue(500.0))
            cache.update("STOCK_007", TestRankingValue(400.0))
            cache.update("STOCK_008", TestRankingValue(300.0))
            cache.update("STOCK_009", TestRankingValue(200.0))
            cache.update("STOCK_010", TestRankingValue(100.0))
        }

        test("첫 번째 페이지 조회 - DESC 정렬되어 조회된다. 페이지 정보와 데이터가 일치한다.") {
            val pageRequest = TestPageRequest(page = 1, size = 3, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 1
            result.size shouldBe 3
            result.total shouldBe 10
            result.totalPages shouldBe 4
            result.content.size shouldBe 3

            result.content[0].first shouldBe "STOCK_001"
            result.content[0].second.getSortValue() shouldBe 1000.0
            result.content[1].first shouldBe "STOCK_002"
            result.content[1].second.getSortValue() shouldBe 900.0
            result.content[2].first shouldBe "STOCK_003"
            result.content[2].second.getSortValue() shouldBe 800.0
        }

        test("두 번째 페이지 조회 - DESC 정렬되어 조회된다. 페이지 정보와 데이터가 일치한다.") {
            val pageRequest = TestPageRequest(page = 2, size = 3, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 2
            result.size shouldBe 3
            result.total shouldBe 10
            result.totalPages shouldBe 4
            result.content.size shouldBe 3

            result.content[0].first shouldBe "STOCK_004"
            result.content[0].second.getSortValue() shouldBe 700.0
            result.content[1].first shouldBe "STOCK_005"
            result.content[1].second.getSortValue() shouldBe 600.0
            result.content[2].first shouldBe "STOCK_006"
            result.content[2].second.getSortValue() shouldBe 500.0
        }

        test("마지막 페이지 조회 - 마지막 페이지는 남은 결과만 조회된다.") {
            val pageRequest = TestPageRequest(page = 4, size = 3, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 4
            result.size shouldBe 3
            result.total shouldBe 10
            result.totalPages shouldBe 4
            result.content.size shouldBe 1

            result.content[0].first shouldBe "STOCK_010"
            result.content[0].second.getSortValue() shouldBe 100.0
        }

        test("첫 번째 페이지 조회 - ASC 정렬되어 조회된다. 페이지 정보와 데이터가 일치한다.") {
            val pageRequest = TestPageRequest(page = 1, size = 3, order = Sort.Direction.ASC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 1
            result.size shouldBe 3
            result.total shouldBe 10
            result.totalPages shouldBe 4
            result.content.size shouldBe 3

            result.content[0].first shouldBe "STOCK_010"
            result.content[0].second.getSortValue() shouldBe 100.0
            result.content[1].first shouldBe "STOCK_009"
            result.content[1].second.getSortValue() shouldBe 200.0
            result.content[2].first shouldBe "STOCK_008"
            result.content[2].second.getSortValue() shouldBe 300.0
        }

        test("큰 페이지 사이즈로 모든 데이터 조회하면 모든 데이터가 조회된다.") {
            val pageRequest = TestPageRequest(page = 1, size = 20, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 1
            result.size shouldBe 20
            result.total shouldBe 10
            result.totalPages shouldBe 1
            result.content.size shouldBe 10

            result.content[0].first shouldBe "STOCK_001"
            result.content[0].second.getSortValue() shouldBe 1000.0
            result.content[1].first shouldBe "STOCK_002"
            result.content[1].second.getSortValue() shouldBe 900.0
            result.content[2].first shouldBe "STOCK_003"
            result.content[2].second.getSortValue() shouldBe 800.0
            result.content[3].first shouldBe "STOCK_004"
            result.content[3].second.getSortValue() shouldBe 700.0
            result.content[4].first shouldBe "STOCK_005"
            result.content[4].second.getSortValue() shouldBe 600.0
            result.content[5].first shouldBe "STOCK_006"
            result.content[5].second.getSortValue() shouldBe 500.0
            result.content[6].first shouldBe "STOCK_007"
            result.content[6].second.getSortValue() shouldBe 400.0
            result.content[7].first shouldBe "STOCK_008"
            result.content[7].second.getSortValue() shouldBe 300.0
            result.content[8].first shouldBe "STOCK_009"
            result.content[8].second.getSortValue() shouldBe 200.0
            result.content[9].first shouldBe "STOCK_010"
            result.content[9].second.getSortValue() shouldBe 100.0
        }

        test("존재하지 않는 페이지를 조회하면 빈 데이터가 반환된다.") {
            val pageRequest = TestPageRequest(page = 10, size = 3, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 10
            result.size shouldBe 3
            result.total shouldBe 10
            result.totalPages shouldBe 4
            result.content.size shouldBe 0
        }

        test("빈 캐시에서 페이지 조회하면 빈 데이터가 반환된다.") {
            cache.reset()

            val pageRequest = TestPageRequest(page = 1, size = 5, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 1
            result.size shouldBe 5
            result.total shouldBe 0
            result.totalPages shouldBe 1
            result.content.size shouldBe 0
        }

        test("페이지 사이즈 1로 조회하면 1개의 데이터만 조회된다.") {
            val pageRequest = TestPageRequest(page = 1, size = 1, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 1
            result.size shouldBe 1
            result.total shouldBe 10
            result.totalPages shouldBe 10
            result.content.size shouldBe 1

            result.content[0].first shouldBe "STOCK_001"
            result.content[0].second.getSortValue() shouldBe 1000.0
        }

        test("동일한 값을 가진 항목들의 페이지 조회하면 정렬된 후 결과가 조회된다.") {
            cache.reset()

            cache.update("STOCK_A", TestRankingValue(500.0))
            cache.update("STOCK_B", TestRankingValue(500.0))
            cache.update("STOCK_C", TestRankingValue(500.0))
            cache.update("STOCK_D", TestRankingValue(400.0))
            cache.update("STOCK_E", TestRankingValue(400.0))

            val pageRequest = TestPageRequest(page = 1, size = 10, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.total shouldBe 5
            result.content.size shouldBe 5

            // 동일한 값들은 키 순서로 정렬됨
            val firstThree = result.content.take(3)
            firstThree.all { it.second.getSortValue() == 500.0 } shouldBe true

            val lastTwo = result.content.takeLast(2)
            lastTwo.all { it.second.getSortValue() == 400.0 } shouldBe true
        }

        test("딱 맞아떨어진 페이지 조회 시 경계값이 정렬된 상태로 조회된다.") {
            val pageRequest = TestPageRequest(page = 2, size = 5, order = Sort.Direction.DESC)
            val result = cache.getPage(pageRequest)

            result.page shouldBe 2
            result.size shouldBe 5
            result.total shouldBe 10
            result.totalPages shouldBe 2
            result.content.size shouldBe 5

            result.content[0].first shouldBe "STOCK_006"
            result.content[4].first shouldBe "STOCK_010"
        }

        test("기존 데이터에서 캐시 업데이트 하면 업데이트 된 결과가 조회된다.") {
            val pageRequest = TestPageRequest(page = 1, size = 3, order = Sort.Direction.DESC)

            cache.update("STOCK_NEW", TestRankingValue(1500.0))

            val result = cache.getPage(pageRequest)

            result.total shouldBe 11
            result.content[0].first shouldBe "STOCK_NEW"
            result.content[0].second.getSortValue() shouldBe 1500.0

            result.content[1].first shouldBe "STOCK_001"
            result.content[1].second.getSortValue() shouldBe 1000.0
        }
    })
