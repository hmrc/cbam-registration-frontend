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
import forms.importDetails.ImportWeightFormProvider
import models.{NormalMode, UserAnswers}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import pages.*
import play.api.data.Form
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import views.html.importDetails.ImportWeightView

import java.time.LocalDate
import scala.concurrent.Future

class ImportWeightControllerSpec extends SpecBase with MockitoSugar {

  val sectorType                   = "hydrogen"
  val liabilityDateString          = "1 January 2025"
  val liabilityPeriodEndDateString = "1 January 2026"
  val formProvider                 = new ImportWeightFormProvider()
  val form: Form[BigDecimal]       = formProvider.apply(sectorType)

  val validAnswer: BigDecimal = BigDecimal(0)

  val userAnswers: UserAnswers = emptyUserAnswers
    .withPage(ForwardLookingThresholdPage, true)
    .withPage(ExpectToExceedThresholdPage, LocalDate.of(2025, 1, 1))
    .withPage(BackwardLookingThresholdPage, false)
    .withPage(SectorsToImportPage, List(sectorType))

  lazy val importWeightRoute: String = routes.ImportWeightController.onPageLoad(sectorType, NormalMode).url

  "ImportWeight Controller" must {

    "return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, importWeightRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[ImportWeightView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(
          form,
          sectorType,
          liabilityDateString,
          liabilityPeriodEndDateString,
          NormalMode
        )(request, messages(application)).toString
      }
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      val existingUserAnswers = userAnswers.withPage(ImportWeightPage(sectorType), validAnswer)
      val application         = applicationBuilder(userAnswers = Some(existingUserAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, importWeightRoute)

        val view = application.injector.instanceOf[ImportWeightView]

        val result = route(application, request).value

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(
          form.fill(validAnswer),
          sectorType,
          liabilityDateString,
          liabilityPeriodEndDateString,
          NormalMode
        )(
          request,
          messages(application)
        ).toString
      }
    }

    "redirect to the next page when valid data is submitted" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(userAnswers))
          .build()

      running(application) {
        val request =
          FakeRequest(POST, importWeightRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.CheckImportDetailsController.onPageLoad().url
      }
    }

    "return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, importWeightRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val boundForm = form.bind(Map("value" -> "invalid value"))

        val view = application.injector.instanceOf[ImportWeightView]

        val result = route(application, request).value

        status(result)          mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(
          boundForm,
          sectorType,
          liabilityDateString,
          liabilityPeriodEndDateString,
          NormalMode
        )(request, messages(application)).toString
      }
    }

    "redirect to Journey Recovery for a GET" when {

      "no existing data is found" in {

        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(GET, importWeightRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }

      "a liability date is not found" in {
        val missingUserAnswers = userAnswers.withoutPage(ExpectToExceedThresholdPage)
        val application        = applicationBuilder(userAnswers = Some(missingUserAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, importWeightRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }

      "the import sectors data is not found" in {
        val missingUserAnswers = userAnswers.withoutPage(SectorsToImportPage)
        val application        = applicationBuilder(userAnswers = Some(missingUserAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, importWeightRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }

      "the sector type is not one that was selected by the user" in {
        val incorrectRoute: String = routes.ImportWeightController.onPageLoad("cardboard", NormalMode).url
        val application            = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, incorrectRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }

    "redirect to Journey Recovery for a POST" when {

      "no existing data is found" in {

        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(POST, importWeightRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }

      "a liability date is not found" in {
        val missingUserAnswers = userAnswers.withoutPage(ExpectToExceedThresholdPage)
        val application        = applicationBuilder(userAnswers = Some(missingUserAnswers)).build()

        running(application) {
          val request = FakeRequest(POST, importWeightRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }

      "the import sectors data is not found" in {
        val missingUserAnswers = userAnswers.withoutPage(SectorsToImportPage)
        val application        = applicationBuilder(userAnswers = Some(missingUserAnswers)).build()

        running(application) {
          val request = FakeRequest(POST, importWeightRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }

      "the sector type is not one that was selected by the user" in {
        val incorrectRoute: String = routes.ImportWeightController.onPageLoad("cardboard", NormalMode).url
        val application            = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(POST, incorrectRoute)
            .withFormUrlEncodedBody(("value", validAnswer.toString))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }
  }
}
