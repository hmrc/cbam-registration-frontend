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

package controllers.checkDetails

import connectors.{CdsSubscriptionConnector, UserAnswersConnector}
import controllers.actions.*
import forms.ConfirmAccountFormProvider
import pages.ConfirmAccountPage
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, Call, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.checkDetails.ConfirmAccountView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class ConfirmAccountController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    checkEori: EoriCheckAction,
    formProvider: ConfirmAccountFormProvider,
    val controllerComponents: MessagesControllerComponents,
    view: ConfirmAccountView,
    cdsConnector: CdsSubscriptionConnector
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  private val form = formProvider()

  def onPageLoad(): Action[AnyContent] = (identify andThen getData andThen requireData andThen checkEori).async {
    implicit request =>
      request.cdsEori match {
        case Some(cdsEori) =>
          cdsConnector.getOrganisationContactDetails(cdsEori).value.map {
            case Right(details) =>
              val preparedForm = request.userAnswers.get(ConfirmAccountPage) match {
                case None        => form
                case Some(value) => form.fill(value)
              }

              Ok(view(preparedForm, details.CDSFullName, cdsEori))
            case Left(error)    =>
              logger.warn(s"[ConfirmAccountController][onPageLoad] - Unable to get organisation name: $error")
              Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
          }

        case None =>
          logger.warn("[ConfirmAccountController][onPageLoad] - No CDS EORI found. Redirecting to journey recovery")
          Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
      }
  }

  def onSubmit(): Action[AnyContent] =
    (identify andThen getData andThen requireData andThen checkEori).async { implicit request =>
      request.cdsEori match {
        case Some(cdsEori) =>
          form
            .bindFromRequest()
            .fold(
              formWithErrors =>
                cdsConnector.getOrganisationContactDetails(cdsEori).value.map {
                  case Right(details) =>
                    BadRequest(view(formWithErrors, details.CDSFullName, cdsEori))
                  case Left(error)    =>
                    logger.warn(s"[ConfirmAccountController][onSubmit] - Unable to get organisation name: $error")
                    Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
                },
              value =>
                for {
                  updatedAnswers <- Future.fromTry(request.userAnswers.set(ConfirmAccountPage, value))
                  _              <- userAnswersConnector.set(updatedAnswers)
                } yield {
                  val redirectLocation = value match {
                    case true  => Call("GET", "/todo-confirm-account-yes")
                    case false => controllers.checkDetails.routes.CorrectImporterSignInController.onPageLoad()
                  }

                  Redirect(redirectLocation)
                }
            )
        case None          =>
          logger.warn("[ConfirmAccountController][onSubmit] - No CDS EORI found. Redirecting to journey recovery")
          Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
      }
    }
}
