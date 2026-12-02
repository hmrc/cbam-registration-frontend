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

package views.checkDetails

import forms.ConfirmAccountFormProvider
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.checkDetails.ConfirmAccountView

class ConfirmAccountViewSpec extends ViewTestHelpers {

  private val form = new ConfirmAccountFormProvider()()

  "ConfirmAccount view" should {

    implicit val viewTest: ViewTest = new ViewTest {
      override val page: Html          = inject[ConfirmAccountView].apply(form, "ABC Limited", "GB123456789000")
      override val pageTitle: String   = "Confirm account details"
      override val pageHeading: String = "Confirm account details"
    }

    basicChecks()
    checkElementExists("h1.govuk-heading-l")
    checkContentOnPage("We found these details linked to your account.", ".govuk-body")
    checkContentOnPage("Organisation name", ".govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__key")
    checkContentOnPage("ABC Limited", ".govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__value")
    checkContentOnPage("EORI number", ".govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__key")
    checkContentOnPage("GB123456789000", ".govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__value")
    checkContentOnPage(
      "Are these the details of the importer you’re registering for CBAM?",
      ".govuk-fieldset__legend--m"
    )
    checkRadioButton("Yes", selected = false, ".govuk-radios__item:nth-of-type(1)")
    checkRadioButton(
      "No, I need to register a different importer",
      selected = false,
      ".govuk-radios__item:nth-of-type(2)"
    )
    checkButton("Save and continue", "#continue")
    checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group a")
    checkFormCall(controllers.checkDetails.routes.ConfirmAccountController.onSubmit().url)
  }

  "ConfirmAccount view with no answer submitted" should {

    implicit val viewTest: ViewTest = new ViewTest {
      override val page: Html          =
        inject[ConfirmAccountView].apply(form.bind(Map("value" -> "")), "ABC Limited", "GB123456789000")
      override val pageTitle: String   = "Error: Confirm account details"
      override val pageHeading: String = "Confirm account details"
    }

    checkTitle()
    checkErrorSummary("Select yes if these are the details of the importer you’re registering for CBAM")
    checkErrorMessageOnForm("Select yes if these are the details of the importer you’re registering for CBAM")
    checkAttribute("href", "#value_0", ".govuk-error-summary a")
  }
}
