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

package pages

import base.SpecBase
import controllers.importDetails.routes
import models.*
import play.api.mvc.Call

class SectorsToImportPageSpec extends SpecBase {

  val answersWithSectors: UserAnswers = emptyUserAnswers
    .withPage(SectorsToImportPage, List("Aluminium", "Cement"))
    .withPage(ImportWeightPage("aluminium"), BigDecimal(5000))
    .withPage(ImportWeightPage("cement"), BigDecimal(2000))

  "SectorsToImportPage" when {

    "in Normal mode" must {

      "go to the first import weight page when sectors have been selected" in {
        SectorsToImportPage.nextPage(NormalMode, answersWithSectors) mustBe routes.ImportWeightController
          .onPageLoad("aluminium", NormalMode)
      }

      "go to journey recovery when there is no answer in the user answers" in {
        SectorsToImportPage.nextPage(NormalMode, emptyUserAnswers) mustBe controllers.routes.JourneyRecoveryController
          .onPageLoad()
      }
    }

    "in Check mode" must {

      "go to the next sector without a weight, skipping sectors that already have one, when the sectors have been changed" in {
        val answers = emptyUserAnswers
          .withPage(SectorsToImportPage, List("Aluminium", "Cement", "Hydrogen"))
          .withPage(ImportWeightPage("aluminium"), BigDecimal(5000))
          .withPage(ImportWeightPage("cement"), BigDecimal(2000))

        SectorsToImportPage.nextPage(CheckMode, answers) mustBe routes.ImportWeightController
          .onPageLoad("hydrogen", CheckMode)
      }

      "go to the CYA page when every selected sector already has a weight" in {
        Seq(true, false).foreach { hasAnswerChanged =>
          SectorsToImportPage.nextPage(CheckMode, answersWithSectors, hasAnswerChanged) mustBe
            routes.CheckImportDetailsController.onPageLoad()
        }
      }

      "go to journey recovery when there is no answer in the user answers" in {
        SectorsToImportPage.nextPage(CheckMode, emptyUserAnswers) mustBe controllers.routes.JourneyRecoveryController
          .onPageLoad()
      }
    }

    "in Final Check mode" must {

      "go to the next sector without a weight, skipping sectors that already have one, when the sectors have been changed" in {
        val answers = emptyUserAnswers
          .withPage(SectorsToImportPage, List("Aluminium", "Cement", "Hydrogen"))
          .withPage(ImportWeightPage("aluminium"), BigDecimal(5000))
          .withPage(ImportWeightPage("cement"), BigDecimal(2000))

        SectorsToImportPage.nextPage(FinalCheckMode, answers) mustBe
          routes.ImportWeightController.onPageLoad("hydrogen", FinalCheckMode)
      }

      "go to the CheckAndSubmit page when every selected sector already has a weight" in {
        Seq(true, false).foreach { hasAnswerChanged =>
          SectorsToImportPage.nextPage(FinalCheckMode, answersWithSectors, hasAnswerChanged) mustBe
            controllers.routes.CheckAndSubmitController.onPageLoad()
        }
      }

      "go to journey recovery when there is no answer in the user answers" in {
        SectorsToImportPage.nextPage(FinalCheckMode, emptyUserAnswers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    ".cleanup" must {

      "remove existing answers from individual sector weight pages that are no longer selected" in {
        val result = SectorsToImportPage.cleanup(Some(List("Cement")), answersWithSectors).get
        result.get(ImportWeightPage("aluminium")) mustBe None
        result.get(ImportWeightPage("cement"))    mustBe Some(BigDecimal(2000))
      }

      "not remove existing answers if they match sectors that have been selected" in {
        val result = SectorsToImportPage.cleanup(Some(List("Aluminium", "Cement")), answersWithSectors).get
        result.get(ImportWeightPage("aluminium")) mustBe Some(BigDecimal(5000))
        result.get(ImportWeightPage("cement"))    mustBe Some(BigDecimal(2000))
      }
    }
  }
}
