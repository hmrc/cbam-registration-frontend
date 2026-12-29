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

package controllers.contactDetails

import controllers.actions.*
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.contactDetails.CheckContactDetailsHelper
import views.html.contactDetails.CheckContactDetailsView

import javax.inject.Inject

class CheckContactDetailsController @Inject() (
    override val messagesApi: MessagesApi,
    identify: IdentifierAction,
    requireCbam: CbamEoriRequiredAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    helper: CheckContactDetailsHelper,
    val controllerComponents: MessagesControllerComponents,
    view: CheckContactDetailsView
) extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData) { implicit request =>
      helper.getSummaryList(request.userAnswers, isFinalCheck = false) match {
        case Some(summaryList) => Ok(view(summaryList))
        case None              =>
          logger.warn(
            "[CheckContactDetailsController][onPageLoad] Unable to create summary list due to missing answers"
          )
          Redirect(controllers.routes.JourneyRecoveryController.onPageLoad().url)
      }
    }
}
