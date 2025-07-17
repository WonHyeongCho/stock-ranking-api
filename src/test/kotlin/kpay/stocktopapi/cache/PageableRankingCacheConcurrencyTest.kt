package kpay.stocktopapi.cache

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.concurrent.ConcurrentLinkedQueue

class PageableRankingCacheConcurrencyTest :
    FunSpec({
        lateinit var cache: PageableRankingCache<String, Double, TestRankingValue>
        val secureRandom = java.security.SecureRandom()

        beforeTest {
            cache = object : PageableRankingCache<String, Double, TestRankingValue>() {}
        }

        test("getValue는 여러 스레드에서 동시 호출 시 정상적으로 동작해야 한다.") {
            val keys = (1..1000).map { "stock_$it" }

            keys.forEach { cache.update(it, TestRankingValue(secureRandom.nextDouble())) }

            val threads =
                (1..10).map {
                    Thread {
                        repeat(100) {
                            val key = keys.random()
                            cache.getValue(key)
                        }
                    }
                }

            threads.forEach { it.start() }
            threads.forEach { it.join() }

            keys.take(10).forEach {
                cache.getValue(it) shouldNotBe null
            }
        }

        test("update는 여러 스레드에서 동시 호출 시 정상적으로 동작해야 한다.") {
            val key = "test_key"
            val exceptions = ConcurrentLinkedQueue<Exception>()

            val threads =
                (1..100).map { threadId ->
                    Thread {
                        try {
                            cache.update(key, TestRankingValue(threadId.toDouble()))
                        } catch (e: Exception) {
                            synchronized(exceptions) { exceptions.add(e) }
                        }
                    }
                }

            threads.forEach { it.start() }
            threads.forEach { it.join() }

            exceptions.size shouldBe 0
            val finalValue = cache.getValue(key)?.getSortValue()
            finalValue shouldNotBe null
            finalValue shouldBeIn (1..100).map { it.toDouble() }
        }

        test("getValue는 update와 동시에 호출되어도 안전하게 동작해야 한다.") {
            val key = "testKey"
            val initialValue = TestRankingValue(100.0)

            cache.update(key, initialValue)

            val results = ConcurrentLinkedQueue<TestRankingValue?>()
            val exceptions = ConcurrentLinkedQueue<Exception>()

            val readThreads =
                (1..10).map { threadId ->
                    Thread {
                        try {
                            repeat(100) {
                                val result = cache.getValue(key)
                                results.add(result)
                                Thread.sleep(1) // 약간의 지연으로 경합 상황 유도
                            }
                        } catch (e: Exception) {
                            exceptions.add(e)
                        }
                    }
                }

            val writeThreads =
                (1..3).map { threadId ->
                    Thread {
                        try {
                            repeat(50) {
                                val newValue = TestRankingValue(200.0 + threadId * 10)
                                cache.update(key, newValue)
                                Thread.sleep(2)
                            }
                        } catch (e: Exception) {
                            exceptions.add(e)
                        }
                    }
                }

            (readThreads + writeThreads).forEach { it.start() }
            (readThreads + writeThreads).forEach { it.join() }

            exceptions.size shouldBe 0
            results.forEach { result ->
                result shouldNotBe null
                result!!.getSortValue() shouldBeGreaterThan 0.0
            }
            cache.getValue(key) shouldNotBe null
        }
    })
