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

package controllers.importDetails

import base.SpecBase
import controllers.importDetails.routes
import forms.importDetails.TotalValueImportedFormProvider
import models.{LiabilityDetails, NormalMode}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import pages.{BackwardLookingThresholdPage, ExpectToExceedThresholdPage, ForwardLookingThresholdPage, TotalValueImportedPage}
import play.api.data.Form
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import views.html.importDetails.TotalValueImportedView

import java.time.LocalDate
import scala.concurrent.Future

class TotalValueImportedControllerSpec extends SpecBase {

  val formProvider           = new TotalValueImportedFormProvider()
  val form: Form[BigDecimal] = formProvider()

  val validAnswer = 0.01

  lazy val totalValueImportedRoute: String = routes.TotalValueImportedController.onPageLoad(NormalMode).url

  "TotalValueImported Controller" must {

    "return OK and the correct view for a GET" in {

      val userAnswers = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)

      val liabilityDetails = LiabilityDetails(LocalDate.now(clock), true)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, totalValueImportedRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[TotalValueImportedView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form, NormalMode, liabilityDetails)(
          request,
          messages(application)
        ).toString
      }
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      val userAnswers = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)
        .withPage(TotalValueImportedPage, validAnswer)

      val liabilityDetails = LiabilityDetails(LocalDate.now(clock), true)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, totalValueImportedRoute)

        val view = application.injector.instanceOf[TotalValueImportedView]

        val result = route(application, request).value

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form.fill(validAnswer), NormalMode, liabilityDetails)(
          request,
          messages(application)
        ).toString
      }
    }

    "redirect to Journey Recovery for a GET when unable to obtain the liability start date" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, totalValueImportedRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to the next page when valid data is submitted" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val userAnswers = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, totalValueImportedRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual
          TotalValueImportedPage.nextPage(NormalMode, userAnswers.withPage(TotalValueImportedPage, validAnswer)).url
      }
    }

    "return a Bad Request and errors when invalid data is submitted" in {

      val userAnswers = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)

      val liabilityDetails = LiabilityDetails(LocalDate.now(clock), true)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, totalValueImportedRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val boundForm = form.bind(Map("value" -> "invalid value"))

        val view = application.injector.instanceOf[TotalValueImportedView]

        val result = route(application, request).value

        status(result)          mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm, NormalMode, liabilityDetails)(
          request,
          messages(application)
        ).toString
      }
    }

    "redirect to Journey Recovery for a POST when invalid data is submitted and unable to obtain the liability start date" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, totalValueImportedRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, totalValueImportedRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request =
          FakeRequest(POST, totalValueImportedRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER

        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
