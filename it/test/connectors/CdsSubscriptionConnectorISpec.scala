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
import models.errors.ApiError.{InternalServerError, JsonValidationError, NotFoundError}
import org.scalactic.Prettifier.default
import play.api.test.Helpers.*

class CdsSubscriptionConnectorISpec extends ApplicationWithWiremock {

  val connector: CdsSubscriptionConnector = app.injector.instanceOf[CdsSubscriptionConnector]

  ".getOrganisationContactDetails" must {

    val baseUrlPattern = "/cbam-registration-backend/contact-details/.*"

    val jsonResponse: String =
      s"""{
         |  "CDSFullName": "${testCdsResponse.CDSFullName}",
         |  "contactInformation": {
         |    "streetAndNumber": "${testContactInformation.streetAndNumber}",
         |    "city": "${testContactInformation.city}",
         |    "postalCode": "${testContactInformation.postalCode.get}",
         |    "countryCode": "${testContactInformation.countryCode}",
         |    "telephoneNumber": "$testPhone",
         |    "emailAddress": "$testEmail"
         |  }
         |}""".stripMargin

    "successfully retrieve contact information" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody(jsonResponse)
          )
      )

      val result = connector.getOrganisationContactDetails(testEori).value.futureValue
      result mustBe Right(testCdsResponse)
    }

    "return JsonValidationError when response JSON is invalid" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody("""{"incorrect": "structure"}""")
          )
      )

      val result = connector.getOrganisationContactDetails(testEori).value.futureValue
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

      val result = connector.getOrganisationContactDetails(testEori).value.futureValue
      result mustBe Left(NotFoundError)
    }

    "return InternalServerError when the backend returns another unexpected response" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
          )
      )

      val result = connector.getOrganisationContactDetails(testEori).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}
