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

package models

import base.SpecBase

class AddressSpec extends SpecBase {

  ".htmlString" must {
    "return the html string to be rendered" when {
      "postcode is non-empty" in {
        testAddress.htmlString mustBe "18 Arundel Mews<br>Worthing<br>BN11 5RG<br>United Kingdom"
      }

      "postcode is empty" in {
        val address = Address(
          lines = List("1 Example Road", "Line 2", "New York"),
          postcode = None,
          country = Country("US", "United States")
        )

        address.htmlString mustBe "1 Example Road<br>Line 2<br>New York<br>United States"
      }
    }
  }
}
