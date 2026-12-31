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

import scala.util.Try

case object ContactByPhonePage extends QuestionPage[Boolean] {

  override def path: JsPath = JsPath \ toString

  override def toString: String = "contactByPhone"

  override def cleanup(value: Option[Boolean], userAnswers: UserAnswers): Try[UserAnswers] =
    if (value.contains(false)) {
      userAnswers.remove(PhoneNumberPage)
    } else {
      super.cleanup(value, userAnswers)
    }

  override protected def normalModeNextPage(userAnswers: UserAnswers): Call =
    userAnswers.get(ContactByPhonePage) match {
      case Some(true)  => routes.PhoneNumberController.onPageLoad(NormalMode)
      case Some(false) => routes.AddressLookupController.initialise(NormalMode)
      case None        => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def checkModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    if (hasAnswerChanged) {
      userAnswers.get(ContactByPhonePage) match {
        case Some(true)  => routes.PhoneNumberController.onPageLoad(CheckMode)
        case Some(false) => routes.CheckContactDetailsController.onPageLoad()
        case None        => controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    } else {
      routes.CheckContactDetailsController.onPageLoad()
    }

  override protected def finalCheckModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    if (hasAnswerChanged) {
      userAnswers.get(ContactByPhonePage) match {
        case Some(true)  => routes.PhoneNumberController.onPageLoad(FinalCheckMode)
        case Some(false) => controllers.routes.CheckAndSubmitController.onPageLoad()
        case None        => controllers.routes.JourneyRecoveryController.onPageLoad()
      }
    } else {
      controllers.routes.CheckAndSubmitController.onPageLoad()
    }
}
