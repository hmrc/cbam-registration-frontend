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

package utils.contactDetails

import models.UserAnswers
import pages.contactDetails.*
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import viewmodels.checkAnswers.*
import viewmodels.govuk.summarylist.*

class CheckContactDetailsHelper {

  def getSummaryList(
      userAnswers: UserAnswers,
      isFinalCheck: Boolean
  )(implicit messages: Messages): Option[SummaryList] =
    for {
      emailVerified       <- userAnswers.get(EmailVerifiedPage)
      if emailVerified
      nameRow             <- ContactNameSummary.row(userAnswers, isFinalCheck)
      jobTitleRow         <- JobTitleSummary.row(userAnswers, isFinalCheck)
      emailAddressRow     <- EmailAddressSummary.row(userAnswers, isFinalCheck)
      contactByPhone      <- userAnswers.get(ContactByPhonePage)
      contactByPhoneRow   <- ContactByPhoneSummary.row(userAnswers, isFinalCheck)
      maybePhoneNumberRow <-
        if (contactByPhone) PhoneNumberSummary.row(userAnswers, isFinalCheck).map(Some(_)) else Some(None)
      addressRow          <- AddressSummary.row(userAnswers, isFinalCheck)
    } yield {
      val rows: Seq[SummaryListRow] = Seq(
        Some(nameRow),
        Some(jobTitleRow),
        Some(emailAddressRow),
        Some(contactByPhoneRow),
        maybePhoneNumberRow,
        Some(addressRow)
      ).flatten
      SummaryListViewModel(rows = rows)
    }

}
