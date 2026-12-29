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
import models.addressLookup.{AddressLookupRequest, JourneyLabels, TimeoutConfig}
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.*
import play.api.i18n.MessagesApi
import play.api.mvc.RequestHeader
import play.api.test.FakeRequest

class StartAddressLookupJourneyHelperSpec extends SpecBase {

  implicit val mockMessagesApi: MessagesApi = mock[MessagesApi]
  implicit val requestHeader: RequestHeader = FakeRequest()

  val mockConfig: FrontendAppConfig = mock[FrontendAppConfig]

  val helper: StartAddressLookupJourneyHelper = new StartAddressLookupJourneyHelper(mockConfig)

  ".createRequest" must {
    when(mockConfig.host).thenReturn("http://localhost:11010")
    when(mockConfig.addressLookupContinueUrl(NormalMode)).thenReturn("/test-continue-url")
    when(mockConfig.addressLookupContinueUrl(CheckMode)).thenReturn("/test-continue-url-check")
    when(mockConfig.addressLookupContinueUrl(FinalCheckMode)).thenReturn("/test-continue-url-final-check")
    when(mockConfig.loginContinueUrl).thenReturn("/test-service-href")
    when(mockConfig.accessibilityStatementUrl).thenReturn("/test-accessibility-url")
    when(mockConfig.feedbackUrl(any())).thenReturn("/test-feedback-url")

    when(mockMessagesApi(eqTo("service.name"), any())(any())).thenReturn("service.name")
    when(mockMessagesApi(eqTo("site.continue"), any())(any())).thenReturn("site.continue")
    when(mockMessagesApi(eqTo("address.countryPicker.title"), any())(any())).thenReturn("address.countryPicker.title")
    when(mockMessagesApi(eqTo("address.countryPicker.heading"), any())(any()))
      .thenReturn("address.countryPicker.heading")
    when(mockMessagesApi(eqTo("address.find.title"), any())(any())).thenReturn("address.find.title")
    when(mockMessagesApi(eqTo("address.find.heading"), any())(any())).thenReturn("address.find.heading")
    when(mockMessagesApi(eqTo("address.choose.title"), any())(any())).thenReturn("address.choose.title")
    when(mockMessagesApi(eqTo("address.choose.heading"), any())(any())).thenReturn("address.choose.heading")
    when(mockMessagesApi(eqTo("address.edit.title"), any())(any())).thenReturn("address.edit.title")
    when(mockMessagesApi(eqTo("address.edit.heading"), any())(any())).thenReturn("address.edit.heading")
    when(mockMessagesApi(eqTo("address.edit.postcode.international"), any())(any()))
      .thenReturn("address.edit.postcode.international")
    when(mockMessagesApi(eqTo("address.review.title"), any())(any())).thenReturn("address.review.title")
    when(mockMessagesApi(eqTo("address.review.heading"), any())(any())).thenReturn("address.review.heading")
    when(mockMessagesApi(eqTo("address.phaseBanner.text"), any())(any())).thenReturn("address.phaseBanner.text")
    when(mockMessagesApi(eqTo("address.phaseBanner.linkText"), any())(any())).thenReturn("address.phaseBanner.linkText")

    "create the AddressLookupRequest in normal mode" in {
      val result = helper.createRequest(NormalMode)

      result mustBe AddressLookupRequest(
        version = 2,
        options = testJourneyOptions.copy(
          signOutHref = s"http://localhost:11010${controllers.auth.routes.AuthController.signOut().url}",
          timeoutConfig = TimeoutConfig(
            timeoutAmount = 900,
            timeoutUrl = s"http://localhost:11010${controllers.auth.routes.AuthController.signOutNoSurvey().url}"
          )
        ),
        labels = JourneyLabels(
          en = testLanguageLabels,
          cy = testLanguageLabels
        )
      )
    }

    "create the AddressLookupRequest in check mode" in {
      val result = helper.createRequest(CheckMode)

      result mustBe AddressLookupRequest(
        version = 2,
        options = testJourneyOptions.copy(
          continueUrl = "/test-continue-url-check",
          signOutHref = s"http://localhost:11010${controllers.auth.routes.AuthController.signOut().url}",
          timeoutConfig = TimeoutConfig(
            timeoutAmount = 900,
            timeoutUrl = s"http://localhost:11010${controllers.auth.routes.AuthController.signOutNoSurvey().url}"
          )
        ),
        labels = JourneyLabels(
          en = testLanguageLabels,
          cy = testLanguageLabels
        )
      )
    }

    "create the AddressLookupRequest in final check mode" in {
      val result = helper.createRequest(FinalCheckMode)

      result mustBe AddressLookupRequest(
        version = 2,
        options = testJourneyOptions.copy(
          continueUrl = "/test-continue-url-final-check",
          signOutHref = s"http://localhost:11010${controllers.auth.routes.AuthController.signOut().url}",
          timeoutConfig = TimeoutConfig(
            timeoutAmount = 900,
            timeoutUrl = s"http://localhost:11010${controllers.auth.routes.AuthController.signOutNoSurvey().url}"
          )
        ),
        labels = JourneyLabels(
          en = testLanguageLabels,
          cy = testLanguageLabels
        )
      )
    }
  }
}
