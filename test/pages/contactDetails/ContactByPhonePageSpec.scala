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
import play.api.mvc.Call

class ContactByPhonePageSpec extends SpecBase {

  "ContactByPhonePage" when {

    "in Normal mode" must {

      "go to the phone number page when the answer is yes" in {
        val answers = emptyUserAnswers.withPage(ContactByPhonePage, true)
        ContactByPhonePage.nextPage(NormalMode, answers) mustBe routes.PhoneNumberController.onPageLoad(NormalMode)
      }

      "go to the address lookup handoff controller when the answer is no" in {
        val answers = emptyUserAnswers.withPage(ContactByPhonePage, false)
        ContactByPhonePage.nextPage(NormalMode, answers) mustBe routes.AddressLookupController.initialise(NormalMode)
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        ContactByPhonePage.nextPage(NormalMode, answers) mustBe controllers.routes.JourneyRecoveryController
          .onPageLoad()
      }
    }

    "in Check mode" when {

      "the answer has not changed" must {
        "go to the CYA page" in {
          val answers = emptyUserAnswers.withPage(ContactByPhonePage, true)
          ContactByPhonePage.nextPage(CheckMode, answers, hasAnswerChanged = false) mustBe
            routes.CheckContactDetailsController.onPageLoad()
        }
      }

      "the answer has changed" must {
        "go to the phone number page when the answer is yes" in {
          val answers = emptyUserAnswers.withPage(ContactByPhonePage, true)
          ContactByPhonePage.nextPage(CheckMode, answers) mustBe routes.PhoneNumberController.onPageLoad(CheckMode)
        }

        "go to the CYA page when the answer is no" in {
          val answers = emptyUserAnswers.withPage(ContactByPhonePage, false)
          ContactByPhonePage.nextPage(CheckMode, answers) mustBe routes.CheckContactDetailsController.onPageLoad()
        }

        "go to journey recovery when there is no answer in the user answers" in {
          val answers = emptyUserAnswers
          ContactByPhonePage.nextPage(CheckMode, answers) mustBe controllers.routes.JourneyRecoveryController
            .onPageLoad()
        }
      }
    }

    "in Final Check mode" when {

      "the answer has not changed" must {
        "go to the CheckAndSubmit page" in {
          val answers = emptyUserAnswers.withPage(ContactByPhonePage, true)
          ContactByPhonePage.nextPage(FinalCheckMode, answers, hasAnswerChanged = false) mustBe
            controllers.routes.CheckAndSubmitController.onPageLoad()
        }
      }

      "the answer has changed" must {
        "go to the phone number page when the answer is yes" in {
          val answers = emptyUserAnswers.withPage(ContactByPhonePage, true)
          ContactByPhonePage.nextPage(FinalCheckMode, answers) mustBe
            routes.PhoneNumberController.onPageLoad(FinalCheckMode)
        }

        "go to the CheckAndSubmit page when the answer is no" in {
          val answers = emptyUserAnswers.withPage(ContactByPhonePage, false)
          ContactByPhonePage.nextPage(FinalCheckMode, answers) mustBe
            controllers.routes.CheckAndSubmitController.onPageLoad()
        }

        "go to journey recovery when there is no answer in the user answers" in {
          val answers = emptyUserAnswers
          ContactByPhonePage.nextPage(FinalCheckMode, answers) mustBe
            controllers.routes.JourneyRecoveryController.onPageLoad()
        }
      }
    }
  }
}
