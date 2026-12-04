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
import org.jsoup.Jsoup
import pages.{BackwardLookingThresholdPage, ExpectToExceedThresholdPage, ForwardLookingThresholdPage, SectorsToImportPage}
import play.api.test.FakeRequest
import play.api.test.Helpers.*

import java.time.LocalDate

class CheckImportDetailsControllerSpec extends SpecBase {

  lazy val checkImportDetailsRoute: String = routes.CheckImportDetailsController.onPageLoad().url

  private val liabilityAnswers: UserAnswers = emptyUserAnswers
    .withPage(ForwardLookingThresholdPage, true)
    .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 4, 1))
    .withPage(BackwardLookingThresholdPage, false)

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

      "return OK with the sectors from the user answers and default amount and weight rows" in {
        val userAnswers = liabilityAnswers.withPage(SectorsToImportPage, Set("Hydrogen", "Cement"))

        val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

        running(application) {
          val request = FakeRequest(GET, checkImportDetailsRoute)

          val result = route(application, request).value

          status(result) mustEqual OK

          val doc = Jsoup.parse(contentAsString(result))

          doc.select("#estimated-amounts .govuk-summary-list__key").text()   mustEqual
            "What was the total value of CBAM goods you imported?"
          doc.select("#estimated-amounts .govuk-summary-list__value").text() mustEqual "£0"

          doc.select("#sectors .govuk-summary-list__value").text() mustEqual "Cement Hydrogen"

          doc.select("#estimated-weights-p1").text()                             mustEqual
            "These are the estimated weights of the goods you expect to import into the UK from 1 April 2027 to 1 April 2028."
          doc.select("#estimated-weights .govuk-summary-list__key").eachText()   mustEqual
            java.util.List.of("Cement", "Hydrogen")
          doc.select("#estimated-weights .govuk-summary-list__value").eachText() mustEqual
            java.util.List.of("0kg", "0kg")
        }
      }

      "redirect to Journey Recovery when the sectors have not been answered" in {
        checkRedirectsToJourneyRecovery(Some(liabilityAnswers))
      }

      "redirect to Journey Recovery when the liability start date cannot be determined" in {
        checkRedirectsToJourneyRecovery(Some(emptyUserAnswers.withPage(SectorsToImportPage, Set("Cement"))))
      }

      "redirect to Journey Recovery when no existing data is found" in {
        checkRedirectsToJourneyRecovery(None)
      }
    }
  }
}
