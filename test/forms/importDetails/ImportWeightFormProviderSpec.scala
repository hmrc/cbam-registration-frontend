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

package forms.importDetails

import forms.behaviours.WeightFieldBehaviours
import org.scalacheck.Gen
import play.api.data.FormError

import scala.math.BigDecimal.RoundingMode

class ImportWeightFormProviderSpec extends WeightFieldBehaviours {

  val sectorType = "hydrogen"
  val form       = new ImportWeightFormProvider()(sectorType)

  ".value" must {

    val fieldName = "value"

    val minimum = 0
    val maximum = 1000000000

    val validDataGenerator =
      Gen
        .choose[BigDecimal](minimum, maximum)
        .map(_.setScale(2, RoundingMode.HALF_UP))
        .map(_.toString)

    behave like fieldThatBindsValidData(
      form,
      fieldName,
      validDataGenerator
    )

    behave like weightField(
      form,
      fieldName,
      nonNumericError = FormError(fieldName, "importWeight.error.nonNumeric", Seq(sectorType)),
      invalidNumericError = FormError(fieldName, "importWeight.error.invalidNumeric", Seq(sectorType))
    )

    behave like weightFieldWithMaximum(
      form,
      fieldName,
      maximum,
      FormError(fieldName, "importWeight.error.aboveMaximum", Seq(sectorType))
    )

    behave like weightFieldWithMinimum(
      form,
      fieldName,
      minimum,
      FormError(fieldName, "importWeight.error.belowMinimum", Seq(sectorType))
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, "importWeight.error.required", Seq(sectorType))
    )
  }
}
