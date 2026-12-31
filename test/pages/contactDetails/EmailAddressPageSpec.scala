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

class EmailAddressPageSpec extends SpecBase {

  "EmailAddressPage" when {

    "in Normal mode" must {

      "go to the email verification handoff controller when an answer has been provided" in {
        val answers = emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress)
        EmailAddressPage.nextPage(NormalMode, answers) mustBe
          routes.EmailVerificationHandoffController.onPageLoad(NormalMode)
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        EmailAddressPage.nextPage(NormalMode, answers) mustBe controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Check mode" must {

      "go to the email verification handoff controller when EmailVerifiedPage does not contain true" in {
        (for {
          answers          <- Seq(
                                emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress),
                                emptyUserAnswers
                                  .withPage(EmailAddressPage, testEmailAddress)
                                  .withPage(EmailVerifiedPage, false)
                              )
          hasAnswerChanged <- Seq(true, false)
        } yield (answers, hasAnswerChanged))
          .foreach { (answers, hasAnswerChanged) =>
            EmailAddressPage.nextPage(CheckMode, answers, hasAnswerChanged) mustBe
              routes.EmailVerificationHandoffController.onPageLoad(CheckMode)
          }
      }

      "go to the CYA page when EmailVerifiedPage contains true" in {
        val answers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, true)
        EmailAddressPage.nextPage(CheckMode, answers) mustBe routes.CheckContactDetailsController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        EmailAddressPage.nextPage(CheckMode, answers) mustBe controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }

    "in Final Check mode" must {

      "go to the email verification handoff controller when EmailVerifiedPage does not contain true" in {
        (for {
          answers          <- Seq(
                                emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress),
                                emptyUserAnswers
                                  .withPage(EmailAddressPage, testEmailAddress)
                                  .withPage(EmailVerifiedPage, false)
                              )
          hasAnswerChanged <- Seq(true, false)
        } yield (answers, hasAnswerChanged))
          .foreach { (answers, hasAnswerChanged) =>
            EmailAddressPage.nextPage(FinalCheckMode, answers, hasAnswerChanged) mustBe
              routes.EmailVerificationHandoffController.onPageLoad(FinalCheckMode)
          }
      }

      "go to the CheckAndSubmit page when EmailVerifiedPage contains true" in {
        val answers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, true)
        EmailAddressPage.nextPage(FinalCheckMode, answers) mustBe
          controllers.routes.CheckAndSubmitController.onPageLoad()
      }

      "go to journey recovery when there is no answer in the user answers" in {
        val answers = emptyUserAnswers
        EmailAddressPage.nextPage(FinalCheckMode, answers) mustBe
          controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    }
  }
}
