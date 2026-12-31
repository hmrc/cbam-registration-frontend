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

import controllers.contactDetails.routes
import models.{CheckMode, FinalCheckMode, NormalMode, UserAnswers}
import pages.QuestionPage
import play.api.libs.json.JsPath
import play.api.mvc.Call

case object EmailAddressPage extends QuestionPage[String] {

  override def path: JsPath = JsPath \ toString

  override def toString: String = "emailAddress"

  override protected def normalModeNextPage(userAnswers: UserAnswers): Call =
    userAnswers.get(EmailAddressPage) match {
      case Some(_) => routes.EmailVerificationHandoffController.onPageLoad(NormalMode)
      case _       => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def checkModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    (userAnswers.get(EmailAddressPage), userAnswers.get(EmailVerifiedPage)) match {
      case (Some(_), Some(true)) => routes.CheckContactDetailsController.onPageLoad()
      case (Some(_), _)          => routes.EmailVerificationHandoffController.onPageLoad(CheckMode)
      case _                     => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def finalCheckModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    (userAnswers.get(EmailAddressPage), userAnswers.get(EmailVerifiedPage)) match {
      case (Some(_), Some(true)) => controllers.routes.CheckAndSubmitController.onPageLoad()
      case (Some(_), _)          => routes.EmailVerificationHandoffController.onPageLoad(FinalCheckMode)
      case _                     => controllers.routes.JourneyRecoveryController.onPageLoad()
    }
}
