package kpay.stocktopapi.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DoubleExtensionsTest :
    FunSpec({
        test("정수 값을 두 자리 소수점 문자열로 포맷한다.") {
            123.0.toTwoDecimalString() shouldBe "123.00"
        }

        test("소수 값을 올바르게 반올림하여 포맷한다.") {
            123.456.toTwoDecimalString() shouldBe "123.46"
            123.451.toTwoDecimalString() shouldBe "123.45"
        }

        test("작은 소수 값은 앞에 0을 붙여 두 자리 소수점으로 포맷한다.") {
            0.1.toTwoDecimalString() shouldBe "0.10"
        }

        test("작은 소수 값을 올바르게 반올림하여 포맷한다.") {
            0.999.toTwoDecimalString() shouldBe "1.00"
        }

        test("음수 값을 올바르게 포맷한다.") {
            (-123.0).toTwoDecimalString() shouldBe "-123.00"
            (-123.456).toTwoDecimalString() shouldBe "-123.46"
        }

        test("0은 두 자리 소수점으로 포맷된다.") {
            0.0.toTwoDecimalString() shouldBe "0.00"
        }
    })
