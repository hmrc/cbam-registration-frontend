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

package forms.contactDetails

import com.google.i18n.phonenumbers.PhoneNumberUtil
import forms.mappings.Mappings
import play.api.data.Form

import javax.inject.Inject
import scala.util.Try

class PhoneNumberFormProvider @Inject() extends Mappings {

  private val util = PhoneNumberUtil.getInstance

  def apply(): Form[String] =
    Form(
      "value" -> text("phoneNumber.error.required")
        .transform(_.replaceAll("\\s+", " "), identity)
        .verifying("phoneNumber.error.invalid", num => isValid(num))
    )

  private def isValid(phoneNumber: String): Boolean =
    Try(util.isValidNumber(util.parse(phoneNumber, "GB"))).getOrElse(false)
}
