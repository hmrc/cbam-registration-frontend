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

package models.emailVerification

import base.SpecBase

class EmailVerificationStatusResponseSpec extends SpecBase {

  ".isVerified" must {
    "return true" when {
      "the list contains the email with verified = true" in {
        emailVerificationStatusResponse.isVerified(testEmail) mustBe true
      }

      "the list contains the email with verified = true, ignoring case, even if there is a separate record with verified = false" in {
        val emailVerificationStatusResponse = EmailVerificationStatusResponse(
          emails = List(
            EmailVerificationDetails(testEmail, verified = true, locked = false),
            EmailVerificationDetails(testEmail, verified = false, locked = false),
            EmailVerificationDetails(testEmail2, verified = false, locked = true)
          )
        )
        emailVerificationStatusResponse.isVerified("John.Doe@example.com") mustBe true
      }
    }

    "return false" when {
      "the list is empty" in {
        emailVerificationStatusResponse.copy(emails = List.empty).isVerified(testEmail) mustBe false
      }

      "the list is non-empty but does not contain the email address" in {
        emailVerificationStatusResponse.copy(emails = List.empty).isVerified("test@example.com") mustBe false
      }

      "the list contains the email and verified = false" in {
        emailVerificationStatusResponseAllUnverified.isVerified(testEmail) mustBe false
      }

      "the list contains multiple records for the email with verified = false, ignoring case" in {
        val emailVerificationStatusResponse = EmailVerificationStatusResponse(
          emails = List(
            EmailVerificationDetails(testEmail, verified = false, locked = true),
            EmailVerificationDetails(testEmail, verified = false, locked = false),
            EmailVerificationDetails(testEmail2, verified = false, locked = true)
          )
        )
        emailVerificationStatusResponse.isVerified("John.Doe@example.com") mustBe false
      }
    }
  }

  ".isLocked" must {
    "return true" when {
      "the list contains the email with locked = true" in {
        emailVerificationStatusResponse.isLocked(testEmail2) mustBe true
      }

      "the list contains the email with locked = true, ignoring case, even if there is a separate record with locked = false" in {
        val emailVerificationStatusResponse = EmailVerificationStatusResponse(
          emails = List(
            EmailVerificationDetails(testEmail, verified = true, locked = false),
            EmailVerificationDetails(testEmail2, verified = false, locked = false),
            EmailVerificationDetails("Jane.Doe@example.com", verified = false, locked = true)
          )
        )
        emailVerificationStatusResponse.isLocked(testEmail2) mustBe true
      }
    }

    "return false" when {
      "the list is empty" in {
        emailVerificationStatusResponse.copy(emails = List.empty).isLocked(testEmail) mustBe false
      }

      "the list is non-empty but does not contain the email address" in {
        emailVerificationStatusResponse.copy(emails = List.empty).isLocked("test@example.com") mustBe false
      }

      "the list contains the email and locked = false" in {
        emailVerificationStatusResponse.isLocked(testEmail) mustBe false
      }

      "the list contains multiple records for the email with locked = false, ignoring case" in {
        val emailVerificationStatusResponse = EmailVerificationStatusResponse(
          emails = List(
            EmailVerificationDetails(testEmail, verified = false, locked = true),
            EmailVerificationDetails(testEmail2, verified = true, locked = false),
            EmailVerificationDetails(testEmail2, verified = false, locked = false)
          )
        )
        emailVerificationStatusResponse.isLocked("JANE.DOE@example.com") mustBe false
      }
    }
  }
}
