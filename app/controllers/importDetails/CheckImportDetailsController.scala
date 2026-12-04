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

import controllers.actions.*
import pages.SectorsToImportPage
import play.api.Logging
import play.api.i18n.{I18nSupport, Messages, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryList
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import viewmodels.govuk.summarylist.*
import views.html.importDetails.CheckImportDetailsView

import javax.inject.Inject

class CheckImportDetailsController @Inject() (
    override val messagesApi: MessagesApi,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    val controllerComponents: MessagesControllerComponents,
    view: CheckImportDetailsView
) extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(): Action[AnyContent] = (identify andThen getData andThen requireData) { implicit request =>
    (request.userAnswers.get(SectorsToImportPage), request.userAnswers.liabilityDetails) match {
      case (Some(selectedSectors), Some(details)) =>
        val sectors   = selectedSectors.toSeq.sorted
        val startDate = details.liabilityStartDate
        Ok(
          view(
            estimatedAmountsSummaryList,
            sectors,
            estimatedWeightsSummaryList(sectors),
            startDate,
            startDate.plusYears(1)
          )
        )
      case _                                      =>
        logger.warn(
          "[CheckImportDetailsController][onPageLoad] Unable to find the sectors to import or liability start date in user answers"
        )
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
    }
  }

  // TODO: Replace the default value and link with the total value imported answer and its CheckMode route
  private def estimatedAmountsSummaryList(implicit messages: Messages): SummaryList =
    SummaryListViewModel(
      rows = Seq(
        SummaryListRowViewModel(
          key = KeyViewModel(Text(messages("checkImportDetails.estimatedAmounts.label"))),
          value = ValueViewModel(Text("£0")),
          actions = Seq(
            ActionItemViewModel(Text(messages("site.change")), "/todo-change-total-value-imported")
              .withVisuallyHiddenText(messages("checkImportDetails.estimatedAmounts.change.hidden"))
          )
        )
      )
    )

  // TODO: Replace the default values and links with the import weight answers and their CheckMode routes
  private def estimatedWeightsSummaryList(sectors: Seq[String])(implicit messages: Messages): SummaryList =
    SummaryListViewModel(
      rows = sectors.map { sector =>
        SummaryListRowViewModel(
          key = KeyViewModel(Text(sector)),
          value = ValueViewModel(Text("0kg")),
          actions = Seq(
            ActionItemViewModel(Text(messages("site.change")), "/todo-change-import-weight")
              .withVisuallyHiddenText(messages("checkImportDetails.estimatedWeights.change.hidden", sector))
          )
        )
      }
    )
}
