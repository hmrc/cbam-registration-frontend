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

import models.UserAnswers
import pages.QuestionPage
import play.api.libs.json.JsPath
import play.api.mvc.Call

case object EmailAddressPage extends QuestionPage[String] {

  override def path: JsPath = JsPath \ toString

  override def toString: String = "emailAddress"

  // TODO: Replace with the page to go to next in NormalMode
  override protected def normalModeNextPage(userAnswers: UserAnswers): Call =
    userAnswers.get(EmailAddressPage) match {
      case Some(_) => Call("GET", "/email-verification-handoff")
      case _       => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  // TODO: Replace with the page to go to next in CheckMode
  override protected def checkModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    (userAnswers.get(EmailAddressPage), userAnswers.get(EmailVerifiedPage)) match {
      case (Some(_), _) if hasAnswerChanged                      =>
        Call("GET", "/email-verification-handoff")
      case (Some(_), Some(isEmailVerified)) if !hasAnswerChanged =>
        if (isEmailVerified) Call("GET", "/cya") else Call("GET", "/email-verification-handoff")
      case (Some(_), None)                                       =>
        Call("GET", "/email-verification-handoff")
      case _                                                     =>
        controllers.routes.JourneyRecoveryController.onPageLoad()
    }
}
