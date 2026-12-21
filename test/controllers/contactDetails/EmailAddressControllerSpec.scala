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
import controllers.contactDetails.routes
import forms.contactDetails.EmailAddressFormProvider
import models.{CheckMode, NormalMode, UserAnswers}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.{verify, when}
import pages.contactDetails.{EmailAddressPage, EmailVerifiedPage}
import play.api.data.Form
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import views.html.contactDetails.EmailAddressView

import scala.concurrent.Future

class EmailAddressControllerSpec extends SpecBase {

  val formProvider       = new EmailAddressFormProvider()
  val form: Form[String] = formProvider()

  lazy val emailAddressRoute: String = routes.EmailAddressController.onPageLoad(NormalMode).url

  "EmailAddress Controller" must {

    "return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, emailAddressRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[EmailAddressView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form, NormalMode)(request, messages(application)).toString
      }
    }

    "populate the view correctly on a GET when the question has previously been answered" in {

      val userAnswers = emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, emailAddressRoute)

        val view = application.injector.instanceOf[EmailAddressView]

        val result = route(application, request).value

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form.fill(testEmailAddress), NormalMode)(
          request,
          messages(application)
        ).toString
      }
    }

    "redirect to the next page when valid data is submitted" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .build()

      running(application) {
        val request =
          FakeRequest(POST, emailAddressRoute)
            .withFormUrlEncodedBody(("value", testEmailAddress))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual
          EmailAddressPage.nextPage(NormalMode, emptyUserAnswers.withPage(EmailAddressPage, testEmailAddress)).url
      }
    }

    "remove the email verified answer when a different email address is submitted" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val userAnswers = emptyUserAnswers
        .withPage(EmailAddressPage, testEmailAddress)
        .withPage(EmailVerifiedPage, true)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, emailAddressRoute)
            .withFormUrlEncodedBody(("value", "jane.doe@example.com"))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER

        val captor: ArgumentCaptor[UserAnswers] = ArgumentCaptor.forClass(classOf[UserAnswers])
        verify(mockUserAnswersConnector).set(captor.capture())(any())
        captor.getValue.get(EmailAddressPage)  mustBe Some("jane.doe@example.com")
        captor.getValue.get(EmailVerifiedPage) mustBe None
      }
    }

    "keep the email verified answer when the same email address is submitted" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val userAnswers = emptyUserAnswers
        .withPage(EmailAddressPage, testEmailAddress)
        .withPage(EmailVerifiedPage, true)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, emailAddressRoute)
            .withFormUrlEncodedBody(("value", testEmailAddress))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER

        val captor: ArgumentCaptor[UserAnswers] = ArgumentCaptor.forClass(classOf[UserAnswers])
        verify(mockUserAnswersConnector).set(captor.capture())(any())
        captor.getValue.get(EmailAddressPage)  mustBe Some(testEmailAddress)
        captor.getValue.get(EmailVerifiedPage) mustBe Some(true)
      }
    }

    "keep the email verified answer when the same email address is submitted in a different case" in {

      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val userAnswers = emptyUserAnswers
        .withPage(EmailAddressPage, testEmailAddress)
        .withPage(EmailVerifiedPage, true)

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, emailAddressRoute)
            .withFormUrlEncodedBody(("value", testEmailAddress.toUpperCase))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER

        val captor: ArgumentCaptor[UserAnswers] = ArgumentCaptor.forClass(classOf[UserAnswers])
        verify(mockUserAnswersConnector).set(captor.capture())(any())
        captor.getValue.get(EmailAddressPage)  mustBe Some(testEmailAddress.toUpperCase)
        captor.getValue.get(EmailVerifiedPage) mustBe Some(true)
      }
    }

    "in Check mode" must {

      lazy val changeEmailAddressRoute: String = routes.EmailAddressController.onSubmit(CheckMode).url

      "redirect to the email verification handoff page when a different email address is submitted" in {

        when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

        val userAnswers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, true)

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request =
            FakeRequest(POST, changeEmailAddressRoute)
              .withFormUrlEncodedBody(("value", "jane.doe@example.com"))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.EmailVerificationHandoffController.onPageLoad(CheckMode).url
        }
      }

      "redirect to the CYA page when the same verified email address is submitted" in {

        when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

        val userAnswers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, true)

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request =
            FakeRequest(POST, changeEmailAddressRoute)
              .withFormUrlEncodedBody(("value", testEmailAddress))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url
        }
      }

      "redirect to the CYA page when the same verified email address is submitted in a different case" in {

        when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

        val userAnswers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, true)

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request =
            FakeRequest(POST, changeEmailAddressRoute)
              .withFormUrlEncodedBody(("value", testEmailAddress.toUpperCase))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.CheckContactDetailsController.onPageLoad().url
        }
      }

      "redirect to the email verification handoff page when the same unverified email address is submitted" in {

        when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

        val userAnswers = emptyUserAnswers
          .withPage(EmailAddressPage, testEmailAddress)
          .withPage(EmailVerifiedPage, false)

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request =
            FakeRequest(POST, changeEmailAddressRoute)
              .withFormUrlEncodedBody(("value", testEmailAddress))

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.EmailVerificationHandoffController.onPageLoad(CheckMode).url
        }
      }
    }

    "return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val request =
          FakeRequest(POST, emailAddressRoute)
            .withFormUrlEncodedBody(("value", ""))

        val boundForm = form.bind(Map("value" -> ""))

        val view = application.injector.instanceOf[EmailAddressView]

        val result = route(application, request).value

        status(result)          mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm, NormalMode)(request, messages(application)).toString
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, emailAddressRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request =
          FakeRequest(POST, emailAddressRoute)
            .withFormUrlEncodedBody(("value", testEmailAddress))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
