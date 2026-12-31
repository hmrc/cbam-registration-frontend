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

import config.WeightFormatter.weightFormat
import controllers.importDetails.routes
import models.{CheckMode, FinalCheckMode, UserAnswers}
import pages.ImportWeightPage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import utils.importDetails.SectorConvert.urlToContent
import viewmodels.implicits.*

object ImportWeightSummary {

  def row(
      answers: UserAnswers,
      sectorType: String,
      isFinalCheck: Boolean
  )(implicit messages: Messages): Option[SummaryListRow] =
    answers.get(ImportWeightPage(sectorType)).map { answer =>
      val sectorName = urlToContent(sectorType)
      SummaryListRowViewModel(
        key = KeyViewModel(messages("importWeight.checkYourAnswersLabel", sectorName.capitalize)),
        value = ValueViewModel(weightFormat(answer)),
        actions = Seq(
          ActionItemViewModel(
            "site.change",
            if (isFinalCheck) routes.ImportWeightController.onPageLoad(sectorType, FinalCheckMode).url
            else routes.ImportWeightController.onPageLoad(sectorType, CheckMode).url
          )
            .withVisuallyHiddenText(messages("importWeight.change.hidden", sectorName))
        )
      )
    }
}
