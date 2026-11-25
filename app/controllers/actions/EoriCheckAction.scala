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

package controllers.actions

import controllers.checkDetails.routes
import models.requests.DataRequest
import play.api.Logging
import play.api.mvc.Results.Redirect
import play.api.mvc.{ActionFilter, Result}

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class EoriCheckActionImpl @Inject() (implicit val executionContext: ExecutionContext)
    extends EoriCheckAction
    with Logging {

  override protected def filter[A](request: DataRequest[A]): Future[Option[Result]] =
    Future.successful {
      (request.hasEori, request.cdsEori) match {
        case (false, _)      =>
          logger.warn("[EoriCheckAction][filter] - The request contains no EORI. Redirecting to no EORI number page")
          Some(Redirect(routes.NoEORINumberController.onPageLoad()))
        case (true, None)    =>
          logger.warn(
            "[EoriCheckAction][filter] - The request contains no CDS enrolment. Redirecting to subscribe to CDS page"
          )
          Some(Redirect(routes.NeedToSubscribeCDSController.onPageLoad()))
        case (true, Some(_)) =>
          None
      }
    }
}

trait EoriCheckAction extends ActionFilter[DataRequest]
