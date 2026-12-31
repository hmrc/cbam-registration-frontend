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

package utils.importDetails

import base.SpecBase
import models.{CheckMode, FinalCheckMode, UserAnswers}
import pages.*
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.ActionItem
import viewmodels.importDetails.CheckImportDetailsViewModel

import java.time.LocalDate

class CheckImportDetailsHelperSpec extends SpecBase {

  val helper = new CheckImportDetailsHelper

  implicit val messages: Messages = messages(app)

  private val completeAnswers: UserAnswers = emptyUserAnswers
    .withPage(ForwardLookingThresholdPage, true)
    .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
    .withPage(BackwardLookingThresholdPage, false)
    .withPage(TotalValueImportedPage, BigDecimal(63000.25))
    .withPage(SectorsToImportPage, List("Aluminium", "Iron and steel"))
    .withPage(ImportWeightPage("aluminium"), BigDecimal(1000.123456))
    .withPage(ImportWeightPage("iron-and-steel"), BigDecimal(233332))

  ".getCheckImportDetailsViewModel" must {

    "return None when required answers are missing" in {
      val userAnswers1 = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)

      val userAnswers2 = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)
        .withPage(TotalValueImportedPage, BigDecimal(63000.25))

      val userAnswers3 = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
        .withPage(BackwardLookingThresholdPage, false)
        .withPage(TotalValueImportedPage, BigDecimal(63000.25))
        .withPage(SectorsToImportPage, List("Aluminium", "Iron and steel"))

      (for {
        userAnswers  <- Seq(
                          emptyUserAnswers,
                          userAnswers1,
                          userAnswers2,
                          userAnswers3,
                          completeAnswers.withoutPage(ImportWeightPage("aluminium")),
                          completeAnswers.withoutPage(ForwardLookingThresholdPage)
                        )
        isFinalCheck <- Seq(true, false)
      } yield (userAnswers, isFinalCheck))
        .foreach { (userAnswers, isFinalCheck) =>
          helper.getCheckImportDetailsViewModel(userAnswers, isFinalCheck) mustBe None
        }
    }

    "return a CheckImportDetailsViewModel when all required answers are present" in {
      Seq(true, false).foreach { isFinalCheck =>
        val viewModel: CheckImportDetailsViewModel = helper
          .getCheckImportDetailsViewModel(completeAnswers, isFinalCheck)
          .getOrElse(fail("Expected a CheckImportDetailsViewModel to be returned"))

        viewModel.totalValueSummaryList.rows.map(_.key.content.asHtml.toString)   mustBe
          List("What was the total value of CBAM goods you imported between 11 June 2024 and 11 June 2025?")
        viewModel.totalValueSummaryList.rows.map(_.value.content.asHtml.toString) mustBe
          List("£63,000.25")
        viewModel.totalValueSummaryList.rows.map(_.actions.get.items.head)        mustBe Seq(
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck)
                controllers.importDetails.routes.TotalValueImportedController.onPageLoad(FinalCheckMode).url
              else controllers.importDetails.routes.TotalValueImportedController.onPageLoad(CheckMode).url,
            visuallyHiddenText =
              Some("the total value of CBAM goods you imported between 11 June 2024 and 11 June 2025")
          )
        )

        viewModel.sectorsSummaryList.rows.map(_.key.content.asHtml.toString)   mustBe
          List("CBAM sectors expected to import")
        viewModel.sectorsSummaryList.rows.map(_.value.content.asHtml.toString) mustBe
          List("Aluminium<br>Iron and steel")
        viewModel.sectorsSummaryList.rows.map(_.actions.get.items.head)        mustBe Seq(
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck)
                controllers.importDetails.routes.SectorsToImportController.onPageLoad(FinalCheckMode).url
              else controllers.importDetails.routes.SectorsToImportController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("sectors expected to import")
          )
        )

        viewModel.estimatedWeightsSummaryList.rows.map(_.key.content.asHtml.toString)   mustBe
          List("Aluminium", "Iron and steel")
        viewModel.estimatedWeightsSummaryList.rows.map(_.value.content.asHtml.toString) mustBe
          List("1,000.123456kg", "233,332kg")
        viewModel.estimatedWeightsSummaryList.rows.map(_.actions.get.items.head)        mustBe Seq(
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck)
                controllers.importDetails.routes.ImportWeightController.onPageLoad("aluminium", FinalCheckMode).url
              else controllers.importDetails.routes.ImportWeightController.onPageLoad("aluminium", CheckMode).url,
            visuallyHiddenText = Some("the estimated weight of aluminium you expect to import")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck)
                controllers.importDetails.routes.ImportWeightController.onPageLoad("iron-and-steel", FinalCheckMode).url
              else controllers.importDetails.routes.ImportWeightController.onPageLoad("iron-and-steel", CheckMode).url,
            visuallyHiddenText = Some("the estimated weight of iron and steel you expect to import")
          )
        )

        viewModel.liabilityStartDate mustBe "11 June 2024"
        viewModel.liabilityEndDate   mustBe "11 June 2025"
      }
    }
  }
}
