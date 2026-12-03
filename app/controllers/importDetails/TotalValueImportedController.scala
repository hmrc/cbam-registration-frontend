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

package controllers.importDetails

import connectors.UserAnswersConnector
import controllers.actions.*
import forms.importDetails.TotalValueImportedFormProvider
import models.Mode
import pages.TotalValueImportedPage
import play.api.Logging
import play.api.data.Form
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.importDetails.TotalValueImportedView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class TotalValueImportedController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    requireCbam: CbamEoriRequiredAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    formProvider: TotalValueImportedFormProvider,
    val controllerComponents: MessagesControllerComponents,
    view: TotalValueImportedView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  val form: Form[BigDecimal] = formProvider()

  def onPageLoad(mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData) { implicit request =>
      request.userAnswers.liabilityDetails match {
        case Some(liabilityDetails) =>
          val preparedForm = request.userAnswers.get(TotalValueImportedPage) match {
            case None        => form
            case Some(value) => form.fill(value)
          }
          Ok(view(preparedForm, mode, liabilityDetails))
        case None                   =>
          logger.warn(
            "[TotalValueImportedController][onPageLoad] Unable to determine liability start date due to missing answers"
          )
          Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
      }
    }

  def onSubmit(mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      form
        .bindFromRequest()
        .fold(
          formWithErrors =>
            request.userAnswers.liabilityDetails match {
              case Some(liabilityDetails) =>
                Future.successful(BadRequest(view(formWithErrors, mode, liabilityDetails)))
              case None                   =>
                logger.warn(
                  "[TotalValueImportedController][onSubmit] Unable to determine liability start date due to missing answers"
                )
                Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
            },
          value =>
            for {
              updatedAnswers <- Future.fromTry(request.userAnswers.set(TotalValueImportedPage, value))
              _              <- userAnswersConnector.set(updatedAnswers)
            } yield Redirect(TotalValueImportedPage.nextPage(mode, updatedAnswers))
        )
    }
}
