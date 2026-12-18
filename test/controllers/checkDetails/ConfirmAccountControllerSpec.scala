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

package controllers.checkDetails

import base.SpecBase
import connectors.CdsSubscriptionConnector
import controllers.actions.EoriCheckAction
import forms.ConfirmAccountFormProvider
import models.errors.ApiError.NotFoundError
import models.requests.DataRequest
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.{reset, times, verify, when}
import org.scalatestplus.mockito.MockitoSugar
import pages.ConfirmAccountPage
import play.api.data.Form
import play.api.inject.bind
import play.api.mvc.Result
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import types.ResultT
import views.html.checkDetails.ConfirmAccountView

import scala.concurrent.{ExecutionContext, Future}

class ConfirmAccountControllerSpec extends SpecBase with MockitoSugar {

  lazy val confirmAccountRoute: String = routes.ConfirmAccountController.onPageLoad().url

  val mockCdsConnector: CdsSubscriptionConnector = mock[CdsSubscriptionConnector]

  val formProvider        = new ConfirmAccountFormProvider()
  val form: Form[Boolean] = formProvider()

  val eori = "GB123456789000"

  private def passThroughEoriCheck: EoriCheckAction = new EoriCheckAction {
    override protected def executionContext: ExecutionContext                         = ec
    override protected def filter[A](request: DataRequest[A]): Future[Option[Result]] = Future.successful(None)
  }

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockCdsConnector)
  }

  "ConfirmAccount Controller" must {

    "return OK and the correct view for a GET" in {

      when(mockCdsConnector.getOrganisationContactDetails(any())(any()))
        .thenReturn(ResultT.fromValue(testCdsResponse))
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[ConfirmAccountView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form, testCdsResponse.CDSFullName, eori)(
          request,
          messages(application)
        ).toString

        verify(mockCdsConnector, times(1)).getOrganisationContactDetails(any())(any())
      }
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      when(mockCdsConnector.getOrganisationContactDetails(any())(any()))
        .thenReturn(ResultT.fromValue(testCdsResponse))

      val userAnswers = emptyUserAnswers.withPage(ConfirmAccountPage, true)

      val application = applicationBuilder(userAnswers = Some(userAnswers), cdsEori = Some(eori))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val view = application.injector.instanceOf[ConfirmAccountView]

        val result = route(application, request).value

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(
          form.fill(true),
          testCdsResponse.CDSFullName,
          eori
        )(
          request,
          messages(application)
        ).toString

        verify(mockCdsConnector, times(1)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to the next page when the user answers Yes" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "true"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual Call("GET", "/todo-confirm-account-yes").url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to the correct importer sign in page when the user answers No" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "false"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.CorrectImporterSignInController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "return a Bad Request and errors when no answer is submitted" in {

      when(mockCdsConnector.getOrganisationContactDetails(any())(any()))
        .thenReturn(ResultT.fromValue(testCdsResponse))
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ""))

        val boundForm = form.bind(Map("value" -> ""))

        val view = application.injector.instanceOf[ConfirmAccountView]

        val result = route(application, request).value

        status(result)                  mustEqual BAD_REQUEST
        contentAsString(result)         mustEqual view(boundForm, testCdsResponse.CDSFullName, eori)(
          request,
          messages(application)
        ).toString
        boundForm.errors.map(_.message) mustEqual Seq("confirmAccount.error.required")

        verify(mockCdsConnector, times(1)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to Journey Recovery for a GET if CDS did not return an organisation name" in {

      when(mockCdsConnector.getOrganisationContactDetails(any())(any())).thenReturn(ResultT.fromError(NotFoundError))
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockCdsConnector, times(1)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None)
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "true"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to Journey Recovery for a POST if there was an error in the form and CDS did not return an organisation name" in {

      when(mockCdsConnector.getOrganisationContactDetails(any())(any())).thenReturn(ResultT.fromError(NotFoundError))
      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ""))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockCdsConnector, times(1)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to the no EORI number page when the user has no EORI for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = false)
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NoEORINumberController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to the no EORI number page when the user has no EORI for a POST" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = false)
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "true"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NoEORINumberController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to the subscribe to CDS page when the user has an EORI but no CDS enrolment for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None)
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NeedToSubscribeCDSController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to the subscribe to CDS page when the user has an EORI but no CDS enrolment for a POST" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None)
        .overrides(bind[CdsSubscriptionConnector].toInstance(mockCdsConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "true"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NeedToSubscribeCDSController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to Journey Recovery for a GET if the CDS EORI is missing after the EORI check" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None)
        .overrides(
          bind[EoriCheckAction].toInstance(passThroughEoriCheck),
          bind[CdsSubscriptionConnector].toInstance(mockCdsConnector)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }

    "redirect to Journey Recovery for a POST if the CDS EORI is missing after the EORI check" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None)
        .overrides(
          bind[EoriCheckAction].toInstance(passThroughEoriCheck),
          bind[CdsSubscriptionConnector].toInstance(mockCdsConnector)
        )
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "true"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockCdsConnector, times(0)).getOrganisationContactDetails(any())(any())
      }
    }
  }
}
