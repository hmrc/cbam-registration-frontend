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

import connectors.{SectorRetrievalConnector, UserAnswersConnector}
import controllers.actions.*
import forms.importDetails.SectorsToImportFormProvider
import models.{Mode, SectorsToImport}
import pages.SectorsToImportPage
import play.api.Logging
import play.api.data.Form
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.importDetails.SectorsToImportView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class SectorsToImportController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    requireCbam: CbamEoriRequiredAction,
    sectorRetrievalConnector: SectorRetrievalConnector,
    formProvider: SectorsToImportFormProvider,
    val controllerComponents: MessagesControllerComponents,
    view: SectorsToImportView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  val form: Form[List[String]] = formProvider()

  def onPageLoad(mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      sectorRetrievalConnector.getSectors().value.map {
        case Right(sectorList) =>
          val preparedForm  = request.userAnswers.get(SectorsToImportPage) match {
            case None        => form
            case Some(value) => form.fill(value)
          }
          val checkboxItems = SectorsToImport.checkboxItems(sectorList)
          Ok(view(preparedForm, checkboxItems, mode))
        case Left(error)       =>
          logger.warn(s"[SectorsToImportController][onPageLoad] Unable to get sector names: $error")
          Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
      }
    }

  def onSubmit(mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      form
        .bindFromRequest()
        .fold(
          formWithErrors =>
            sectorRetrievalConnector.getSectors().value.map {
              case Right(sectorList) =>
                val checkboxItems = SectorsToImport.checkboxItems(sectorList)
                BadRequest(view(formWithErrors, checkboxItems, mode))
              case Left(error)       =>
                logger.warn(s"[SectorsToImportController][onSubmit] Unable to get sector names: $error")
                Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
            },
          value =>
            for {
              updatedAnswers <- Future.fromTry(request.userAnswers.set(SectorsToImportPage, value))
              _              <- userAnswersConnector.set(updatedAnswers)
            } yield Redirect(SectorsToImportPage.nextPage(mode, updatedAnswers))
        )
    }
}
