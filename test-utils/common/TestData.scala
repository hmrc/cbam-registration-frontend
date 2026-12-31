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

import models.addressLookup.*
import models.emailVerification.*
import models.{Address, CDSResponseDetail, ContactInformation, Country, RegistrationDetails, UserAnswers}
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.*
import uk.gov.hmrc.govukfrontend.views.viewmodels.tasklist.{TaskList, TaskListItem, TaskListItemStatus, TaskListItemTitle}
import viewmodels.govuk.all.{HintViewModel, TagViewModel}
import viewmodels.importDetails.CheckImportDetailsViewModel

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

  val testCdsResponse: CDSResponseDetail = CDSResponseDetail(
    CDSFullName = "Michaelsoft Binbows",
    contactInformation = testContactInformation
  )

  val testSectorList: List[String] = List("Aluminium", "Cement", "Fertiliser", "Hydrogen", "Iron and steel")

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

  val testJourneyId: String = "bed4bd24-72da-42a7-9338-f43431b7ed72"

  val testAddressLookupRedirectUrl: String = s"http://localhost:9028/lookup-address/$testJourneyId/begin"

  val testAddressLookupResponse: AddressLookupResponse =
    AddressLookupResponse(auditRef = testJourneyId, address = testAddress)

  val testLanguageLabels: LanguageLabels =
    LanguageLabels(
      appLevelLabels = AppLevelLabels(
        navTitle = Some("service.name"),
        phaseBannerHtml = Some(
          """address.phaseBanner.text <a class="govuk-link" href="/test-feedback-url" target="_blank">address.phaseBanner.linkText</a>."""
        )
      ),
      selectPageLabels = SelectPageLabels(
        title = Some("address.choose.title"),
        heading = Some("address.choose.heading")
      ),
      lookupPageLabels = LookupPageLabels(
        title = Some("address.find.title"),
        heading = Some("address.find.heading")
      ),
      editPageLabels = EditPageLabels(
        title = Some("address.edit.title"),
        heading = Some("address.edit.heading")
      ),
      confirmPageLabels = ConfirmPageLabels(
        title = Some("address.review.title"),
        heading = Some("address.review.heading"),
        submitLabel = Some("site.continue")
      ),
      countryPickerLabels = CountryPickerPageLabels(
        title = Some("address.countryPicker.title"),
        heading = Some("address.countryPicker.heading")
      ),
      international = InternationalLanguageLabels(
        editPageLabels = InternationalEditPageLabels(
          title = Some("address.edit.title"),
          heading = Some("address.edit.heading"),
          postcodeLabel = Some("address.edit.postcode.international")
        ),
        confirmPageLabels = InternationalConfirmPageLabels(
          title = Some("address.review.title"),
          heading = Some("address.review.heading"),
          submitLabel = Some("site.continue")
        )
      )
    )

  val testJourneyOptions: JourneyOptions =
    JourneyOptions(
      continueUrl = "/test-continue-url",
      serviceHref = "/test-service-href",
      signOutHref = "/test-sign-out-href",
      accessibilityFooterUrl = "/test-accessibility-url",
      deskProServiceName = "cbam-registration-frontend",
      showPhaseBanner = true,
      alphaPhase = true,
      disableTranslations = false,
      includeHMRCBranding = false,
      ukMode = false,
      selectPageConfig = SelectPageConfig(showNoneOfTheseOption = true),
      manualAddressEntryConfig = ManualAddressEntryConfig(
        mandatoryFields = MandatoryFieldsConfigModel(
          addressLine1 = true,
          addressLine2 = false,
          addressLine3 = false,
          postcode = false,
          town = true
        ),
        showOrganisationName = false
      ),
      timeoutConfig = TimeoutConfig(
        timeoutAmount = 900,
        timeoutUrl = "/test-timeout-url"
      ),
      pageHeadingStyle = "govuk-heading-l"
    )

  val testAddressLookupRequest: AddressLookupRequest =
    AddressLookupRequest(
      version = 2,
      options = testJourneyOptions,
      labels = JourneyLabels(
        en = testLanguageLabels,
        cy = testLanguageLabels
      )
    )

  def summaryList(content: Seq[(String, String)]): SummaryList = {
    val rows: Seq[SummaryListRow] = content.map { (keyText, valueText) =>
      SummaryListRow(
        Key(Text(keyText)),
        Value(Text(valueText)),
        actions = Some(Actions(items = Seq(ActionItem(content = Text("Change")))))
      )
    }
    SummaryList(rows)
  }

  val testSummaryList: SummaryList = summaryList(Seq(("Question", "Answer")))

  val testSummaryListNoActions: SummaryList = SummaryList(
    Seq(
      SummaryListRow(
        Key(Text("Key")),
        Value(Text("Value"))
      )
    )
  )

  val testCheckImportDetailsViewModel: CheckImportDetailsViewModel =
    CheckImportDetailsViewModel(
      totalValueSummaryList = summaryList(Seq(("Total value", "£10,000"))),
      sectorsSummaryList = summaryList(Seq(("Sectors", "Aluminium<br>Hydrogen"))),
      estimatedWeightsSummaryList = summaryList(Seq(("Aluminium", "1,234.56kg"), ("Hydrogen", "88kg"))),
      liabilityStartDate = "11 June 2024",
      liabilityEndDate = "11 June 2025"
    )

  val testTaskList: TaskList = TaskList(
    Seq(
      TaskListItem(
        title = TaskListItemTitle(content = Text("Task 1")),
        hint = None,
        status = TaskListItemStatus(content = Text("Completed")),
        href = Some("/task-list-item-1")
      ),
      TaskListItem(
        title = TaskListItemTitle(content = Text("Task 2")),
        hint = Some(HintViewModel(Text("Task 2 hint"))),
        status = TaskListItemStatus(tag = Some(TagViewModel(Text("Incomplete")))),
        href = Some("/task-list-item-2")
      ),
      TaskListItem(
        title = TaskListItemTitle(content = Text("Task 3")),
        hint = Some(HintViewModel(Text("Task 3 hint"))),
        status = TaskListItemStatus(content = Text("Cannot start yet")),
        href = None
      )
    )
  )

  val testRegistrationDetails = RegistrationDetails("ABCDE1234567890")
}
