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

package common

import models.emailVerification.*
import models.{Address, ContactInformation, Country, UserAnswers}
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.*

import java.time.{Clock, Instant, ZoneId}

trait TestData {

  val clock: Clock = Clock.fixed(Instant.ofEpochMilli(1718118467838L), ZoneId.of("UTC")) // 11 June 2024

  val testCredId: String = "cred0"
  val testEori: String   = "GB12345612345678"

  val testName: String         = "John Doe"
  val testJobTitle: String     = "Accountant"
  val testEmailAddress: String = "john.doe@example.com"

  val testEmail: String  = "john.doe@example.com"
  val testEmail2: String = "jane.doe@example.com"
  val testPhone: String  = "07123456789"

  val testContactInformation: ContactInformation =
    ContactInformation(
      streetAndNumber = "18 Arundel Mews",
      city = "Worthing",
      postalCode = Some("BN11 5RG"),
      countryCode = "GB",
      telephoneNumber = Some(testPhone),
      emailAddress = testEmail
    )

  val testAddress: Address = Address(
    lines = List("18 Arundel Mews", "Worthing"),
    postcode = Some("BN11 5RG"),
    country = Country("GB", "United Kingdom")
  )

  def emptyUserAnswers: UserAnswers = UserAnswers(testCredId, lastUpdated = Instant.now(clock))

  val emailVerificationStatusResponse: EmailVerificationStatusResponse =
    EmailVerificationStatusResponse(
      emails = List(
        EmailVerificationDetails(testEmail, verified = true, locked = false),
        EmailVerificationDetails(testEmail2, verified = false, locked = true)
      )
    )

  val emailVerificationStatusResponseAllUnverified: EmailVerificationStatusResponse =
    EmailVerificationStatusResponse(
      emails = List(
        EmailVerificationDetails(testEmail, verified = false, locked = false)
      )
    )

  val testEmailVerificationRequest: EmailVerificationRequest =
    EmailVerificationRequest(
      credId = testCredId,
      continueUrl = "/test-continue-url",
      origin = "test-signature",
      deskproServiceName = "cbam-registration-frontend",
      accessibilityStatementUrl = "/test-accessibility-url",
      backUrl = "/test-back-url",
      email = EmailModel(address = testEmail, enterUrl = "/test-enter-url"),
      labels = Labels(
        LanguageInfo("test-service-name", "test-signature"),
        LanguageInfo("test-service-name", "test-signature")
      ),
      lang = "en",
      useNewGovUkServiceNavigation = true
    )

  val testEmailVerificationRedirectUri = RedirectUri(
    redirectUri =
      "/email-verification/journey/98fe3788-2d39-409c-b400-8f86ed1634ea?continueUrl=/cbam/registration/email-verification-result&origin=cbam&service=cbam-registration-frontend"
  )

  val testSummaryList: SummaryList = SummaryList(
    Seq(
      SummaryListRow(
        Key(Text("Question")),
        Value(Text("Answer")),
        actions = Some(Actions(items = Seq(ActionItem(content = Text("Change")))))
      )
    )
  )

  val testSummaryListNoActions: SummaryList = SummaryList(
    Seq(
      SummaryListRow(
        Key(Text("Key")),
        Value(Text("Value"))
      )
    )
  )

}
