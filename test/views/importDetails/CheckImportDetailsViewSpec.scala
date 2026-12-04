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

import common.TestData
import models.CheckMode
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.importDetails.CheckImportDetailsView

import java.time.LocalDate

class CheckImportDetailsViewSpec extends ViewTestHelpers with TestData {

  private val title: String = "Check import details"

  "CheckImportDetails view" should {
    implicit val viewTest: ViewTest = new ViewTest {
      override val page: Html          = inject[CheckImportDetailsView].apply(
        testSummaryList,
        Seq("Aluminium", "Cement"),
        testSummaryList,
        LocalDate.of(2027, 4, 1),
        LocalDate.of(2028, 4, 1)
      )
      override val pageTitle: String   = title
      override val pageHeading: String = title
    }

    basicChecks()

    checkContentOnPage("Estimated CBAM amounts", "#estimated-amounts-heading")
    checkContentOnPage("Question", "#estimated-amounts .govuk-summary-list__key")

    checkContentOnPage("CBAM imports", "#sectors-heading")
    checkContentOnPage("CBAM sectors expected to import", "#sectors .govuk-summary-list__key")
    checkContentOnPage("Aluminium Cement", "#sectors .govuk-summary-list__value")

    "separate each sector with a line break" in {
      viewTest.select("#sectors .govuk-summary-list__value br").size() shouldBe 1
    }

    checkLinkOnPage(
      "Change which CBAM sectors you expect to import goods from",
      controllers.importDetails.routes.SectorsToImportController.onPageLoad(CheckMode).url,
      "#sectors .govuk-summary-list__actions a"
    )

    checkContentOnPage("Estimated weights of CBAM imports", "#estimated-weights-heading")
    checkContentOnPage(
      "These are the estimated weights of the goods you expect to import into the UK from 1 April 2027 to 1 April 2028.",
      "#estimated-weights-p1"
    )
    checkContentOnPage("Question", "#estimated-weights .govuk-summary-list__key")

    checkLinkOnPage("Save and continue", "/todo-check-import-details-continue", ".govuk-button")
    checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
  }
}
