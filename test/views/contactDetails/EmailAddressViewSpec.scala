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

import controllers.contactDetails.routes
import forms.contactDetails.EmailAddressFormProvider
import models.NormalMode
import play.api.data.Form
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.contactDetails.EmailAddressView

class EmailAddressViewSpec extends ViewTestHelpers {

  val title = "What is your email address?"

  "EmailAddress view" when {

    "there are no errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[String]           = EmailAddressFormProvider()()
        override val page: Html          = inject[EmailAddressView].apply(form, NormalMode)
        override val pageTitle: String   = title
        override val pageHeading: String = title
      }

      basicChecks()

      checkElementDoesNotExist(".govuk-hint")
      checkAttribute("type", "email", ".govuk-input")
      checkAttribute("autocomplete", "email", ".govuk-input")
      checkInputField(selector = ".govuk-input")

      checkFormCall(routes.EmailAddressController.onSubmit(NormalMode).url)

      checkButton("Save and continue", ".govuk-button")
      checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
    }

    "there are errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[String]           = EmailAddressFormProvider()().bind(Map("value" -> ""))
        override val page: Html          = inject[EmailAddressView].apply(form, NormalMode)
        override val pageTitle: String   = s"Error: $title"
        override val pageHeading: String = title
      }

      basicChecks()

      checkErrorSummary("Enter your email address")
      checkErrorMessageOnForm("Enter your email address")
    }

    "the email address is in the wrong format" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[String]           = EmailAddressFormProvider()().bind(Map("value" -> "not-an-email"))
        override val page: Html          = inject[EmailAddressView].apply(form, NormalMode)
        override val pageTitle: String   = s"Error: $title"
        override val pageHeading: String = title
      }

      basicChecks()

      checkErrorSummary("Enter an email address in the correct format, like name@example.com")
      checkErrorMessageOnForm("Enter an email address in the correct format, like name@example.com")
    }
  }
}
