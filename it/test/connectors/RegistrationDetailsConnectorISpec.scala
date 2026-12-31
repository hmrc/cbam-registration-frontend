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

import com.github.tomakehurst.wiremock.client.WireMock.{aResponse, get, stubFor, urlPathMatching}
import itutil.ApplicationWithWiremock
import models.RegistrationDetails
import models.errors.ApiError.{InternalServerError, JsonValidationError, NotFoundError}
import play.api.http.Status.SERVICE_UNAVAILABLE
import play.api.test.Helpers.{NOT_FOUND, OK}

class RegistrationDetailsConnectorISpec extends ApplicationWithWiremock {

  val connector: RegistrationDetailsConnector = app.injector.instanceOf[RegistrationDetailsConnector]

  ".getRegistrationDetails" must {

    val baseUrlPattern = "/cbam-registration-backend/registration-details/.*"

    val jsonResponse: String = """{"cbamRef": "ABCDE1234567890"}"""

    "successfully retrieve CBAM registration details" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody(jsonResponse)
          )
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Right(testRegistrationDetails)
    }

    "return JsonValidationError when response JSON is invalid" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody("""{"randomBool": true}""")
          )
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return NotFoundError when the backend returns 404" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(NOT_FOUND)
          )
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Left(NotFoundError)
    }

    "return InternalServerError when the backend returns another unexpected response" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(SERVICE_UNAVAILABLE)
          )
      )

      val result = connector.getRegistrationDetails(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}

