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
import forms.importDetails.ImportWeightFormProvider
import models.NormalMode
import play.api.data.Form
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.importDetails.ImportWeightView

class ImportWeightViewSpec extends ViewTestHelpers {

  val sectorType      = "hydrogen"
  val startDateString = "5 May 2025"
  val endDateString   = "5 May 2026"
  val title           =
    s"How much $sectorType do you expect to import into the UK between $startDateString and $endDateString that is liable for CBAM?"

  "ImportWeight view" when {

    "there are no errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[BigDecimal]       = ImportWeightFormProvider()(sectorType)
        override val page: Html          =
          inject[ImportWeightView].apply(form, sectorType, startDateString, endDateString, NormalMode)
        override val pageTitle: String   = title
        override val pageHeading: String = title
      }

      basicChecks()

      checkInputField(".govuk-input")
      checkContentOnPage("kg", ".govuk-input__suffix")

      checkFormCall(routes.ImportWeightController.onSubmit(sectorType, NormalMode).url)

      checkButton("Save and continue", ".govuk-button")
      checkLinkOnPage("Save and come back later", "/todo", ".govuk-button-group > .govuk-link")
    }

    "there are errors in the form" should {

      implicit val viewTest: ViewTest = new ViewTest {
        val form: Form[BigDecimal]       = ImportWeightFormProvider()(sectorType).bind(Map("value" -> ""))
        override val page: Html          =
          inject[ImportWeightView].apply(form, sectorType, startDateString, endDateString, NormalMode)
        override val pageTitle: String   = s"Error: $title"
        override val pageHeading: String = title
      }

      basicChecks()

      checkErrorSummary(s"Enter how much $sectorType you expect to import into the UK")
      checkErrorMessageOnForm(s"Enter how much $sectorType you expect to import into the UK")
    }
  }
}
