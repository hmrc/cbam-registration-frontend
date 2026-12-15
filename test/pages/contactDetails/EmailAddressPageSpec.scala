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
import controllers.routes
import models.*
import play.api.mvc.Call

class EmailAddressPageSpec extends SpecBase {

  "EmailAddressPage" when {

    "in Normal mode" must {

      "go to the email verification handoff page when an answer has been provided" in {
        val answers = emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress)
        EmailAddressPage.nextPage(NormalMode, answers) mustBe
          controllers.contactDetails.routes.EmailVerificationHandoffController.onPageLoad(NormalMode)
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        EmailAddressPage.nextPage(NormalMode, answers) mustBe routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Check mode" must {

      "go to the email verification handoff page when the answer has changed" in {
        val answers = emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress)
        EmailAddressPage.nextPage(CheckMode, answers, hasAnswerChanged = true) mustBe
          controllers.contactDetails.routes.EmailVerificationHandoffController.onPageLoad(CheckMode)
      }

      "go to the email verification handoff page when the answer has changed, regardless of verification status" in {
        Seq(true, false).foreach { verified =>
          val answers = emptyUserAnswers
            .withPage(EmailAddressPage, testEmailAddress)
            .withPage(EmailVerifiedPage, verified)
          EmailAddressPage.nextPage(CheckMode, answers, hasAnswerChanged = true) mustBe
            controllers.contactDetails.routes.EmailVerificationHandoffController.onPageLoad(CheckMode)
        }
      }

      "go to the CYA page when the answer has not changed and the email address is verified" in {
        val answers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, true)
        EmailAddressPage.nextPage(CheckMode, answers, hasAnswerChanged = false) mustBe Call("GET", "/cya")
      }

      "go to the email verification handoff page when the answer has not changed and the email address is not verified" in {
        val answers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, false)
        EmailAddressPage.nextPage(CheckMode, answers, hasAnswerChanged = false) mustBe
          controllers.contactDetails.routes.EmailVerificationHandoffController.onPageLoad(CheckMode)
      }

      "go to the email verification handoff page when the answer has not changed and there is no verification status" in {
        val answers = emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress)
        EmailAddressPage.nextPage(CheckMode, answers, hasAnswerChanged = false) mustBe
          controllers.contactDetails.routes.EmailVerificationHandoffController.onPageLoad(CheckMode)
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        EmailAddressPage.nextPage(CheckMode, answers) mustBe routes.JourneyRecoveryController.onPageLoad()
      }
    }
  }
}
