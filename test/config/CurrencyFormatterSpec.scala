/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package config

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpecLike

class CurrencyFormatterSpec extends AnyWordSpecLike with Matchers {

  "CurrencyFormatter must correctly render a value" which {

    "has no decimal places" in {
      CurrencyFormatter.currencyFormat(BigDecimal(50)) mustBe "£50"
    }

    "has one decimal place" in {
      CurrencyFormatter.currencyFormat(BigDecimal(50.1)) mustBe "£50.10"
    }

    "has two decimal places" in {
      CurrencyFormatter.currencyFormat(BigDecimal(50.11)) mustBe "£50.11"
    }

    "has decimal places with only zeros" in {
      CurrencyFormatter.currencyFormat(BigDecimal(50.0))  mustBe "£50"
      CurrencyFormatter.currencyFormat(BigDecimal(50.00)) mustBe "£50"
    }

    "has more than two decimal places" in {
      CurrencyFormatter.currencyFormat(BigDecimal(50.1234)) mustBe "£50.12"
    }

    "is 4 digits or larger" in {
      CurrencyFormatter.currencyFormat(BigDecimal(5000))     mustBe "£5,000"
      CurrencyFormatter.currencyFormat(BigDecimal(500000))   mustBe "£500,000"
      CurrencyFormatter.currencyFormat(BigDecimal(50000000)) mustBe "£50,000,000"
    }
  }
}
