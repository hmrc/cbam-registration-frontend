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

package views

import common.TestData
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.CheckAndSubmitView

class CheckAndSubmitViewSpec extends ViewTestHelpers with TestData {

  implicit val viewTest: ViewTest = new ViewTest {
    override val page: Html          = inject[CheckAndSubmitView].apply(testCheckImportDetailsViewModel, testSummaryList)
    override val pageTitle: String   = "Check and submit your answers"
    override val pageHeading: String = "Check and submit your answers"
  }

  "CheckAndSubmitView" should {
    basicChecks()

    checkContentOnPage("Check import details", "#import-details-heading")
    checkContentOnPage("Total value", "#total-value .govuk-summary-list__key")
    checkContentOnPage("£10,000", "#total-value .govuk-summary-list__value")
    checkContentOnPage("Change", "#total-value .govuk-summary-list__actions")

    checkContentOnPage("Check CBAM imports", "#sectors-heading")
    checkContentOnPage("Sectors", "#sectors .govuk-summary-list__key")
    checkContentOnPage("Aluminium<br>Hydrogen", "#sectors .govuk-summary-list__value")
    checkContentOnPage("Change", "#sectors .govuk-summary-list__actions")

    checkContentOnPage("Estimated weights of CBAM imports", "#estimated-weights-heading")
    checkContentOnPage(
      "These are the estimated weights of the goods you expect to import into the UK from 11 June 2024 to 11 June 2025.",
      "#estimated-weights-p"
    )
    checkContentOnPage(
      "Aluminium",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__key"
    )
    checkContentOnPage(
      "1,234.56kg",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__value"
    )
    checkContentOnPage(
      "Change",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__actions"
    )
    checkContentOnPage(
      "Hydrogen",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__key"
    )
    checkContentOnPage("88kg", "#estimated-weights .govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__value")
    checkContentOnPage(
      "Change",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__actions"
    )

    checkContentOnPage("Check contact details", "#contact-details-heading")
    checkContentOnPage("Question", "#contact-details .govuk-summary-list__key")
    checkContentOnPage("Answer", "#contact-details .govuk-summary-list__value")
    checkContentOnPage("Change", "#contact-details .govuk-summary-list__actions")

    checkFormCall(controllers.routes.CheckAndSubmitController.onSubmit().url)
    checkContentOnPage("Now submit your registration", "#submit-heading")
    checkContentOnPage(
      "By submitting this registration you are confirming that, to the best of your knowledge, the details you are providing are correct.",
      "#declaration"
    )
    checkButton("Accept and submit", ".govuk-button")
    checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
  }
}
