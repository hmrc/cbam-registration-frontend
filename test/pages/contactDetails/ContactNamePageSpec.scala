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

package pages.contactDetails

import base.SpecBase
import controllers.contactDetails.routes
import models.*
import pages.contactDetails.ContactNamePage
import play.api.mvc.Call

class ContactNamePageSpec extends SpecBase {

  "ContactNamePage" when {

    "in Normal mode" must {

      "go to the job title page when a name has been provided" in {
        val answers = emptyUserAnswers.withPage(ContactNamePage, testName)
        ContactNamePage.nextPage(NormalMode, answers) mustBe routes.JobTitleController.onPageLoad(NormalMode)
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        ContactNamePage.nextPage(NormalMode, answers) mustBe controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Check mode" must {

      "go to the CYA page when the answer has changed" in {
        val answers = emptyUserAnswers.withPage(ContactNamePage, testName)
        ContactNamePage.nextPage(CheckMode, answers) mustBe routes.CheckContactDetailsController.onPageLoad()
      }

      "go to the CYA page when the answer has not changed" in {
        val answers = emptyUserAnswers.withPage(ContactNamePage, testName)
        ContactNamePage.nextPage(CheckMode, answers, hasAnswerChanged = false) mustBe
          routes.CheckContactDetailsController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        ContactNamePage.nextPage(CheckMode, answers) mustBe controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Final Check mode" must {

      "go to the CheckAndSubmit page when the answer has changed" in {
        val answers = emptyUserAnswers.withPage(ContactNamePage, testName)
        ContactNamePage.nextPage(FinalCheckMode, answers) mustBe
          controllers.routes.CheckAndSubmitController.onPageLoad()
      }

      "go to the CheckAndSubmit page when the answer has not changed" in {
        val answers = emptyUserAnswers.withPage(ContactNamePage, testName)
        ContactNamePage.nextPage(FinalCheckMode, answers, hasAnswerChanged = false) mustBe
          controllers.routes.CheckAndSubmitController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        ContactNamePage.nextPage(FinalCheckMode, answers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }
  }
}
