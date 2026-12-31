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

import models.{CheckMode, FinalCheckMode, Mode, NormalMode, UserAnswers}
import play.api.mvc.Call

trait Navigable {

  protected def normalModeNextPage(userAnswers: UserAnswers): Call

  protected def checkModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call

  protected def finalCheckModeNextPage(userAnswers: UserAnswers, hasAnswerChanged: Boolean): Call

  final def nextPage(mode: Mode, userAnswers: UserAnswers, hasAnswerChanged: Boolean = true): Call = mode match {
    case NormalMode     => normalModeNextPage(userAnswers)
    case CheckMode      => checkModeNextPage(userAnswers, hasAnswerChanged)
    case FinalCheckMode => finalCheckModeNextPage(userAnswers, hasAnswerChanged)
  }
}
