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
import models.errors.ApiError.{InternalServerError, JsonValidationError, UnauthorisedError}
import org.scalactic.Prettifier.default
import play.api.libs.json.Json
import play.api.test.Helpers.*

class EmailVerificationConnectorISpec extends ApplicationWithWiremock {

  val connector: EmailVerificationConnector = app.injector.instanceOf[EmailVerificationConnector]

  ".getEmailVerificationStatus" must {

    val baseUrlPattern = "/email-verification/verification-status/.*"

    val jsonResponse: String =
      s"""{
         |  "emails": [
         |    {
         |      "emailAddress": "$testEmail",
         |      "verified": true,
         |      "locked": false
         |    },
         |    {
         |      "emailAddress": "$testEmail2",
         |      "verified": false,
         |      "locked": true
         |    }
         |  ]
         |}""".stripMargin

    "successfully retrieve a list of email verification details" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody(jsonResponse)
          )
      )

      val result = connector.getEmailVerificationStatus(testCredId).value.futureValue
      result mustBe Right(emailVerificationStatusResponse)
    }

    "return a empty list when the API returns 404" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(NOT_FOUND)
          )
      )

      val result = connector.getEmailVerificationStatus(testCredId).value.futureValue
      result mustBe Right(emailVerificationStatusResponse.copy(emails = List.empty))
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

      val result = connector.getEmailVerificationStatus(testCredId).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return InternalServerError when the API returns an unexpected response" in {
      stubFor(
        get(urlPathMatching(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
          )
      )

      val result = connector.getEmailVerificationStatus(testCredId).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }

  ".startEmailVerification" must {

    val baseUrlPattern = "/email-verification/verify-email"

    val jsonResponse: String =
      """{
         |  "redirectUri": "/email-verification/journey/98fe3788-2d39-409c-b400-8f86ed1634ea?continueUrl=/cbam/registration/email-verification-result&origin=cbam&service=cbam-registration-frontend"
         |}""".stripMargin

    "successfully obtain a redirectUri" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testEmailVerificationRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(CREATED)
              .withBody(jsonResponse)
          )
      )

      val result = connector.startEmailVerification(testEmailVerificationRequest).value.futureValue
      result mustBe Right(testEmailVerificationRedirectUri)
    }

    "return JsonValidationError when response JSON is invalid" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testEmailVerificationRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(CREATED)
              .withBody("""{"incorrect": "structure"}""")
          )
      )

      val result = connector.startEmailVerification(testEmailVerificationRequest).value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return UnauthorisedError when the API returns 401" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testEmailVerificationRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(UNAUTHORIZED)
          )
      )

      val result = connector.startEmailVerification(testEmailVerificationRequest).value.futureValue
      result mustBe Left(UnauthorisedError)
    }

    "return InternalServerError when the API returns an unexpected response" in {
      stubFor(
        post(urlPathMatching(baseUrlPattern))
          .withRequestBody(equalToJson(Json.toJson(testEmailVerificationRequest).toString))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
          )
      )

      val result = connector.startEmailVerification(testEmailVerificationRequest).value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}
