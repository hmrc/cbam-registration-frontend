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
import models.ContactInformation
import models.errors.ApiError.{InternalServerError, JsonValidationError, NotFoundError}
import play.api.Logging
import play.api.http.Status.{NOT_FOUND, OK}
import types.ResultT
import uk.gov.hmrc.http.HttpReads.Implicits.readRaw
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps}

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

class CdsSubscriptionConnector @Inject() (
    val config: FrontendAppConfig,
    val http: HttpClientV2
)(implicit ec: ExecutionContext)
    extends Logging {

  def getOrganisationContactDetails(eori: String)(implicit hc: HeaderCarrier): ResultT[ContactInformation] = {
    val url = url"${config.cbamRegistrationBackendBaseUrl}/contact-details/$eori"
    ResultT.fromFuture {
      http
        .get(url)
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case OK          =>
              Try(httpResponse.json.as[ContactInformation]) match {
                case Success(data)      => Right(data)
                case Failure(exception) =>
                  logger.error(
                    s"[CdsSubscriptionConnector][getOrganisationContactDetails] Error parsing response as ContactInformation for $eori"
                  )
                  Left(JsonValidationError)
              }
            case NOT_FOUND   =>
              logger.error(
                s"[CdsSubscriptionConnector][getOrganisationContactDetails] Requested data not found for $eori"
              )
              Left(NotFoundError)
            case otherStatus =>
              logger.error(
                s"[CdsSubscriptionConnector][getOrganisationContactDetails] Unexpected response for $eori with status $otherStatus"
              )
              Left(InternalServerError)
          }
        }
    }
  }
}
