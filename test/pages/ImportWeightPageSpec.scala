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
import models.{CheckMode, FinalCheckMode, NormalMode, UserAnswers}

class ImportWeightPageSpec extends SpecBase {

  val answersWithSectors: UserAnswers = emptyUserAnswers
    .withPage(SectorsToImportPage, List("Aluminium", "Cement"))
    .withPage(ImportWeightPage("aluminium"), BigDecimal(5000))
    .withPage(ImportWeightPage("cement"), BigDecimal(2000))

  "ImportWeightPage" when {

    "in Normal mode" must {

      "go to the next sector question page when there is another sector weight question to answer" in {
        ImportWeightPage("aluminium").nextPage(NormalMode, answersWithSectors) mustBe routes.ImportWeightController
          .onPageLoad("cement", NormalMode)
      }

      "go to the CYA page when there are no more sector weight questions to answer" in {
        ImportWeightPage("cement").nextPage(NormalMode, answersWithSectors) mustBe routes.CheckImportDetailsController
          .onPageLoad()
      }

      "go to journey recovery if there are no sectors to import in the user answers" in {
        val userAnswers = answersWithSectors.withoutPage(SectorsToImportPage)
        ImportWeightPage("aluminium")
          .nextPage(NormalMode, userAnswers) mustBe controllers.routes.JourneyRecoveryController.onPageLoad()
      }

      "go to journey recovery if there is no answer for the given weight in the user answers" in {
        val userAnswers =
          answersWithSectors.withoutPage(ImportWeightPage("aluminium")).withoutPage(ImportWeightPage("cement"))
        ImportWeightPage("aluminium")
          .nextPage(NormalMode, userAnswers) mustBe controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Check mode" must {

      "go to the next sector without a weight, skipping sectors that already have one" in {
        val answers = emptyUserAnswers
          .withPage(SectorsToImportPage, List("Aluminium", "Cement", "Hydrogen"))
          .withPage(ImportWeightPage("aluminium"), BigDecimal(5000))
          .withPage(ImportWeightPage("cement"), BigDecimal(2000))

        ImportWeightPage("aluminium").nextPage(CheckMode, answers) mustBe routes.ImportWeightController
          .onPageLoad("hydrogen", CheckMode)
      }

      "go to the CYA page when there are no remaining sectors without a weight" in {
        Seq(true, false).foreach { hasAnswerChanged =>
          ImportWeightPage("aluminium").nextPage(CheckMode, answersWithSectors, hasAnswerChanged) mustBe
            routes.CheckImportDetailsController.onPageLoad()
        }
      }

      "go to journey recovery if there are no sectors to import in the user answers" in {
        val userAnswers = answersWithSectors.withoutPage(SectorsToImportPage)
        ImportWeightPage("aluminium").nextPage(CheckMode, userAnswers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }

      "go to journey recovery if there is no answer for the given weight in the user answers" in {
        ImportWeightPage("aluminium").nextPage(CheckMode, emptyUserAnswers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Final Check mode" must {

      "go to the next sector without a weight, skipping sectors that already have one" in {
        val answers = emptyUserAnswers
          .withPage(SectorsToImportPage, List("Aluminium", "Cement", "Hydrogen"))
          .withPage(ImportWeightPage("aluminium"), BigDecimal(5000))
          .withPage(ImportWeightPage("cement"), BigDecimal(2000))

        ImportWeightPage("aluminium").nextPage(FinalCheckMode, answers) mustBe
          routes.ImportWeightController.onPageLoad("hydrogen", FinalCheckMode)
      }

      "go to the CheckAndSubmit page when there are no remaining sectors without a weight" in {
        Seq(true, false).foreach { hasAnswerChanged =>
          ImportWeightPage("aluminium").nextPage(FinalCheckMode, answersWithSectors, hasAnswerChanged) mustBe
            controllers.routes.CheckAndSubmitController.onPageLoad()
        }
      }

      "go to journey recovery if there are no sectors to import in the user answers" in {
        val userAnswers = answersWithSectors.withoutPage(SectorsToImportPage)
        ImportWeightPage("aluminium").nextPage(FinalCheckMode, userAnswers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }

      "go to journey recovery if there is no answer for the given weight in the user answers" in {
        ImportWeightPage("aluminium").nextPage(FinalCheckMode, emptyUserAnswers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }
  }
}
