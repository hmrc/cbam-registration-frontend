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

class WeightFormatterSpec extends AnyWordSpecLike with Matchers {

  "WeightFormatter must correctly render a value" which {

    "has no decimal places" in {
      WeightFormatter.weightFormat(BigDecimal(50)) mustBe "50kg"
    }

    "has one decimal place" in {
      WeightFormatter.weightFormat(BigDecimal(50.1)) mustBe "50.1kg"
    }

    "has six decimal places" in {
      WeightFormatter.weightFormat(BigDecimal(50.123456)) mustBe "50.123456kg"
    }

    "has decimal places of only zeros" in {
      WeightFormatter.weightFormat(BigDecimal(50.0))      mustBe "50kg"
      WeightFormatter.weightFormat(BigDecimal(50.00))     mustBe "50kg"
      WeightFormatter.weightFormat(BigDecimal(50.000))    mustBe "50kg"
      WeightFormatter.weightFormat(BigDecimal(50.0000))   mustBe "50kg"
      WeightFormatter.weightFormat(BigDecimal(50.00000))  mustBe "50kg"
      WeightFormatter.weightFormat(BigDecimal(50.000000)) mustBe "50kg"
    }

    "has more than six decimal places" in {
      WeightFormatter.weightFormat(BigDecimal(50.12345678)) mustBe "50.123457kg"
    }

    "is 4 digits or larger" in {
      WeightFormatter.weightFormat(BigDecimal(5000))     mustBe "5,000kg"
      WeightFormatter.weightFormat(BigDecimal(500000))   mustBe "500,000kg"
      WeightFormatter.weightFormat(BigDecimal(50000000)) mustBe "50,000,000kg"
    }
  }
}
