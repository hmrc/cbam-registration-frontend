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

package viewmodels.checkAnswers

import cats.syntax.all.*
import config.CurrencyFormatter.currencyFormat
import controllers.importDetails.routes
import models.{CheckMode, FinalCheckMode, UserAnswers}
import pages.TotalValueImportedPage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object TotalValueImportedSummary {

  def row(answers: UserAnswers, isFinalCheck: Boolean)(implicit messages: Messages): Option[SummaryListRow] =
    (answers.get(TotalValueImportedPage), answers.liabilityDetails).mapN { (amount, liabilityDetails) =>
      SummaryListRowViewModel(
        key = KeyViewModel(
          messages(
            "totalValueImported.checkYourAnswersLabel",
            liabilityDetails.liabilityStartDateString,
            liabilityDetails.liabilityPeriodEndDateString
          )
        ),
        value = ValueViewModel(currencyFormat(amount)),
        actions = Seq(
          ActionItemViewModel(
            "site.change",
            if (isFinalCheck) routes.TotalValueImportedController.onPageLoad(FinalCheckMode).url
            else routes.TotalValueImportedController.onPageLoad(CheckMode).url
          )
            .withVisuallyHiddenText(
              messages(
                "totalValueImported.change.hidden",
                liabilityDetails.liabilityStartDateString,
                liabilityDetails.liabilityPeriodEndDateString
              )
            )
        )
      )
    }
}
