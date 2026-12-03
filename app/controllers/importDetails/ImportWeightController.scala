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
import forms.importDetails.ImportWeightFormProvider
import models.Mode
import pages.{ImportWeightPage, SectorsToImportPage}
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.importDetails.SectorConvert.sectorToUrl
import views.html.importDetails.ImportWeightView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class ImportWeightController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    requireCbam: CbamEoriRequiredAction,
    formProvider: ImportWeightFormProvider,
    val controllerComponents: MessagesControllerComponents,
    view: ImportWeightView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(sectorType: String, mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData) { implicit request =>

      val form = formProvider(sectorType)

      val preparedForm = request.userAnswers.get(ImportWeightPage(sectorType)) match {
        case None        => form
        case Some(value) => form.fill(value)
      }

      (request.userAnswers.liabilityDetails, request.userAnswers.get(SectorsToImportPage)) match {
        case (Some(liability), Some(sectors)) if sectors.map(sectorToUrl).contains(sectorType) =>
          Ok(
            view(
              preparedForm,
              sectorType,
              liability.liabilityStartDateString,
              liability.liabilityPeriodEndDateString,
              mode
            )
          )
        case _                                                                                 =>
          logger.warn(
            "[ImportWeightController][onPageLoad] - User does not have the answers required to see this page"
          )
          Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
      }
    }

  def onSubmit(sectorType: String, mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      (request.userAnswers.liabilityDetails, request.userAnswers.get(SectorsToImportPage)) match {
        case (Some(liability), Some(sectors)) if sectors.map(sectorToUrl).contains(sectorType) =>
          val form = formProvider(sectorType)
          form
            .bindFromRequest()
            .fold(
              formWithErrors =>
                Future.successful(
                  BadRequest(
                    view(
                      formWithErrors,
                      sectorType,
                      liability.liabilityStartDateString,
                      liability.liabilityPeriodEndDateString,
                      mode
                    )
                  )
                ),
              value =>
                for {
                  updatedAnswers <- Future.fromTry(request.userAnswers.set(ImportWeightPage(sectorType), value))
                  _              <- userAnswersConnector.set(updatedAnswers)
                } yield Redirect(ImportWeightPage(sectorType).nextPage(mode, updatedAnswers))
            )
        case _                                                                                 =>
          logger.warn(
            "[ImportWeightController][onPageLoad] - User does not have the answers required to see this page"
          )
          Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
      }
    }
}
