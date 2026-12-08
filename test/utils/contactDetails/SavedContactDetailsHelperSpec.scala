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

import base.SpecBase
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryList

class SavedContactDetailsHelperSpec extends SpecBase {

  val helper = new SavedContactDetailsHelper

  implicit val messages: Messages = messages(app)

  ".getSummaryList" must {

    "return a summary list when phone number is present" in {
      val expectedKeys = List("Email address", "Phone number", "Address")

      val expectedValues = List(testEmail, testPhone, "18 Arundel Mews<br>Worthing<br>BN11 5RG<br>United Kingdom")

      val summaryList: SummaryList = helper.getSummaryList(testEmail, Some(testPhone), testAddress)

      summaryList.rows.map(_.key.content.asHtml.toString)   mustBe expectedKeys
      summaryList.rows.map(_.value.content.asHtml.toString) mustBe expectedValues
      summaryList.rows.flatMap(_.actions)                   mustBe Seq.empty
    }

    "return a summary list when phone number is absent" in {
      val expectedKeys = List("Email address", "Address")

      val expectedValues = List(testEmail, "18 Arundel Mews<br>Worthing<br>BN11 5RG<br>United Kingdom")

      val summaryList: SummaryList = helper.getSummaryList(testEmail, None, testAddress)

      summaryList.rows.map(_.key.content.asHtml.toString)   mustBe expectedKeys
      summaryList.rows.map(_.value.content.asHtml.toString) mustBe expectedValues
      summaryList.rows.flatMap(_.actions)                   mustBe Seq.empty
    }
  }
}
