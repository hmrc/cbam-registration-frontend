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
import controllers.actions.EoriCheckAction
import forms.ConfirmAccountFormProvider
import models.requests.DataRequest
import models.{ConfirmAccount, NormalMode}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import pages.ConfirmAccountPage
import play.api.inject.bind
import play.api.mvc.Result
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers._
import views.html.checkDetails.ConfirmAccountView

import scala.concurrent.{ExecutionContext, Future}

class ConfirmAccountControllerSpec extends SpecBase with MockitoSugar {

  lazy val confirmAccountRoute = routes.ConfirmAccountController.onPageLoad(NormalMode).url

  val formProvider = new ConfirmAccountFormProvider()
  val form         = formProvider()

  val eori             = "GB123456789000"
  val organisationName = "ABC Limited"

  private def passThroughEoriCheck: EoriCheckAction = new EoriCheckAction {
    override protected def executionContext: ExecutionContext                         = ec
    override protected def filter[A](request: DataRequest[A]): Future[Option[Result]] = Future.successful(None)
  }

  "ConfirmAccount Controller" must {

    "return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori)).build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[ConfirmAccountView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form, NormalMode, organisationName, eori)(
          request,
          messages(application)
        ).toString
      }
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      val userAnswers = emptyUserAnswers.withPage(ConfirmAccountPage, ConfirmAccount.values.head)

      val application = applicationBuilder(userAnswers = Some(userAnswers), cdsEori = Some(eori)).build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val view = application.injector.instanceOf[ConfirmAccountView]

        val result = route(application, request).value

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(
          form.fill(ConfirmAccount.values.head),
          NormalMode,
          organisationName,
          eori
        )(
          request,
          messages(application)
        ).toString
      }
    }

    "redirect to the next page when the user answers Yes" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori)).build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ConfirmAccount.Yes.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual Call("GET", "/todo-confirm-account-yes").url
      }
    }

    "redirect to the correct importer sign in page when the user answers No" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori)).build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ConfirmAccount.No.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.CorrectImporterSignInController.onPageLoad().url
      }
    }

    "return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), cdsEori = Some(eori)).build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val boundForm = form.bind(Map("value" -> "invalid value"))

        val view = application.injector.instanceOf[ConfirmAccountView]

        val result = route(application, request).value

        status(result)          mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm, NormalMode, organisationName, eori)(
          request,
          messages(application)
        ).toString
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ConfirmAccount.values.head.toString))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER

        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to the no EORI number page when the user has no EORI for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = false).build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NoEORINumberController.onPageLoad().url
      }
    }

    "redirect to the no EORI number page when the user has no EORI for a POST" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = false).build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ConfirmAccount.values.head.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NoEORINumberController.onPageLoad().url
      }
    }

    "redirect to the subscribe to CDS page when the user has an EORI but no CDS enrolment for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None).build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NeedToSubscribeCDSController.onPageLoad().url
      }
    }

    "redirect to the subscribe to CDS page when the user has an EORI but no CDS enrolment for a POST" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None).build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ConfirmAccount.values.head.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.NeedToSubscribeCDSController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a GET if the CDS EORI is missing after the EORI check" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None)
        .overrides(bind[EoriCheckAction].toInstance(passThroughEoriCheck))
        .build()

      running(application) {
        val request = FakeRequest(GET, confirmAccountRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a POST if the CDS EORI is missing after the EORI check" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers), hasEori = true, cdsEori = None)
        .overrides(bind[EoriCheckAction].toInstance(passThroughEoriCheck))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, confirmAccountRoute)
            .withFormUrlEncodedBody(("value", ConfirmAccount.values.head.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
