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

package connectors

import com.github.tomakehurst.wiremock.client.WireMock.*
import itutil.ApplicationWithWiremock
import models.errors.ApiError.{InternalServerError, JsonValidationError}
import org.scalactic.Prettifier.default
import play.api.http.HeaderNames.LOCATION
import play.api.libs.json.Json
import play.api.test.Helpers.*

class AddressLookupConnectorISpec extends ApplicationWithWiremock {

  val connector: AddressLookupConnector = app.injector.instanceOf[AddressLookupConnector]

  ".initialiseJourney" must {

    val baseUrlPattern = "/api/v2/init"

    "successfully obtain a redirect url" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testAddressLookupRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(ACCEPTED)
              .withHeader(LOCATION, testAddressLookupRedirectUrl)
          )
      )

      val result = connector.initialiseJourney(testAddressLookupRequest).value.futureValue
      result mustBe Right(testAddressLookupRedirectUrl)
    }

    "return InternalServerError when the response is missing the Location header" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testAddressLookupRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(ACCEPTED)
          )
      )

      val result = connector.initialiseJourney(testAddressLookupRequest).value.futureValue
      result mustBe Left(InternalServerError)
    }

    "return InternalServerError when the API returns an unexpected response" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testAddressLookupRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
          )
      )

      val result = connector.initialiseJourney(testAddressLookupRequest).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }

  ".getAddress" must {

    val baseUrlPattern = "/api/v2/confirmed"

    val jsonResponse: String =
      s"""{
         |  "auditRef": "$testJourneyId",
         |  "id": "GB990091234524",
         |  "address": {
         |    "lines": ["18 Arundel Mews", "Worthing"],
         |    "postcode": "BN11 5RG",
         |    "country": {
         |      "code": "GB",
         |      "name": "United Kingdom"
         |    }
         |  }
         |}""".stripMargin

    "successfully retrieve the confirmed address" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .withQueryParam("id", matching(testJourneyId))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody(jsonResponse)
          )
      )

      val result = connector.getAddress(testJourneyId).value.futureValue
      result mustBe Right(testAddressLookupResponse)
    }

    "return JsonValidationError when response JSON is invalid" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .withQueryParam("id", matching(testJourneyId))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody("""{"incorrect": "structure"}""")
          )
      )

      val result = connector.getAddress(testJourneyId).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return InternalServerError when the API returns an unexpected response" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .withQueryParam("id", matching(testJourneyId))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
          )
      )

      val result = connector.getAddress(testJourneyId).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}
