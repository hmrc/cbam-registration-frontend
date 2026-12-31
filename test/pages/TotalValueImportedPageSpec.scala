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
import controllers.routes
import models.*

class TotalValueImportedPageSpec extends SpecBase {

  "TotalValueImportedPage" when {

    "in Normal mode" must {

      "go to EstimatedGoodsController when a value has been provided" in {
        val answers = emptyUserAnswers.withPage(TotalValueImportedPage, 1234.56)
        TotalValueImportedPage.nextPage(NormalMode, answers) mustBe
          controllers.importDetails.routes.EstimatedGoodsController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        TotalValueImportedPage.nextPage(NormalMode, answers) mustBe routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Check mode" must {

      "go to Check Import Details when the answer has changed" in {
        val answers = emptyUserAnswers.withPage(TotalValueImportedPage, 1234.56)
        TotalValueImportedPage.nextPage(CheckMode, answers) mustBe
          controllers.importDetails.routes.CheckImportDetailsController.onPageLoad()
      }

      "go to Check Import Details when the answer has not changed" in {
        val answers = emptyUserAnswers.withPage(TotalValueImportedPage, 1234.56)
        TotalValueImportedPage.nextPage(CheckMode, answers, hasAnswerChanged = false) mustBe
          controllers.importDetails.routes.CheckImportDetailsController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        TotalValueImportedPage.nextPage(CheckMode, answers) mustBe routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Final Check mode" must {

      "go to the CheckAndSubmit page when the answer has changed" in {
        val answers = emptyUserAnswers.withPage(TotalValueImportedPage, 1234.56)
        TotalValueImportedPage.nextPage(FinalCheckMode, answers) mustBe
          controllers.routes.CheckAndSubmitController.onPageLoad()
      }

      "go to the CheckAndSubmit page when the answer has not changed" in {
        val answers = emptyUserAnswers.withPage(TotalValueImportedPage, 1234.56)
        TotalValueImportedPage.nextPage(FinalCheckMode, answers, hasAnswerChanged = false) mustBe
          controllers.routes.CheckAndSubmitController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        TotalValueImportedPage.nextPage(FinalCheckMode, answers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }
  }
}
