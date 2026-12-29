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

import models.{CheckMode, UserAnswers}
import pages.*
import play.api.i18n.{Lang, Messages}
import play.api.libs.json.Json
import play.twirl.api.Html
import utils.{DateTimeFormats, ViewTestHelpers}
import viewmodels.checkAnswers.{ImportWeightSummary, SectorsToImportSummary, TotalValueImportedSummary}
import viewmodels.govuk.summarylist.*
import viewmodels.importDetails.CheckImportDetailsViewModel
import views.html.importDetails.CheckImportDetailsView

import java.time.LocalDate

class CheckImportDetailsViewSpec extends ViewTestHelpers {

  private val title: String = "Check import details"

  private val expectToExceedDate: LocalDate = LocalDate.now().minusDays(1)

  private val formatter          = DateTimeFormats.dateTimeFormat()(Lang("en"))
  private val liabilityStartDate = formatter.format(expectToExceedDate)
  private val liabilityEndDate   = formatter.format(expectToExceedDate.plusMonths(12))

  private val answers: UserAnswers = UserAnswers(
    credId = "id",
    data = Json.obj(
      ForwardLookingThresholdPage.toString        -> true,
      ExpectToExceedThresholdPage.toString        -> expectToExceedDate,
      BackwardLookingThresholdPage.toString       -> false,
      TotalValueImportedPage.toString             -> BigDecimal(63000),
      SectorsToImportPage.toString                -> Json.arr("Aluminium", "Iron and steel"),
      ImportWeightPage("aluminium").toString      -> BigDecimal(1000),
      ImportWeightPage("iron-and-steel").toString -> BigDecimal(233332)
    )
  )

  "CheckImportDetails view" should {
    implicit val viewTest: ViewTest = new ViewTest {
      private implicit val msgs: Messages = mcc
      override val page: Html             = inject[CheckImportDetailsView].apply(
        CheckImportDetailsViewModel(
          SummaryListViewModel(TotalValueImportedSummary.row(answers, isFinalCheck = false).toSeq),
          SummaryListViewModel(SectorsToImportSummary.row(answers, isFinalCheck = false).toSeq),
          SummaryListViewModel(
            Seq("aluminium", "iron-and-steel").flatMap(ImportWeightSummary.row(answers, _, isFinalCheck = false))
          ),
          liabilityStartDate,
          liabilityEndDate
        )
      )
      override val pageTitle: String      = title
      override val pageHeading: String    = title
    }

    basicChecks()

    checkContentOnPage("Estimated CBAM amounts", "#estimated-amounts-heading")
    checkContentOnPage(
      s"What was the total value of CBAM goods you imported between $liabilityStartDate and $liabilityEndDate?",
      "#estimated-amounts .govuk-summary-list__key"
    )
    checkContentOnPage("£63,000", "#estimated-amounts .govuk-summary-list__value")
    checkLinkOnPage(
      s"Change the total value of CBAM goods you imported between $liabilityStartDate and $liabilityEndDate",
      controllers.importDetails.routes.TotalValueImportedController.onPageLoad(CheckMode).url,
      "#estimated-amounts .govuk-summary-list__actions a"
    )

    checkContentOnPage("CBAM imports", "#sectors-heading")
    checkContentOnPage("CBAM sectors expected to import", "#sectors .govuk-summary-list__key")
    checkContentOnPage("Aluminium Iron and steel", "#sectors .govuk-summary-list__value")

    "separate each sector with a line break" in {
      viewTest.select("#sectors .govuk-summary-list__value br").size() shouldBe 1
    }

    checkLinkOnPage(
      "Change sectors expected to import",
      controllers.importDetails.routes.SectorsToImportController.onPageLoad(CheckMode).url,
      "#sectors .govuk-summary-list__actions a"
    )

    checkContentOnPage("Estimated weights of CBAM imports", "#estimated-weights-heading")
    checkContentOnPage(
      s"These are the estimated weights of the goods you expect to import into the UK from $liabilityStartDate to $liabilityEndDate.",
      "#estimated-weights-p1"
    )
    checkContentOnPage(
      "Aluminium",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__key"
    )
    checkContentOnPage(
      "1,000kg",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__value"
    )
    checkLinkOnPage(
      "Change the estimated weight of aluminium you expect to import",
      controllers.importDetails.routes.ImportWeightController.onPageLoad("aluminium", CheckMode).url,
      "#estimated-weights .govuk-summary-list__row:nth-of-type(1) .govuk-summary-list__actions a"
    )
    checkContentOnPage(
      "Iron and steel",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__key"
    )
    checkContentOnPage(
      "233,332kg",
      "#estimated-weights .govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__value"
    )
    checkLinkOnPage(
      "Change the estimated weight of iron and steel you expect to import",
      controllers.importDetails.routes.ImportWeightController.onPageLoad("iron-and-steel", CheckMode).url,
      "#estimated-weights .govuk-summary-list__row:nth-of-type(2) .govuk-summary-list__actions a"
    )

    checkLinkOnPage("Save and continue", controllers.routes.TaskListController.onPageLoad().url, ".govuk-button")
    checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
  }
}
