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
import pages.*
import play.api.i18n.{Lang, Messages}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import utils.DateTimeFormats
import viewmodels.checkAnswers.{ImportWeightSummary, SectorsToImportSummary, TotalValueImportedSummary}
import viewmodels.govuk.summarylist.*
import views.html.importDetails.CheckImportDetailsView

import java.time.LocalDate

class CheckImportDetailsControllerSpec extends SpecBase {

  lazy val checkImportDetailsRoute: String = routes.CheckImportDetailsController.onPageLoad().url

  private val expectToExceedDate: LocalDate = LocalDate.now().minusDays(1)

  private val formatter          = DateTimeFormats.dateTimeFormat()(Lang("en"))
  private val liabilityStartDate = formatter.format(expectToExceedDate)
  private val liabilityEndDate   = formatter.format(expectToExceedDate.plusMonths(12))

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
        val application = applicationBuilder(userAnswers = Some(completeAnswers)).build()

        running(application) {
          implicit val msgs: Messages = messages(application)

          val request = FakeRequest(GET, checkImportDetailsRoute)

          val result = route(application, request).value

          val view = application.injector.instanceOf[CheckImportDetailsView]

          status(result)          mustEqual OK
          contentAsString(result) mustEqual view(
            estimatedAmounts = SummaryListViewModel(Seq(TotalValueImportedSummary.row(completeAnswers).value)),
            sectors = SummaryListViewModel(Seq(SectorsToImportSummary.row(completeAnswers).value)),
            estimatedWeights = SummaryListViewModel(
              Seq(
                ImportWeightSummary.row(completeAnswers, "aluminium").value,
                ImportWeightSummary.row(completeAnswers, "iron-and-steel").value
              )
            ),
            liabilityStartDate = liabilityStartDate,
            liabilityEndDate = liabilityEndDate
          )(request, msgs).toString
        }
      }

      "redirect to Journey Recovery when the total value imported has not been answered" in {
        checkRedirectsToJourneyRecovery(Some(completeAnswers.withoutPage(TotalValueImportedPage)))
      }

      "redirect to Journey Recovery when the sectors have not been answered" in {
        checkRedirectsToJourneyRecovery(Some(completeAnswers.withoutPage(SectorsToImportPage)))
      }

      "redirect to Journey Recovery when a selected sector's weight has not been answered" in {
        checkRedirectsToJourneyRecovery(Some(completeAnswers.withoutPage(ImportWeightPage("iron-and-steel"))))
      }

      "redirect to Journey Recovery when the liability start date cannot be determined" in {
        checkRedirectsToJourneyRecovery(Some(completeAnswers.withoutPage(ForwardLookingThresholdPage)))
      }

      "redirect to Journey Recovery when no existing data is found" in {
        checkRedirectsToJourneyRecovery(None)
      }
    }
  }
}
