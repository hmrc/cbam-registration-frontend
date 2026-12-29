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
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import pages.contactDetails.*
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import utils.contactDetails.CheckContactDetailsHelper
import views.html.contactDetails.CheckContactDetailsView

class CheckContactDetailsControllerSpec extends SpecBase {

  val mockHelper: CheckContactDetailsHelper = mock[CheckContactDetailsHelper]

  lazy val checkContactDetailsRoute: String = routes.CheckContactDetailsController.onPageLoad().url

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockHelper)
  }

  "CheckContactDetails Controller" must {

    "return OK and the correct view for a GET" in {
      val userAnswers = emptyUserAnswers
        .withPage(ContactNamePage, testName)
        .withPage(JobTitlePage, testJobTitle)
        .withPage(EmailAddressPage, testEmail)
        .withPage(EmailVerifiedPage, true)
        .withPage(ContactByPhonePage, true)
        .withPage(PhoneNumberPage, testPhone)
        .withPage(AddressPage, testAddress)

      when(mockHelper.getSummaryList(any(), any())(any())).thenReturn(Some(testSummaryList))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(
          bind[CheckContactDetailsHelper].toInstance(mockHelper)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, checkContactDetailsRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[CheckContactDetailsView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(testSummaryList)(request, messages(application)).toString

        verify(mockHelper, times(1)).getSummaryList(eqTo(userAnswers), eqTo(false))(any())
      }
    }

    "redirect to Journey Recovery for a GET if the summary list cannot be created due to missing answers" in {
      when(mockHelper.getSummaryList(any(), any())(any())).thenReturn(None)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(
          bind[CheckContactDetailsHelper].toInstance(mockHelper)
        )
        .build()

      running(application) {
        val request = FakeRequest(GET, checkContactDetailsRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockHelper, times(1)).getSummaryList(eqTo(emptyUserAnswers), any())(any())
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, checkContactDetailsRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
