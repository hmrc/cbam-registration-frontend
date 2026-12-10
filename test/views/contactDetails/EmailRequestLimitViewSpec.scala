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

package views.contactDetails

import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.contactDetails.EmailRequestLimitView

class EmailRequestLimitViewSpec extends ViewTestHelpers {

  val title = "You have entered the wrong confirmation code too many times"

  "EmailRequestLimit view" should {

    implicit val viewTest: ViewTest = new ViewTest {
      override val page: Html          = inject[EmailRequestLimitView].apply()
      override val pageTitle: String   = title
      override val pageHeading: String = title
    }

    basicChecks()

    checkContentOnPage(
      "To keep your account secure, we limit how many times you can enter an email confirmation code.",
      ".govuk-body:nth-of-type(1)"
    )
    checkContentOnPage("Try again in 24 hours.", ".govuk-body:nth-of-type(2)")
  }
}
