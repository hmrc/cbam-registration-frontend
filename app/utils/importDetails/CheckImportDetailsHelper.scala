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

package utils.importDetails

import cats.syntax.all.*
import models.UserAnswers
import pages.SectorsToImportPage
import play.api.i18n.Messages
import utils.importDetails.SectorConvert.sectorToUrl
import viewmodels.checkAnswers.{ImportWeightSummary, SectorsToImportSummary, TotalValueImportedSummary}
import viewmodels.govuk.all.SummaryListViewModel
import viewmodels.importDetails.CheckImportDetailsViewModel

class CheckImportDetailsHelper {

  def getCheckImportDetailsViewModel(
      userAnswers: UserAnswers,
      isFinalCheck: Boolean
  )(implicit messages: Messages): Option[CheckImportDetailsViewModel] =
    for {
      liabilityDetails <- userAnswers.liabilityDetails
      totalValueRow    <- TotalValueImportedSummary.row(userAnswers, isFinalCheck)
      sectorsRow       <- SectorsToImportSummary.row(userAnswers, isFinalCheck)
      sectors          <- userAnswers.get(SectorsToImportPage)
      weightRows       <- sectors.traverse(sector => ImportWeightSummary.row(userAnswers, sectorToUrl(sector), isFinalCheck))
    } yield {
      val totalValueSummaryList       = SummaryListViewModel(rows = Seq(totalValueRow))
      val sectorsSummaryList          = SummaryListViewModel(rows = Seq(sectorsRow))
      val estimatedWeightsSummaryList = SummaryListViewModel(rows = weightRows)

      CheckImportDetailsViewModel(
        totalValueSummaryList,
        sectorsSummaryList,
        estimatedWeightsSummaryList,
        liabilityDetails.liabilityStartDateString,
        liabilityDetails.liabilityPeriodEndDateString
      )
    }

}
