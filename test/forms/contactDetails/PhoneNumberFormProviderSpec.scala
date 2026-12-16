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

import forms.behaviours.StringFieldBehaviours
import play.api.data.FormError

class PhoneNumberFormProviderSpec extends StringFieldBehaviours {

  val requiredKey = "phoneNumber.error.required"
  val invalidKey  = "phoneNumber.error.invalid"

  val form = new PhoneNumberFormProvider()()

  ".value" must {

    val fieldName = "value"

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )

    "bind successfully" when {

      "there are only numbers" in {
        val result = form.bind(Map(fieldName -> "01612223333"))
        result.value.value mustBe "01612223333"
        result.errors      mustBe empty
      }

      "there are spaces" in {
        val result = form.bind(Map(fieldName -> "0161 222 3333"))
        result.value.value mustBe "0161 222 3333"
        result.errors      mustBe empty
      }

      "there are excessive spaces (reduce them to single spaces)" in {
        val result = form.bind(Map(fieldName -> "0161      222      3333"))
        result.value.value mustBe "0161 222 3333"
        result.errors      mustBe empty
      }

      "there is a + symbol at the start of the number" in {
        val result = form.bind(Map(fieldName -> "+447777777777"))
        result.value.value mustBe "+447777777777"
        result.errors      mustBe empty
      }

      "the phone number is in a non-UK format (including parentheses & hyphens)" in {
        val result = form.bind(Map(fieldName -> "(330) 419-8086"))
        result.value.value mustBe "(330) 419-8086"
        result.errors      mustBe empty
      }
    }

    "fail to bind" when {

      "the phone number contains unsupported characters" in {
        val result = form.bind(Map(fieldName -> "0161222HELLO"))
        result.errors mustEqual Seq(FormError(fieldName, invalidKey))
      }

      "the phone number is very short" in {
        val result = form.bind(Map(fieldName -> "01234"))
        result.errors mustEqual Seq(FormError(fieldName, invalidKey))
      }

      "the phone number is very long" in {
        val result = form.bind(Map(fieldName -> "01234567890123456789"))
        result.errors mustEqual Seq(FormError(fieldName, invalidKey))
      }

      "the phone number is the correct length and format but is not a valid number as determined by the google lib" in {
        val result1 = form.bind(Map(fieldName -> "01632 960 111")) // fictional UK landline number
        val result2 = form.bind(Map(fieldName -> "+12987389247")) // fictional US mobile number
        val result3 = form.bind(Map(fieldName -> "(212) 555-0142")) // fictional US landline number

        Seq(result1, result2, result3).map(_.hasErrors) mustEqual Seq(true, true, true)
      }
    }
  }
}
