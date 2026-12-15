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
import models.emailVerification.{EmailVerificationRequest, EmailVerificationStatusResponse, RedirectUri}
import models.errors.ApiError.{InternalServerError, JsonValidationError, UnauthorisedError}
import play.api.Logging
import play.api.http.Status.*
import play.api.libs.json.Json
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import types.ResultT
import uk.gov.hmrc.http.*
import uk.gov.hmrc.http.client.HttpClientV2

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

class EmailVerificationConnector @Inject() (
    val config: FrontendAppConfig,
    val http: HttpClientV2
)(implicit ec: ExecutionContext)
    extends HttpReadsInstances
    with Logging {

  def getEmailVerificationStatus(credId: String)(implicit hc: HeaderCarrier): ResultT[EmailVerificationStatusResponse] =
    ResultT.fromFuture {
      http
        .get(url"${config.getEmailVerificationStatusUrl(credId)}")
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case OK          =>
              Try(httpResponse.json.as[EmailVerificationStatusResponse]) match {
                case Success(response) => Right(response)
                case Failure(_)        =>
                  logger.error(
                    s"[EmailVerificationConnector][getEmailVerificationStatus] Error parsing response as EmailVerificationStatusResponse for $credId"
                  )
                  Left(JsonValidationError)
              }
            case NOT_FOUND   =>
              logger.info(
                s"[EmailVerificationConnector][getEmailVerificationStatus] No email address records for credId $credId"
              )
              Right(EmailVerificationStatusResponse(emails = List.empty))
            case otherStatus =>
              logger.error(
                s"[EmailVerificationConnector][getEmailVerificationStatus] Unexpected response for $credId with status $otherStatus"
              )
              Left(InternalServerError)
          }
        }
    }

  def startEmailVerification(request: EmailVerificationRequest)(implicit hc: HeaderCarrier): ResultT[RedirectUri] =
    ResultT.fromFuture {
      http
        .post(url"${config.startEmailVerificationJourneyUrl}")
        .withBody(Json.toJson(request))
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case CREATED      =>
              Try(httpResponse.json.as[RedirectUri]) match {
                case Success(redirectUri) => Right(redirectUri)
                case Failure(_)           =>
                  logger.error(
                    s"[EmailVerificationConnector][startEmailVerification] Error parsing response as RedirectUri for ${request.credId}"
                  )
                  Left(JsonValidationError)
              }
            case UNAUTHORIZED =>
              logger.warn(
                s"[EmailVerificationConnector][startEmailVerification] Received status 401 for ${request.credId}"
              )
              Left(UnauthorisedError)
            case otherStatus  =>
              logger.error(
                s"[EmailVerificationConnector][startEmailVerification] Unexpected response for ${request.credId} with status $otherStatus"
              )
              Left(InternalServerError)
          }
        }

    }
}
