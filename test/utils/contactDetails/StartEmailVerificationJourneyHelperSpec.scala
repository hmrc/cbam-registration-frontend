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

package utils.contactDetails

import base.SpecBase
import config.FrontendAppConfig
import models.{CheckMode, FinalCheckMode, NormalMode}
import models.emailVerification.EmailModel
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.*
import play.api.i18n.{Lang, Messages, MessagesApi}

class StartEmailVerificationJourneyHelperSpec extends SpecBase {

  implicit val mockMessages: Messages       = mock[Messages]
  implicit val mockMessagesApi: MessagesApi = mock[MessagesApi]

  val mockConfig: FrontendAppConfig = mock[FrontendAppConfig]

  val helper: StartEmailVerificationJourneyHelper = new StartEmailVerificationJourneyHelper(mockConfig)

  ".createRequest" must {
    when(mockConfig.host).thenReturn("http://localhost:11010")
    when(mockConfig.accessibilityStatementUrl).thenReturn("/test-accessibility-url")
    when(mockMessagesApi(eqTo("emailVerification.signature"), any())(any())).thenReturn("test-signature")
    when(mockMessagesApi(eqTo("service.name"), any())(any())).thenReturn("test-service-name")
    when(mockMessages("emailVerification.signature")).thenReturn("test-signature")
    when(mockMessages.lang).thenReturn(Lang("en"))

    "create the request when starting email verification in normal mode" in {
      val expectedBackUrl =
        s"http://localhost:11010${controllers.contactDetails.routes.EmailAddressController.onPageLoad(NormalMode).url}"

      val result = helper.createRequest(testCredId, testEmail, NormalMode)

      result mustBe testEmailVerificationRequest.copy(
        continueUrl =
          s"http://localhost:11010${controllers.contactDetails.routes.EmailVerificationResultController.onPageLoad(NormalMode).url}",
        backUrl = expectedBackUrl,
        email = EmailModel(address = testEmail, enterUrl = expectedBackUrl)
      )
    }

    "create the request when starting email verification in check mode" in {
      val expectedBackUrl =
        s"http://localhost:11010${controllers.contactDetails.routes.EmailAddressController.onPageLoad(CheckMode).url}"

      val result = helper.createRequest(testCredId, testEmail, CheckMode)

      result mustBe testEmailVerificationRequest.copy(
        continueUrl =
          s"http://localhost:11010${controllers.contactDetails.routes.EmailVerificationResultController.onPageLoad(CheckMode).url}",
        backUrl = expectedBackUrl,
        email = EmailModel(address = testEmail, enterUrl = expectedBackUrl)
      )
    }

    "create the request when starting email verification in final check mode" in {
      val expectedBackUrl =
        s"http://localhost:11010${controllers.contactDetails.routes.EmailAddressController.onPageLoad(FinalCheckMode).url}"

      val result = helper.createRequest(testCredId, testEmail, FinalCheckMode)

      result mustBe testEmailVerificationRequest.copy(
        continueUrl =
          s"http://localhost:11010${controllers.contactDetails.routes.EmailVerificationResultController.onPageLoad(FinalCheckMode).url}",
        backUrl = expectedBackUrl,
        email = EmailModel(address = testEmail, enterUrl = expectedBackUrl)
      )
    }
  }
}
