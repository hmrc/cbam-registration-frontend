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
import models.UserAnswers
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import pages.contactDetails.*
import pages.*
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import utils.contactDetails.CheckContactDetailsHelper
import utils.importDetails.CheckImportDetailsHelper
import views.html.CheckAndSubmitView

import java.time.LocalDate

class CheckAndSubmitControllerSpec extends SpecBase {

  val mockCheckImportDetailsHelper: CheckImportDetailsHelper   = mock[CheckImportDetailsHelper]
  val mockCheckContactDetailsHelper: CheckContactDetailsHelper = mock[CheckContactDetailsHelper]

  lazy val checkAndSubmitRoute: String = routes.CheckAndSubmitController.onPageLoad().url

  private val completeAnswers: UserAnswers = emptyUserAnswers
    .withPage(ForwardLookingThresholdPage, true)
    .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
    .withPage(BackwardLookingThresholdPage, false)
    .withPage(TotalValueImportedPage, BigDecimal(63000.25))
    .withPage(SectorsToImportPage, List("Aluminium", "Iron and steel"))
    .withPage(ImportWeightPage("aluminium"), BigDecimal(1000.123456))
    .withPage(ImportWeightPage("iron-and-steel"), BigDecimal(233332))
    .withPage(ContactNamePage, testName)
    .withPage(JobTitlePage, testJobTitle)
    .withPage(EmailAddressPage, testEmail)
    .withPage(EmailVerifiedPage, true)
    .withPage(ContactByPhonePage, true)
    .withPage(PhoneNumberPage, testPhone)
    .withPage(AddressPage, testAddress)

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockCheckImportDetailsHelper, mockCheckContactDetailsHelper)
  }

  "CheckAndSubmit Controller" when {

    "onPageLoad" must {

      "return OK and the correct view" in {
        when(mockCheckImportDetailsHelper.getCheckImportDetailsViewModel(any(), any())(any()))
          .thenReturn(Some(testCheckImportDetailsViewModel))
        when(mockCheckContactDetailsHelper.getSummaryList(any(), any())(any())).thenReturn(Some(testSummaryList))

        val application = applicationBuilder(userAnswers = Some(completeAnswers))
          .overrides(
            bind[CheckImportDetailsHelper].toInstance(mockCheckImportDetailsHelper),
            bind[CheckContactDetailsHelper].toInstance(mockCheckContactDetailsHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, checkAndSubmitRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[CheckAndSubmitView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(testCheckImportDetailsViewModel, testSummaryList)(
            request,
            messages(application)
          ).toString

          verify(mockCheckImportDetailsHelper, times(1))
            .getCheckImportDetailsViewModel(eqTo(completeAnswers), eqTo(true))(any())
          verify(mockCheckContactDetailsHelper, times(1)).getSummaryList(eqTo(completeAnswers), eqTo(true))(any())
        }
      }

      "redirect to Journey Recovery if the import details view model cannot be created" in {
        val userAnswers = completeAnswers.withoutPage(TotalValueImportedPage)

        when(mockCheckImportDetailsHelper.getCheckImportDetailsViewModel(any(), any())(any())).thenReturn(None)

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(
            bind[CheckImportDetailsHelper].toInstance(mockCheckImportDetailsHelper),
            bind[CheckContactDetailsHelper].toInstance(mockCheckContactDetailsHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, checkAndSubmitRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockCheckImportDetailsHelper, times(1))
            .getCheckImportDetailsViewModel(eqTo(userAnswers), eqTo(true))(any())
          verify(mockCheckContactDetailsHelper, times(0)).getSummaryList(any(), any())(any())
        }
      }

      "redirect to Journey Recovery if the contact details summary list cannot be created" in {
        val userAnswers = completeAnswers.withoutPage(ContactNamePage)

        when(mockCheckImportDetailsHelper.getCheckImportDetailsViewModel(any(), any())(any()))
          .thenReturn(Some(testCheckImportDetailsViewModel))
        when(mockCheckContactDetailsHelper.getSummaryList(any(), any())(any())).thenReturn(None)

        val application = applicationBuilder(userAnswers = Some(userAnswers))
          .overrides(
            bind[CheckImportDetailsHelper].toInstance(mockCheckImportDetailsHelper),
            bind[CheckContactDetailsHelper].toInstance(mockCheckContactDetailsHelper)
          )
          .build()

        running(application) {
          val request = FakeRequest(GET, checkAndSubmitRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockCheckImportDetailsHelper, times(1))
            .getCheckImportDetailsViewModel(eqTo(userAnswers), eqTo(true))(any())
          verify(mockCheckContactDetailsHelper, times(1)).getSummaryList(eqTo(userAnswers), eqTo(true))(any())
        }
      }

      "redirect to Journey Recovery for a GET if no existing data is found" in {
        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(GET, checkAndSubmitRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }

    "onSubmit" must {
      // TODO: Update after implementing submission request and API call
      "redirect to the next page" in {
        val application = applicationBuilder(userAnswers = Some(completeAnswers)).build()

        running(application) {
          val request = FakeRequest(POST, checkAndSubmitRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual "/todo-45"
        }
      }

      "redirect to Journey Recovery for a POST if no existing data is found" in {
        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request = FakeRequest(POST, checkAndSubmitRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
        }
      }
    }
  }
}
