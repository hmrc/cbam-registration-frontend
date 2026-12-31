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

package controllers.contactDetails

import base.SpecBase
import config.FrontendAppConfig
import connectors.EmailVerificationConnector
import models.errors.ApiError.{InternalServerError, UnauthorisedError}
import models.{CheckMode, FinalCheckMode, NormalMode}
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import pages.contactDetails.*
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import types.ResultT
import utils.contactDetails.StartEmailVerificationJourneyHelper

import scala.concurrent.Future

class EmailVerificationHandoffControllerSpec extends SpecBase {

  val mockEmailVerificationConnector: EmailVerificationConnector = mock[EmailVerificationConnector]
  val mockHelper: StartEmailVerificationJourneyHelper            = mock[StartEmailVerificationJourneyHelper]
  val mockConfig: FrontendAppConfig                              = mock[FrontendAppConfig]

  lazy val emailVerificationHandoffRoute: String = routes.EmailVerificationHandoffController.onPageLoad(NormalMode).url

  private val userAnswers = emptyUserAnswers.withPage(EmailAddressPage, testEmail)

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockEmailVerificationConnector, mockHelper, mockConfig)
  }

  "EmailVerificationHandoff Controller" must {

    "redirect to ContactByPhoneController and save EmailVerifiedPage if the email address is already verified in normal mode" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponse))
      when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.ContactByPhoneController.onPageLoad(NormalMode).url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(0)).startEmailVerification(any())(any())
        verify(mockHelper, times(0)).createRequest(any(), any(), any())(any())
        verify(mockUserAnswersConnector, times(1)).set(eqTo(userAnswers.withPage(EmailVerifiedPage, true)))(any())
      }
    }

    "redirect to Check Your Answers and save EmailVerifiedPage if the email address is already verified in check mode" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponse))
      when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, routes.EmailVerificationHandoffController.onPageLoad(CheckMode).url)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(0)).startEmailVerification(any())(any())
        verify(mockHelper, times(0)).createRequest(any(), any(), any())(any())
        verify(mockUserAnswersConnector, times(1)).set(eqTo(userAnswers.withPage(EmailVerifiedPage, true)))(any())
      }
    }

    "redirect to CheckAndSubmit and save EmailVerifiedPage if the email address is already verified in final check mode" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponse))
      when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, routes.EmailVerificationHandoffController.onPageLoad(FinalCheckMode).url)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.CheckAndSubmitController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(0)).startEmailVerification(any())(any())
        verify(mockHelper, times(0)).createRequest(any(), any(), any())(any())
        verify(mockUserAnswersConnector, times(1)).set(eqTo(userAnswers.withPage(EmailVerifiedPage, true)))(any())
      }
    }

    "redirect to EmailRequestLimit if the email address is locked" in {
      val userAnswers = emptyUserAnswers.withPage(EmailAddressPage, testEmail2)

      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponse))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.EmailRequestLimitController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(0)).startEmailVerification(any())(any())
        verify(mockHelper, times(0)).createRequest(any(), any(), any())(any())
        verify(mockUserAnswersConnector, times(0)).set(any())(any())
      }
    }

    "redirect to the email verification redirectUri when the journey is started successfully" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponseAllUnverified))
      when(mockEmailVerificationConnector.startEmailVerification(any())(any()))
        .thenReturn(ResultT.fromValue(testEmailVerificationRedirectUri))
      when(mockHelper.createRequest(any(), any(), any())(any())).thenReturn(testEmailVerificationRequest)
      when(mockConfig.emailVerificationFrontendHost).thenReturn("http://localhost:9890")

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual s"http://localhost:9890${testEmailVerificationRedirectUri.redirectUri}"

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(1)).startEmailVerification(
          eqTo(testEmailVerificationRequest)
        )(any())
        verify(mockHelper, times(1)).createRequest(eqTo(testCredId), eqTo(testEmail), eqTo(NormalMode))(any())
        verify(mockUserAnswersConnector, times(0)).set(any())(any())
      }
    }

    "redirect to EmailRequestLimit if starting the email verification journey returns UnauthorisedError" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponseAllUnverified))
      when(mockEmailVerificationConnector.startEmailVerification(any())(any()))
        .thenReturn(ResultT.fromError(UnauthorisedError))
      when(mockHelper.createRequest(any(), any(), any())(any())).thenReturn(testEmailVerificationRequest)

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.EmailRequestLimitController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(1)).startEmailVerification(
          eqTo(testEmailVerificationRequest)
        )(any())
        verify(mockHelper, times(1)).createRequest(eqTo(testCredId), eqTo(testEmail), eqTo(NormalMode))(any())
        verify(mockUserAnswersConnector, times(0)).set(any())(any())
      }
    }

    "redirect to Journey Recovery if there is an error getting current verification statuses" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromError(InternalServerError))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(0)).startEmailVerification(any())(any())
        verify(mockHelper, times(0)).createRequest(any(), any(), any())(any())
        verify(mockUserAnswersConnector, times(0)).set(any())(any())
      }
    }

    "redirect to Journey Recovery if there is an error starting the email verification journey" in {
      when(mockEmailVerificationConnector.getEmailVerificationStatus(any())(any()))
        .thenReturn(ResultT.fromValue(emailVerificationStatusResponseAllUnverified))
      when(mockEmailVerificationConnector.startEmailVerification(any())(any()))
        .thenReturn(ResultT.fromError(InternalServerError))
      when(mockHelper.createRequest(any(), any(), any())(any())).thenReturn(testEmailVerificationRequest)

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(1)).getEmailVerificationStatus(eqTo(testCredId))(any())
        verify(mockEmailVerificationConnector, times(1)).startEmailVerification(
          eqTo(testEmailVerificationRequest)
        )(any())
        verify(mockHelper, times(1)).createRequest(eqTo(testCredId), eqTo(testEmail), eqTo(NormalMode))(any())
        verify(mockUserAnswersConnector, times(0)).set(any())(any())
      }
    }

    "redirect to Journey Recovery if user answers does not contain an email address" in {
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(
          bind[EmailVerificationConnector].toInstance(mockEmailVerificationConnector),
          bind[StartEmailVerificationJourneyHelper].toInstance(mockHelper),
          bind[FrontendAppConfig].toInstance(mockConfig)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockEmailVerificationConnector, times(0)).getEmailVerificationStatus(any())(any())
        verify(mockEmailVerificationConnector, times(0)).startEmailVerification(any())(any())
        verify(mockHelper, times(0)).createRequest(any(), any(), any())(any())
        verify(mockUserAnswersConnector, times(0)).set(any())(any())
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {
      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, emailVerificationHandoffRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
