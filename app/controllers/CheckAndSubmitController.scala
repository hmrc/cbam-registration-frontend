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

import controllers.actions.*
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, Call, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.contactDetails.CheckContactDetailsHelper
import utils.importDetails.CheckImportDetailsHelper
import views.html.CheckAndSubmitView

import javax.inject.Inject

class CheckAndSubmitController @Inject() (
    override val messagesApi: MessagesApi,
    identify: IdentifierAction,
    requireCbam: CbamEoriRequiredAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    checkImportDetailsHelper: CheckImportDetailsHelper,
    checkContactDetailsHelper: CheckContactDetailsHelper,
    val controllerComponents: MessagesControllerComponents,
    view: CheckAndSubmitView
) extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData) { implicit request =>
      (
        for {
          checkImportDetailsViewModel <-
            checkImportDetailsHelper.getCheckImportDetailsViewModel(request.userAnswers, isFinalCheck = true)
          contactDetailsSummaryList   <-
            checkContactDetailsHelper.getSummaryList(request.userAnswers, isFinalCheck = true)
        } yield Ok(view(checkImportDetailsViewModel, contactDetailsSummaryList))
      ).getOrElse {
        logger.warn("[CheckAndSubmitController][onPageLoad] Unable to create summary lists due to missing answers")
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad().url)
      }
    }

  def onSubmit(): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData) { implicit request =>
      // TODO: Build registration submission request and implement API call
      Redirect(Call("GET", "/todo-45"))
    }
}
