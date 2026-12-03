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

package views.importDetails

import controllers.importDetails.routes
import forms.importDetails.TotalValueImportedFormProvider
import models.{LiabilityDetails, NormalMode}
import play.api.data.Form
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.importDetails.TotalValueImportedView

import java.time.LocalDate

class TotalValueImportedViewSpec extends ViewTestHelpers {

  val liabilityDetails = LiabilityDetails(LocalDate.of(2027, 3, 27), true)

  val title = "What was the total value of CBAM goods you imported between 27 March 2027 and 27 March 2028?"

  "TotalValueImported view" when {

    "there are no errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[BigDecimal]       = TotalValueImportedFormProvider()()
        override val page: Html          = inject[TotalValueImportedView].apply(form, NormalMode, liabilityDetails)
        override val pageTitle: String   = title
        override val pageHeading: String = title
      }

      basicChecks()

      checkContentOnPage("For example, £60,000 or £190,340.54", ".govuk-hint")
      checkContentOnPage("£", ".govuk-input__prefix")
      checkInputField(selector = ".govuk-input")

      checkFormCall(routes.TotalValueImportedController.onSubmit(NormalMode).url)

      checkButton("Save and continue", ".govuk-button")
      checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
    }

    "there are errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[BigDecimal]       = TotalValueImportedFormProvider()().bind(Map("value" -> ""))
        override val page: Html          = inject[TotalValueImportedView].apply(form, NormalMode, liabilityDetails)
        override val pageTitle: String   = s"Error: $title"
        override val pageHeading: String = title
      }

      basicChecks()

      checkErrorSummary("Enter total value of CBAM goods you imported, in pounds")
      checkErrorMessageOnForm("Enter total value of CBAM goods you imported, in pounds")
    }
  }
}
