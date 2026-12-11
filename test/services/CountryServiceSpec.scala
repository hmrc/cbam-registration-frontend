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

package services

import base.SpecBase
import org.mockito.Mockito.when
import play.api.Environment

class CountryServiceSpec extends SpecBase {

  val mockEnvironment: Environment = mock[Environment]

  "CountryService" when {

    ".getCountryName" must {

      "return the country name when the country code exists in the list" in {
        val service = new CountryService(app.environment)

        service.getCountryName("GB") mustBe Some("United Kingdom")
        service.getCountryName("US") mustBe Some("United States")
      }

      "return None when the country code does not exist" in {
        val service = new CountryService(app.environment)

        service.getCountryName("XX") mustBe None
      }

      "throw an exception when the JSON array of countries cannot be found" in {
        when(mockEnvironment.resourceAsStream("/ecc-location-autocomplete-canonical-list.json")).thenReturn(None)

        val service = new CountryService(mockEnvironment)

        val ex = intercept[IllegalArgumentException] {
          service.getCountryName("GB")
        }
        ex.getMessage mustBe "Could not read JSON array of countries from /ecc-location-autocomplete-canonical-list.json"
      }

      "throw an exception when the list of country codes cannot be found" in {
        when(mockEnvironment.resourceAsStream("/ecc-location-autocomplete-canonical-list.json"))
          .thenReturn(app.environment.resourceAsStream("/ecc-location-autocomplete-canonical-list.json"))
        when(mockEnvironment.resourceAsStream("/mdg-country-codes.csv"))
          .thenReturn(None)

        val service = new CountryService(mockEnvironment)

        val ex = intercept[IllegalArgumentException] {
          service.getCountryName("GB")
        }
        ex.getMessage mustBe "Could not read list of country codes from /mdg-country-codes.csv"
      }
    }
  }
}
