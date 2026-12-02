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

import models.NormalMode
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.importDetails.EstimatedGoodsView

import java.time.LocalDate

class EstimatedGoodsViewSpec extends ViewTestHelpers {

  private val title: String = "Estimated CBAM goods"

  private val sectorsToImportUrl: String =
    controllers.importDetails.routes.SectorsToImportController.onPageLoad(NormalMode).url

  "EstimatedGoods view" should {
    implicit val viewTest: ViewTest = new ViewTest {
      override val page: Html          =
        inject[EstimatedGoodsView].apply(LocalDate.of(2026, 4, 1), LocalDate.of(2027, 4, 1))
      override val pageTitle: String   = title
      override val pageHeading: String = title
    }

    basicChecks()

    checkContentOnPage(
      "We need to know the estimated weight of CBAM goods you expect to import, in kilograms (kg), between 1 April 2026 and 1 April 2027.",
      ".govuk-body:nth-of-type(1)"
    )

    checkContentOnPage(
      "We’ll only use these details if you do not submit your first CBAM return on time.",
      ".govuk-body:nth-of-type(2)"
    )

    checkContentOnPage(
      "If this happens, we may use these figures to calculate an estimated CBAM charge.",
      ".govuk-body:nth-of-type(3)"
    )

    checkLinkOnPage("Save and continue", sectorsToImportUrl, ".govuk-button")
    checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-button-group > .govuk-link")
  }
}
