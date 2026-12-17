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

import config.FrontendAppConfig
import models.addressLookup.{AddressLookupRequest, AddressLookupResponse}
import models.errors.ApiError.{InternalServerError, JsonValidationError}
import play.api.Logging
import play.api.http.HeaderNames.LOCATION
import play.api.http.Status.*
import play.api.libs.json.Json
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import types.ResultT
import uk.gov.hmrc.http.*
import uk.gov.hmrc.http.client.HttpClientV2

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

class AddressLookupConnector @Inject() (
    val config: FrontendAppConfig,
    val http: HttpClientV2
)(implicit ec: ExecutionContext)
    extends HttpReadsInstances
    with Logging {

  def initialiseJourney(request: AddressLookupRequest)(implicit hc: HeaderCarrier): ResultT[String] =
    ResultT.fromFuture {
      http
        .post(url"${config.addressLookupInitialiseUrl}")
        .withBody(Json.toJson(request))
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case ACCEPTED    =>
              httpResponse.header(LOCATION) match {
                case Some(redirectUrl) => Right(redirectUrl)
                case None              =>
                  logger.error("[AddressLookupConnector][initialiseJourney] Location header not present in response")
                  Left(InternalServerError)
              }
            case otherStatus =>
              logger.error(s"[AddressLookupConnector][initialiseJourney] Unexpected response with status $otherStatus")
              Left(InternalServerError)
          }
        }
    }

  def getAddress(journeyId: String)(implicit hc: HeaderCarrier): ResultT[AddressLookupResponse] =
    ResultT.fromFuture {
      http
        .get(url"${config.addressLookupGetAddressUrl(journeyId)}")
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case OK          =>
              Try(httpResponse.json.as[AddressLookupResponse]) match {
                case Success(response) => Right(response)
                case Failure(_)        =>
                  logger.error(
                    s"[AddressLookupConnector][getAddress] Error parsing response as AddressLookupResponse for journeyId $journeyId"
                  )
                  Left(JsonValidationError)
              }
            case otherStatus =>
              logger.error(
                s"[AddressLookupConnector][getAddress] Unexpected response for journeyId $journeyId with status $otherStatus"
              )
              Left(InternalServerError)
          }
        }
    }
}
