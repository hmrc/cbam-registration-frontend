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

import models.Address
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.HtmlContent
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

class SavedContactDetailsHelper {

  def getSummaryList(
      email: String,
      maybePhone: Option[String],
      address: Address
  )(implicit messages: Messages): SummaryList = {
    val emailRow = SummaryListRowViewModel(
      key = "savedContactDetails.email",
      value = ValueViewModel(email)
    )

    val maybePhoneRow = maybePhone.map { phone =>
      SummaryListRowViewModel(
        key = "savedContactDetails.phone",
        value = ValueViewModel(phone)
      )
    }

    val addressRow = SummaryListRowViewModel(
      key = "savedContactDetails.address",
      value = ValueViewModel(HtmlContent(address.htmlString))
    )

    val rows: Seq[SummaryListRow] = Seq(
      Some(emailRow),
      maybePhoneRow,
      Some(addressRow)
    ).flatten

    SummaryListViewModel(rows = rows)
  }

}
