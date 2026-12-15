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

import play.api.libs.json.{Json, OFormat}

case class EmailVerificationStatusResponse(
    emails: List[EmailVerificationDetails]
) {
  def isVerified(emailAddress: String): Boolean =
    emails.exists(email => email.emailAddress.equalsIgnoreCase(emailAddress) && email.verified)

  def isLocked(emailAddress: String): Boolean =
    emails.exists(email => email.emailAddress.equalsIgnoreCase(emailAddress) && email.locked)
}

object EmailVerificationStatusResponse {
  implicit val format: OFormat[EmailVerificationStatusResponse] = Json.format[EmailVerificationStatusResponse]
}

case class EmailVerificationDetails(
    emailAddress: String,
    verified: Boolean,
    locked: Boolean
)

object EmailVerificationDetails {
  implicit val format: OFormat[EmailVerificationDetails] = Json.format[EmailVerificationDetails]
}
