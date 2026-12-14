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
import org.scalacheck.Gen
import play.api.data.FormError

class EmailAddressFormProviderSpec extends StringFieldBehaviours {

  val requiredKey = "emailAddress.error.required"
  val invalidKey  = "emailAddress.error.invalid"

  val form = new EmailAddressFormProvider()()

  ".value" must {

    val fieldName = "value"

    behave like fieldThatBindsValidData(
      form,
      fieldName,
      Gen.oneOf("name@example.com", "first.last@sub.example.co.uk", "a+tag@example.org", "user_1@domain")
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )

    "trim whitespace around a valid email address" in {
      val result = form.bind(Map(fieldName -> "  name@example.com  "))
      result.value  mustBe Some("name@example.com")
      result.errors mustBe empty
    }

    Seq(
      "name",
      "name@",
      "name@@example.com",
      "name@example..com",
      "name@-example.com",
      "name@example-.com",
      "name with space@example.com",
      "name@exa mple.com",
      s"${"a" * 64}@example.com"
    ).foreach { invalid =>
      s"not bind the invalid email address '$invalid'" in {
        val result = form.bind(Map(fieldName -> invalid))
        result.errors mustEqual Seq(FormError(fieldName, invalidKey, Seq(EmailAddressFormProvider.emailRegex)))
      }
    }
  }
}
