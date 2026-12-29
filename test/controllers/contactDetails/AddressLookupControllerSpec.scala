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
import connectors.AddressLookupConnector
import models.{CheckMode, FinalCheckMode, NormalMode}
import models.errors.ApiError.InternalServerError
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import pages.contactDetails.*
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import types.ResultT
import utils.contactDetails.StartAddressLookupJourneyHelper

import scala.concurrent.Future

class AddressLookupControllerSpec extends SpecBase {

  val mockAddressLookupConnector: AddressLookupConnector = mock[AddressLookupConnector]
  val mockHelper: StartAddressLookupJourneyHelper        = mock[StartAddressLookupJourneyHelper]

  lazy val addressLookupInitialiseRoute: String = routes.AddressLookupController.initialise(NormalMode).url
  lazy val addressLookupReturnRoute: String     =
    routes.AddressLookupController.getAddress(id = testJourneyId, NormalMode).url

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockAddressLookupConnector, mockHelper)
  }

  "AddressLookup Controller" when {

    ".initialise" must {

      "redirect to the address lookup redirect url when the journey is started successfully" in {
        when(mockHelper.createRequest(any())(any())).thenReturn(testAddressLookupRequest)
        when(mockAddressLookupConnector.initialiseJourney(any())(any()))
          .thenReturn(ResultT.fromValue(testAddressLookupRedirectUrl))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AddressLookupConnector].toInstance(mockAddressLookupConnector),
            bind[StartAddressLookupJourneyHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, addressLookupInitialiseRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual testAddressLookupRedirectUrl

          verify(mockHelper, times(1)).createRequest(eqTo(NormalMode))(any())
          verify(mockAddressLookupConnector, times(1)).initialiseJourney(eqTo(testAddressLookupRequest))(any())
        }
      }

      "redirect to Journey Recovery if there is an error starting the address lookup journey" in {
        when(mockHelper.createRequest(any())(any())).thenReturn(testAddressLookupRequest)
        when(mockAddressLookupConnector.initialiseJourney(any())(any()))
          .thenReturn(ResultT.fromError(InternalServerError))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AddressLookupConnector].toInstance(mockAddressLookupConnector),
            bind[StartAddressLookupJourneyHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, addressLookupInitialiseRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockHelper, times(1)).createRequest(eqTo(NormalMode))(any())
          verify(mockAddressLookupConnector, times(1)).initialiseJourney(eqTo(testAddressLookupRequest))(any())
        }
      }

      "redirect to Journey Recovery if no existing data is found" in {
        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(GET, addressLookupInitialiseRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }

    ".getAddress" must {

      "redirect to Check Your Answers and save the confirmed address when the address is retrieved successfully in normal mode" in {
        when(mockAddressLookupConnector.getAddress(any())(any()))
          .thenReturn(ResultT.fromValue(testAddressLookupResponse))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AddressLookupConnector].toInstance(mockAddressLookupConnector)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, addressLookupReturnRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url

          verify(mockAddressLookupConnector, times(1)).getAddress(eqTo(testJourneyId))(any())
          verify(mockUserAnswersConnector, times(1)).set(
            eqTo(emptyUserAnswers.withPage(AddressPage, testAddress))
          )(any())
        }
      }

      "redirect to Check Your Answers and save the confirmed address when the address is retrieved successfully in check mode" in {
        when(mockAddressLookupConnector.getAddress(any())(any()))
          .thenReturn(ResultT.fromValue(testAddressLookupResponse))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AddressLookupConnector].toInstance(mockAddressLookupConnector)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, routes.AddressLookupController.getAddress(id = testJourneyId, CheckMode).url)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url

          verify(mockAddressLookupConnector, times(1)).getAddress(eqTo(testJourneyId))(any())
          verify(mockUserAnswersConnector, times(1)).set(
            eqTo(emptyUserAnswers.withPage(AddressPage, testAddress))
          )(any())
        }
      }

      "redirect to CheckAndSubmit and save the confirmed address when the address is retrieved successfully in final check mode" in {
        when(mockAddressLookupConnector.getAddress(any())(any()))
          .thenReturn(ResultT.fromValue(testAddressLookupResponse))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AddressLookupConnector].toInstance(mockAddressLookupConnector)
          )
          .build()

        running(application) {
          val request =
            FakeRequest(GET, routes.AddressLookupController.getAddress(id = testJourneyId, FinalCheckMode).url)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.CheckAndSubmitController.onPageLoad().url

          verify(mockAddressLookupConnector, times(1)).getAddress(eqTo(testJourneyId))(any())
          verify(mockUserAnswersConnector, times(1)).set(
            eqTo(emptyUserAnswers.withPage(AddressPage, testAddress))
          )(any())
        }
      }

      "redirect to Journey Recovery if there is an error getting the confirmed address" in {
        when(mockAddressLookupConnector.getAddress(any())(any()))
          .thenReturn(ResultT.fromError(InternalServerError))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[AddressLookupConnector].toInstance(mockAddressLookupConnector)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, addressLookupReturnRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockAddressLookupConnector, times(1)).getAddress(eqTo(testJourneyId))(any())
          verify(mockUserAnswersConnector, times(0)).set(any())(any())
        }
      }

      "redirect to Journey Recovery if no existing data is found" in {
        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(GET, addressLookupReturnRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }
  }
}
