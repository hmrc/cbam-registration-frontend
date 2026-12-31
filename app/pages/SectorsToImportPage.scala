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
import models.{CheckMode, FinalCheckMode, Mode, NormalMode, UserAnswers}
import play.api.libs.json.JsPath
import play.api.mvc.Call
import utils.importDetails.SectorConvert.sectorToUrl

import scala.util.Try

case object SectorsToImportPage extends QuestionPage[List[String]] {

  override def path: JsPath = JsPath \ toString

  override def toString: String = "sectorsToImport"

  override def cleanup(value: Option[List[String]], userAnswers: UserAnswers): Try[UserAnswers] = {
    val existingWeightAnswers = userAnswers.getExistingImportWeightAnswers
    value match {
      case Some(sectors) if existingWeightAnswers.nonEmpty =>
        val normalisedSectors = sectors.map(sectorToUrl)
        val answersToRemove   =
          existingWeightAnswers.keySet.map(_.replace("importWeight-", "")).diff(normalisedSectors.toSet)
        answersToRemove.foldLeft(Try(userAnswers)) { (answers, sector) =>
          answers.flatMap(_.remove(ImportWeightPage(sector)))
        }
      case _                                               =>
        super.cleanup(value, userAnswers)
    }
  }

  override protected def normalModeNextPage(userAnswers: UserAnswers): Call =
    userAnswers.get(SectorsToImportPage) match {
      case Some(sectors) =>
        val sectorType = sectorToUrl(sectors.head)
        routes.ImportWeightController.onPageLoad(sectorType, NormalMode)
      case _             => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def checkModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    userAnswers.get(SectorsToImportPage) match {
      case Some(sectors) =>
        getNextEmptyImportWeightPage(
          sectors,
          userAnswers,
          CheckMode,
          controllers.importDetails.routes.CheckImportDetailsController.onPageLoad()
        )
      case _             => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  override protected def finalCheckModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call =
    userAnswers.get(SectorsToImportPage) match {
      case Some(sectors) =>
        getNextEmptyImportWeightPage(
          sectors,
          userAnswers,
          FinalCheckMode,
          controllers.routes.CheckAndSubmitController.onPageLoad()
        )
      case _             => controllers.routes.JourneyRecoveryController.onPageLoad()
    }

  def getNextEmptyImportWeightPage(
      selectedSectors: List[String],
      userAnswers: UserAnswers,
      mode: Mode,
      checkYourAnswersCall: Call
  ): Call =
    selectedSectors
      .find(sector => userAnswers.get(ImportWeightPage(sectorToUrl(sector))).isEmpty)
      .fold(checkYourAnswersCall) { foundSector =>
        routes.ImportWeightController.onPageLoad(sectorToUrl(foundSector), mode)
      }
}
