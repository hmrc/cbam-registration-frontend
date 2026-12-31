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

package controllers

import connectors.{RegistrationDetailsConnector, UserAnswersConnector}
import controllers.actions.*
import models.errors.ApiError.NotFoundError
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Result}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class ServiceEntryController @Inject() (
    override val messagesApi: MessagesApi,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    userAnswersConnector: UserAnswersConnector,
    registrationDetailsConnector: RegistrationDetailsConnector,
    val controllerComponents: MessagesControllerComponents
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(): Action[AnyContent] = (identify andThen getData).async { implicit request =>

    def serviceEntryRedirect(hasCbamEnrolment: Boolean): Future[Result] = request.userAnswers match {
      case None    =>
        for {
          _ <- userAnswersConnector.create(request.credId)
        } yield Redirect(controllers.liability.routes.LiabilityIntroductionController.onPageLoad().url)
      case Some(_) =>
        // TODO: Handle routing when user answers exist (e.g. if user is returning to service)
        Future.successful(Redirect(controllers.liability.routes.LiabilityIntroductionController.onPageLoad().url))
    }

    request.cbamEori match {
      case Some(eori) =>
        registrationDetailsConnector.getRegistrationDetails(eori).value.flatMap {
          case Right(_)            =>
            Future.successful(Redirect(routes.AlreadyRegisteredController.onPageLoad()))
          case Left(NotFoundError) =>
            serviceEntryRedirect(hasCbamEnrolment = true)
          case Left(_)             =>
            Future.successful(Redirect(routes.JourneyRecoveryController.onPageLoad()))
        }
      case None       =>
        serviceEntryRedirect(hasCbamEnrolment = false)
    }
  }
}
