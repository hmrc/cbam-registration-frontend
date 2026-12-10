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

import common.TestData
import forms.contactDetails.SavedContactDetailsFormProvider
import play.api.data.Form
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.contactDetails.SavedContactDetailsView

class SavedContactDetailsViewSpec extends ViewTestHelpers with TestData {

  val title = "Saved contact details"

  "SavedContactDetails view" when {

    "there are no errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[Boolean]          = SavedContactDetailsFormProvider()()
        override val page: Html          = inject[SavedContactDetailsView].apply(form, testSummaryListNoActions)
        override val pageTitle: String   = title
        override val pageHeading: String = title
      }

      basicChecks()

      checkContentOnPage("We found these contact details linked to your account.", ".govuk-body")

      checkContentOnPage("Key", ".govuk-summary-list__key")
      checkContentOnPage("Value", ".govuk-summary-list__value")

      checkContentOnPage("Can we use these details to contact you?", ".govuk-fieldset__legend")
      checkRadioButton(
        content = "Yes",
        selected = false,
        selector = ".govuk-radios__item:nth-of-type(1)"
      )
      checkRadioButton(
        content = "No, I need to enter different contact details",
        selected = false,
        selector = ".govuk-radios__item:nth-of-type(2)"
      )

      checkFormCall(controllers.contactDetails.routes.SavedContactDetailsController.onSubmit().url)

      checkButton("Save and continue", ".govuk-button")
      checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
    }

    "there are errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[Boolean]          = SavedContactDetailsFormProvider()().bind(Map("value" -> ""))
        override val page: Html          = inject[SavedContactDetailsView].apply(form, testSummaryListNoActions)
        override val pageTitle: String   = s"Error: $title"
        override val pageHeading: String = title
      }

      basicChecks()

      checkErrorSummary("Select yes if we can use these details to contact you")
      checkErrorMessageOnForm("Select yes if we can use these details to contact you")
    }
  }
}
