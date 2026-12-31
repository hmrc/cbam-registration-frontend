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

package pages

import controllers.importDetails.routes
import models.{CheckMode, FinalCheckMode, NormalMode, UserAnswers}
import play.api.libs.json.JsPath
import play.api.mvc.Call
import utils.importDetails.SectorConvert.sectorToUrl

case class ImportWeightPage(sectorType: String) extends QuestionPage[BigDecimal] {

  override def path: JsPath = JsPath \ toString

  override def toString: String = s"importWeight-$sectorType"

  override protected def normalModeNextPage(userAnswers: UserAnswers): Call =
    (userAnswers.get(SectorsToImportPage), userAnswers.get(ImportWeightPage(sectorType))) match {
      case (Some(sectors), Some(_)) =>
        val normalisedSectors  = sectors.map(sectorToUrl)
        val nextSectorQuestion = normalisedSectors.dropWhile(_ != sectorType).drop(1).headOption
        nextSectorQuestion match {
          case Some(sector) => routes.ImportWeightController.onPageLoad(sector, NormalMode)
          case None         => routes.CheckImportDetailsController.onPageLoad()
        }
      case _                        =>
        controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def checkModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    (userAnswers.get(SectorsToImportPage), userAnswers.get(ImportWeightPage(sectorType))) match {
      case (Some(sectors), Some(_)) =>
        SectorsToImportPage.getNextEmptyImportWeightPage(
          sectors,
          userAnswers,
          CheckMode,
          controllers.importDetails.routes.CheckImportDetailsController.onPageLoad()
        )
      case _                        => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def finalCheckModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    (userAnswers.get(SectorsToImportPage), userAnswers.get(ImportWeightPage(sectorType))) match {
      case (Some(sectors), Some(_)) =>
        SectorsToImportPage.getNextEmptyImportWeightPage(
          sectors,
          userAnswers,
          FinalCheckMode,
          controllers.routes.CheckAndSubmitController.onPageLoad()
        )
      case _                        => controllers.routes.JourneyRecoveryController.onPageLoad()
    }
}
