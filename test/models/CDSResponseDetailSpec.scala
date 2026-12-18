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
import play.api.libs.json.{JsResultException, Json}

class CDSResponseDetailSpec extends SpecBase {

  "CDSResponseDetail" must {

    "parse JSON successfully when all fields are present" in {
      val json = Json.obj(
        "CDSFullName"        -> "Michaelsoft Binbows",
        "contactInformation" -> Json.obj(
          "streetAndNumber" -> "18 Arundel Mews",
          "city"            -> "Worthing",
          "postalCode"      -> "BN11 5RG",
          "countryCode"     -> "GB",
          "telephoneNumber" -> testPhone,
          "emailAddress"    -> testEmail
        )
      )

      json.as[CDSResponseDetail] mustBe testCdsResponse
    }

    "parse JSON successfully when minimal fields are present" in {
      val minimalModel = testCdsResponse.copy(testContactInformation.copy(telephoneNumber = None, postalCode = None))

      val json = Json.obj(
        "CDSFullName"        -> "Michaelsoft Binbows",
        "contactInformation" -> Json.obj(
          "streetAndNumber" -> "18 Arundel Mews",
          "city"            -> "Worthing",
          "countryCode"     -> "GB",
          "emailAddress"    -> testEmail
        )
      )

      json.as[CDSResponseDetail] mustBe minimalModel
    }

    "fail to parse invalid JSON" in {
      val json = Json.obj("what" -> "is this")
      intercept[JsResultException](json.as[CDSResponseDetail])
    }
  }

  ".toAddress" must {
    "return an Address" when {
      "postalCode is non-empty" in {
        testContactInformation.toAddress("United Kingdom") mustBe testAddress
      }

      "postalCode is empty" in {
        val contactInformation = testContactInformation.copy(postalCode = None, telephoneNumber = None)

        contactInformation.toAddress("United Kingdom") mustBe testAddress.copy(postcode = None)
      }
    }
  }
}
