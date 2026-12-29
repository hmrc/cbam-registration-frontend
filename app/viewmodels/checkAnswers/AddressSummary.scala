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

import controllers.contactDetails.routes
import models.{CheckMode, FinalCheckMode, UserAnswers}
import pages.contactDetails.AddressPage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object AddressSummary {

  def row(answers: UserAnswers, isFinalCheck: Boolean)(implicit messages: Messages): Option[SummaryListRow] =
    answers.get(AddressPage).map { answer =>
      SummaryListRowViewModel(
        key = "address.checkYourAnswersLabel",
        value = ValueViewModel(HtmlContent(answer.htmlString)),
        actions = Seq(
          ActionItemViewModel(
            "site.change",
            if (isFinalCheck) routes.AddressLookupController.initialise(FinalCheckMode).url
            else routes.AddressLookupController.initialise(CheckMode).url
          )
            .withVisuallyHiddenText(messages("address.change.hidden"))
        )
      )
    }
}
