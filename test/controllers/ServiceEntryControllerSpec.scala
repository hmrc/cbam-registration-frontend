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

package controllers

import base.SpecBase
import connectors.RegistrationDetailsConnector
import models.errors.ApiError.{InternalServerError, NotFoundError}
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import types.ResultT

import scala.concurrent.Future

class ServiceEntryControllerSpec extends SpecBase {

  lazy val serviceEntryRoute: String                        = routes.ServiceEntryController.onPageLoad().url
  val mockRegDetailsConnector: RegistrationDetailsConnector = mock[RegistrationDetailsConnector]

  override def beforeEach(): Unit = {
    reset(mockRegDetailsConnector)
    super.beforeEach()
  }

  "ServiceEntry Controller" when {

    "there is a CBAM EORI in the request" should {

      "create user answers and redirect when user answers do not exist" in {
        when(mockUserAnswersConnector.create(any())(any())) thenReturn Future.successful(true)
        when(mockRegDetailsConnector.getRegistrationDetails(eqTo(testEori))(any()))
          .thenReturn(ResultT.fromError(NotFoundError))

        val application = applicationBuilder(userAnswers = None)
          .overrides(bind[RegistrationDetailsConnector].toInstance(mockRegDetailsConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, serviceEntryRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual
            controllers.liability.routes.LiabilityIntroductionController.onPageLoad().url

          verify(mockRegDetailsConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
          verify(mockUserAnswersConnector, times(1)).create(eqTo(testCredId))(any())
        }
      }

      "redirect without creating new user answers when user answers exist" in {
        when(mockRegDetailsConnector.getRegistrationDetails(eqTo(testEori))(any()))
          .thenReturn(ResultT.fromError(NotFoundError))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(bind[RegistrationDetailsConnector].toInstance(mockRegDetailsConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, serviceEntryRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual
            controllers.liability.routes.LiabilityIntroductionController.onPageLoad().url

          verify(mockRegDetailsConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
          verify(mockUserAnswersConnector, times(0)).create(any())(any())
        }
      }

      "redirect to AlreadyRegistered page when the user is already registered for CBAM" in {
        when(mockRegDetailsConnector.getRegistrationDetails(eqTo(testEori))(any()))
          .thenReturn(ResultT.fromValue(testRegistrationDetails))

        val application = applicationBuilder(userAnswers = None)
          .overrides(bind[RegistrationDetailsConnector].toInstance(mockRegDetailsConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, serviceEntryRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.AlreadyRegisteredController.onPageLoad().url

          verify(mockRegDetailsConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
          verify(mockUserAnswersConnector, times(0)).create(any())(any())
        }
      }

      "redirect to JourneyRecovery page when the user has a CBAM enrolment but registration status cannot be determined" in {
        when(mockRegDetailsConnector.getRegistrationDetails(eqTo(testEori))(any()))
          .thenReturn(ResultT.fromError(InternalServerError))

        val application = applicationBuilder(userAnswers = None)
          .overrides(bind[RegistrationDetailsConnector].toInstance(mockRegDetailsConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, serviceEntryRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.JourneyRecoveryController.onPageLoad().url

          verify(mockRegDetailsConnector, times(1)).getRegistrationDetails(eqTo(testEori))(any())
          verify(mockUserAnswersConnector, times(0)).create(any())(any())
        }
      }
    }

    "there is no CBAM EORI in the request" should {

      "create user answers and redirect when user answers do not exist" in {
        when(mockUserAnswersConnector.create(any())(any())) thenReturn Future.successful(true)

        val application = applicationBuilder(userAnswers = None, cbamEori = None)
          .overrides(bind[RegistrationDetailsConnector].toInstance(mockRegDetailsConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, serviceEntryRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual
            controllers.liability.routes.LiabilityIntroductionController.onPageLoad().url

          verify(mockRegDetailsConnector, times(0)).getRegistrationDetails(eqTo(testEori))(any())
          verify(mockUserAnswersConnector, times(1)).create(eqTo(testCredId))(any())
        }
      }

      "redirect without creating new user answers when user answers exist" in {
        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cbamEori = None)
          .overrides(bind[RegistrationDetailsConnector].toInstance(mockRegDetailsConnector))
          .build()

        running(application) {
          val request = FakeRequest(GET, serviceEntryRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual
            controllers.liability.routes.LiabilityIntroductionController.onPageLoad().url

          verify(mockRegDetailsConnector, times(0)).getRegistrationDetails(eqTo(testEori))(any())
          verify(mockUserAnswersConnector, times(0)).create(any())(any())
        }
      }
    }
  }
}
