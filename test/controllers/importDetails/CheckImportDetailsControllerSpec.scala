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
import models.UserAnswers
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import pages.*
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import utils.importDetails.CheckImportDetailsHelper
import views.html.importDetails.CheckImportDetailsView

import java.time.LocalDate

class CheckImportDetailsControllerSpec extends SpecBase {

  val mockHelper: CheckImportDetailsHelper = mock[CheckImportDetailsHelper]

  lazy val checkImportDetailsRoute: String = routes.CheckImportDetailsController.onPageLoad().url

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockHelper)
  }

  private val expectToExceedDate: LocalDate = LocalDate.now().minusDays(1)

  private val completeAnswers: UserAnswers = emptyUserAnswers
    .withPage(ForwardLookingThresholdPage, true)
    .withPage(ExpectToExceedThresholdPage, expectToExceedDate)
    .withPage(BackwardLookingThresholdPage, false)
    .withPage(TotalValueImportedPage, BigDecimal(63000))
    .withPage(SectorsToImportPage, List("Aluminium", "Iron and steel"))
    .withPage(ImportWeightPage("aluminium"), BigDecimal(1000))
    .withPage(ImportWeightPage("iron-and-steel"), BigDecimal(233332))

  private def checkRedirectsToJourneyRecovery(userAnswers: Option[UserAnswers]): Unit = {
    val application = applicationBuilder(userAnswers = userAnswers).build()

    running(application) {
      val request = FakeRequest(GET, checkImportDetailsRoute)

      val result = route(application, request).value

      status(result)                 mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
    }
  }

  "CheckImportDetails Controller" when {

    "onPageLoad" must {

      "return OK and the correct view with the summary rows from the user answers" in {
        when(mockHelper.getCheckImportDetailsViewModel(any(), any())(any()))
          .thenReturn(Some(testCheckImportDetailsViewModel))

        val application = applicationBuilder(userAnswers = Some(completeAnswers))
          .overrides(bind[CheckImportDetailsHelper].toInstance(mockHelper))
          .build()

        running(application) {
          val request = FakeRequest(GET, checkImportDetailsRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[CheckImportDetailsView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(testCheckImportDetailsViewModel)(
            request,
            messages(application)
          ).toString

          verify(mockHelper, times(1)).getCheckImportDetailsViewModel(eqTo(completeAnswers), eqTo(false))(any())
        }
      }

      "redirect to Journey Recovery if the view model cannot be created due to missing answers" in {
        when(mockHelper.getCheckImportDetailsViewModel(any(), any())(any())).thenReturn(None)

        val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(bind[CheckImportDetailsHelper].toInstance(mockHelper))
          .build()

        running(application) {
          val request = FakeRequest(GET, checkImportDetailsRoute)

          val result = route(application, request).value

          status(result)                 mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

          verify(mockHelper, times(1)).getCheckImportDetailsViewModel(eqTo(emptyUserAnswers), any())(any())
        }
      }

      "redirect to Journey Recovery when no existing data is found" in {
        checkRedirectsToJourneyRecovery(None)
      }
    }
  }
}
