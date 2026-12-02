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
import pages.{BackwardLookingDatePage, BackwardLookingThresholdPage, ExpectToExceedThresholdPage, ForwardLookingThresholdPage}
import play.api.test.FakeRequest
import play.api.test.Helpers._
import views.html.importDetails.EstimatedGoodsView

import java.time.LocalDate

class EstimatedGoodsControllerSpec extends SpecBase {

  lazy val estimatedGoodsRoute: String = routes.EstimatedGoodsController.onPageLoad().url

  private def checkRedirectsToJourneyRecovery(userAnswers: Option[UserAnswers]): Unit = {
    val application = applicationBuilder(userAnswers = userAnswers).build()

    running(application) {
      val request = FakeRequest(GET, estimatedGoodsRoute)

      val result = route(application, request).value

      status(result)                 mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
    }
  }

  "EstimatedGoods Controller" when {

    "onPageLoad" must {

      "return OK and the correct view when the liability start date can be determined" in {
        val liabilityStartDate = LocalDate.of(2026, 4, 1)

        val userAnswers = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, true)
          .withPage(ExpectToExceedThresholdPage, liabilityStartDate)
          .withPage(BackwardLookingThresholdPage, false)

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, estimatedGoodsRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[EstimatedGoodsView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(liabilityStartDate, LocalDate.of(2027, 4, 1))(
            request,
            messages(application)
          ).toString
        }
      }

      "use the adjusted backward looking liability start date" in {
        val userAnswers = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, false)
          .withPage(BackwardLookingThresholdPage, true)
          .withPage(BackwardLookingDatePage, LocalDate.of(2026, 3, 15))

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, estimatedGoodsRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[EstimatedGoodsView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(LocalDate.of(2026, 4, 1), LocalDate.of(2027, 4, 1))(
            request,
            messages(application)
          ).toString
        }
      }

      "redirect to Journey Recovery when the liability start date cannot be determined" in {
        checkRedirectsToJourneyRecovery(Some(emptyUserAnswers))
      }

      "redirect to Journey Recovery when no existing data is found" in {
        checkRedirectsToJourneyRecovery(None)
      }
    }
  }
}
