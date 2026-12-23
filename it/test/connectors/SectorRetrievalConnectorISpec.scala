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

class SectorRetrievalConnectorISpec extends ApplicationWithWiremock {

  val connector: SectorRetrievalConnector = app.injector.instanceOf[SectorRetrievalConnector]

  ".getSectors" must {

    val baseUrlPattern = "/cbam-registration-backend/sector-information/sectors"

    val jsonResponse: String =
      """[
         |  "Aluminium",
         |  "Cement",
         |  "Fertiliser",
         |  "Hydrogen",
         |  "Iron and steel"
         |]""".stripMargin

    "successfully retrieve the list of sector names" in {
      stubFor(
        get(urlEqualTo(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody(jsonResponse)
          )
      )

      val result = connector.getSectors().value.futureValue
      result mustBe Right(testSectorList)
    }

    "return NotFoundError when the list of sector names is empty" in {
      stubFor(
        get(urlEqualTo(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody("""[]""")
          )
      )

      val result = connector.getSectors().value.futureValue
      result mustBe Left(NotFoundError)
    }

    "return JsonValidationError when response JSON is invalid" in {
      stubFor(
        get(urlEqualTo(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(OK)
              .withBody("""{"incorrect": "structure"}""")
          )
      )

      val result = connector.getSectors().value.futureValue
      result mustBe Left(JsonValidationError)
    }

    "return InternalServerError when the API returns an unexpected response" in {
      stubFor(
        get(urlEqualTo(baseUrlPattern))
          .willReturn(
            aResponse()
              .withStatus(INTERNAL_SERVER_ERROR)
          )
      )

      val result = connector.getSectors().value.futureValue
      result mustBe Left(InternalServerError)
    }
  }
}
