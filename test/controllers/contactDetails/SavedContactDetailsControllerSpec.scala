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
import connectors.CdsSubscriptionConnector
import forms.contactDetails.SavedContactDetailsFormProvider
import models.NormalMode
import models.errors.ApiError.InternalServerError
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import pages.contactDetails.*
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import services.CountryService
import types.ResultT
import utils.contactDetails.SavedContactDetailsHelper
import views.html.contactDetails.SavedContactDetailsView

import scala.concurrent.Future

class SavedContactDetailsControllerSpec extends SpecBase {

  val form = new SavedContactDetailsFormProvider()()

  val mockCdsSubscriptionConnector: CdsSubscriptionConnector = mock[CdsSubscriptionConnector]
  val mockCountryService: CountryService                     = mock[CountryService]
  val mockHelper: SavedContactDetailsHelper                  = mock[SavedContactDetailsHelper]

  lazy val savedContactDetailsRoute: String = routes.SavedContactDetailsController.onPageLoad().url

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockCdsSubscriptionConnector, mockCountryService, mockHelper)
  }

  "SavedContactDetails Controller" when {

    "onPageLoad" must {

      "return OK and the correct view for a GET" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromValue(testCdsResponse))
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockHelper.getSummaryList(any(), any(), any())(any())).thenReturn(testSummaryListNoActions)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, savedContactDetailsRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[SavedContactDetailsView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(form, testSummaryListNoActions)(
            request,
            messages(application)
          ).toString

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(1)).getSummaryList(eqTo(testEmail), eqTo(Some(testPhone)), eqTo(testAddress))(any())
        }
      }

      "populate the view correctly on a GET when the question has previously been answered" in {
        val userAnswers = emptyUserAnswers.withPage(SavedContactDetailsPage, true)

        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromValue(testCdsResponse))
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockHelper.getSummaryList(any(), any(), any())(any())).thenReturn(testSummaryListNoActions)

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, savedContactDetailsRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[SavedContactDetailsView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(form.fill(true), testSummaryListNoActions)(
            request,
            messages(application)
          ).toString

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(1)).getSummaryList(eqTo(testEmail), eqTo(Some(testPhone)), eqTo(testAddress))(any())
        }
      }

      "redirect to Journey Recovery if there is an error retrieving contact details" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromError(InternalServerError))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, savedContactDetailsRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(0)).getCountryName(any())
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
        }
      }

      "redirect to Journey Recovery if the country name cannot be found" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(
            ResultT.fromValue(
              testCdsResponse.copy(contactInformation = testContactInformation.copy(countryCode = "XX"))
            )
          )
        when(mockCountryService.getCountryName(any())).thenReturn(None)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, savedContactDetailsRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("XX"))
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
        }
      }

      "redirect to Journey Recovery for a GET if no existing data is found" in {
        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(GET, savedContactDetailsRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }

    "onSubmit" must {

      "return a Bad Request and errors when invalid data is submitted" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromValue(testCdsResponse))
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockHelper.getSummaryList(any(), any(), any())(any())).thenReturn(testSummaryListNoActions)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute).withFormUrlEncodedBody(("value", ""))

          val boundForm = form.bind(Map("value" -> ""))

          val view = application.injector.instanceOf[SavedContactDetailsView]

          val result = route(application, request).value

          status(result)          mustEqual BAD_REQUEST
          contentAsString(result) mustEqual view(boundForm, testSummaryListNoActions)(
            request,
            messages(application)
          ).toString

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(1)).getSummaryList(eqTo(testEmail), eqTo(Some(testPhone)), eqTo(testAddress))(any())
          verify(mockUserAnswersConnector, times(0)).set(any())(any())
        }
      }

      "save the contact details and redirect to CYA when the answer is Yes and phone number is present" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromValue(testCdsResponse))
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val userAnswersWithContactDetails = emptyUserAnswers
          .withPage(SavedContactDetailsPage, true)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)
          .withPage(PhoneNumberPage, testPhone)
          .withPage(AddressPage, testAddress)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute).withFormUrlEncodedBody(("value", "true"))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
          verify(mockUserAnswersConnector, times(1)).set(eqTo(userAnswersWithContactDetails))(any())
        }
      }

      "save the contact details and redirect to CYA when the answer is Yes and phone number is absent" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(
            ResultT.fromValue(
              testCdsResponse.copy(contactInformation = testContactInformation.copy(telephoneNumber = None))
            )
          )
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val userAnswersWithContactDetails = emptyUserAnswers
          .withPage(SavedContactDetailsPage, true)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, false)
          .withPage(AddressPage, testAddress)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute).withFormUrlEncodedBody(("value", "true"))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
          verify(mockUserAnswersConnector, times(1)).set(eqTo(userAnswersWithContactDetails))(any())
        }
      }

      "clear contact details and redirect to the next page when the answer changes from Yes to No" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromValue(testCdsResponse))
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val userAnswersWithContactDetails = emptyUserAnswers
          .withPage(SavedContactDetailsPage, true)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)
          .withPage(PhoneNumberPage, testPhone)
          .withPage(AddressPage, testAddress)

        val application = applicationBuilder(userAnswers = Some(userAnswersWithContactDetails))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute).withFormUrlEncodedBody(("value", "false"))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.EmailAddressController.onPageLoad(NormalMode).url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
          verify(mockUserAnswersConnector, times(1)).set(
            eqTo(emptyUserAnswers.withPage(SavedContactDetailsPage, false))
          )(any())
        }
      }

      "redirect to the next page without clearing answers when the answer is No but hasn't changed from Yes" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromValue(testCdsResponse))
        when(mockCountryService.getCountryName(any())).thenReturn(Some("United Kingdom"))
        when(mockUserAnswersConnector.set(any())(any())).thenReturn(Future.successful(true))

        val userAnswersWithContactDetails = emptyUserAnswers
          .withPage(SavedContactDetailsPage, false)
          .withPage(EmailAddressPage, testEmail)

        val application = applicationBuilder(userAnswers = Some(userAnswersWithContactDetails))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute).withFormUrlEncodedBody(("value", "false"))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.EmailAddressController.onPageLoad(NormalMode).url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("GB"))
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
          verify(mockUserAnswersConnector, times(1)).set(eqTo(userAnswersWithContactDetails))(any())
        }
      }

      "redirect to Journey Recovery if there is an error retrieving contact details" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(ResultT.fromError(InternalServerError))

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(0)).getCountryName(any())
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
          verify(mockUserAnswersConnector, times(0)).set(any())(any())
        }
      }

      "redirect to Journey Recovery if the country name cannot be found" in {
        when(mockCdsSubscriptionConnector.getOrganisationContactDetails(any())(any()))
          .thenReturn(
            ResultT.fromValue(
              testCdsResponse.copy(contactInformation = testContactInformation.copy(countryCode = "XX"))
            )
          )
        when(mockCountryService.getCountryName(any())).thenReturn(None)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[CdsSubscriptionConnector].toInstance(mockCdsSubscriptionConnector),
            bind[CountryService].toInstance(mockCountryService),
            bind[SavedContactDetailsHelper].toInstance(mockHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(POST, savedContactDetailsRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockCdsSubscriptionConnector, times(1)).getOrganisationContactDetails(eqTo(testEori))(any())
          verify(mockCountryService, times(1)).getCountryName(eqTo("XX"))
          verify(mockHelper, times(0)).getSummaryList(any(), any(), any())(any())
          verify(mockUserAnswersConnector, times(0)).set(any())(any())
        }
      }

      "redirect to Journey Recovery for a POST if no existing data is found" in {
        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request =
            FakeRequest(POST, savedContactDetailsRoute)
              .withFormUrlEncodedBody(("value", "true"))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }
  }
}
