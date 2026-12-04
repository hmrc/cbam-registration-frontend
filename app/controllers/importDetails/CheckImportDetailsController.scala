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

import cats.syntax.all.*
import controllers.actions.*
import pages.SectorsToImportPage
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.importDetails.SectorConvert.sectorToUrl
import viewmodels.checkAnswers.{ImportWeightSummary, SectorsToImportSummary, TotalValueImportedSummary}
import viewmodels.govuk.summarylist.*
import views.html.importDetails.CheckImportDetailsView

import javax.inject.Inject

class CheckImportDetailsController @Inject() (
    override val messagesApi: MessagesApi,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    requireCbamEori: CbamEoriRequiredAction,
    val controllerComponents: MessagesControllerComponents,
    view: CheckImportDetailsView
) extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(): Action[AnyContent] = (identify andThen requireCbamEori andThen getData andThen requireData) {
    implicit request =>
      val userAnswers = request.userAnswers

      (for {
        liabilityDetails <- userAnswers.liabilityDetails
        totalValueRow    <- TotalValueImportedSummary.row(userAnswers)
        sectorsRow       <- SectorsToImportSummary.row(userAnswers)
        sectors          <- userAnswers.get(SectorsToImportPage)
        weightRows       <- sectors.traverse(sector => ImportWeightSummary.row(userAnswers, sectorToUrl(sector)))
      } yield (liabilityDetails, totalValueRow, sectorsRow, weightRows)).fold {
        logger.warn("[CheckImportDetailsController][onPageLoad] Unable to create summary lists due to missing answers")
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
      } { case (liabilityDetails, totalValueRow, sectorsRow, weightRows) =>
        Ok(
          view(
            estimatedAmounts = SummaryListViewModel(rows = Seq(totalValueRow)),
            sectors = SummaryListViewModel(rows = Seq(sectorsRow)),
            estimatedWeights = SummaryListViewModel(rows = weightRows),
            liabilityStartDate = liabilityDetails.liabilityStartDateString,
            liabilityEndDate = liabilityDetails.liabilityPeriodEndDateString
          )
        )
      }
  }
}
