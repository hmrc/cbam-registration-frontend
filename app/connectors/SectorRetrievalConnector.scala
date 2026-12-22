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
import models.errors.ApiError.{InternalServerError, JsonValidationError, NotFoundError}
import play.api.Logging
import play.api.http.Status.*
import types.ResultT
import uk.gov.hmrc.http.*
import uk.gov.hmrc.http.client.HttpClientV2

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

class SectorRetrievalConnector @Inject() (
    val config: FrontendAppConfig,
    val http: HttpClientV2
)(implicit ec: ExecutionContext)
    extends HttpReadsInstances
    with Logging {

  def getSectors()(implicit hc: HeaderCarrier): ResultT[List[String]] =
    ResultT.fromFuture {
      http
        .get(url"${config.sectorRetrievalUrl}")
        .execute[HttpResponse]
        .map { httpResponse =>
          httpResponse.status match {
            case OK          =>
              Try(httpResponse.json.as[List[String]]) match {
                case Success(sectorList) if sectorList.nonEmpty => Right(sectorList)
                case Success(_)                                 =>
                  logger.error("[SectorRetrievalConnector][getSectors] List of sector names is empty")
                  Left(NotFoundError)
                case Failure(_)                                 =>
                  logger.error("[SectorRetrievalConnector][getSectors] Error parsing response as list of strings")
                  Left(JsonValidationError)
              }
            case otherStatus =>
              logger.error(s"[SectorRetrievalConnector][getSectors] Unexpected response with status $otherStatus")
              Left(InternalServerError)
          }
        }
    }

}
