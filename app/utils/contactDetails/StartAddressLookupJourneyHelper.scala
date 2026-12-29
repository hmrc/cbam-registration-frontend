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

package utils.contactDetails

import config.FrontendAppConfig
import models.Mode
import models.addressLookup.*
import play.api.i18n.{Lang, Messages, MessagesApi, MessagesImpl}
import play.api.mvc.RequestHeader

import javax.inject.Inject

class StartAddressLookupJourneyHelper @Inject() (
    config: FrontendAppConfig
)(implicit messagesApi: MessagesApi) {

  def createRequest(mode: Mode)(implicit request: RequestHeader): AddressLookupRequest = {

    val eng: Messages = MessagesImpl(Lang("en"), messagesApi)
    val wel: Messages = MessagesImpl(Lang("cy"), messagesApi)

    val journeyOptions = JourneyOptions(
      continueUrl = config.addressLookupContinueUrl(mode),
      serviceHref = config.loginContinueUrl,
      signOutHref = s"${config.host}${controllers.auth.routes.AuthController.signOut().url}",
      accessibilityFooterUrl = config.accessibilityStatementUrl,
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
        timeoutUrl = s"${config.host}${controllers.auth.routes.AuthController.signOutNoSurvey().url}"
      ),
      pageHeadingStyle = "govuk-heading-l"
    )

    def languageLabels(language: Messages): LanguageLabels =
      LanguageLabels(
        appLevelLabels = AppLevelLabels(
          navTitle = Some(language.messages("service.name")),
          phaseBannerHtml = Some(s"""${language.messages(
              "address.phaseBanner.text"
            )} <a class="govuk-link" href="${config.feedbackUrl}" target="_blank">${language.messages(
              "address.phaseBanner.linkText"
            )}</a>.""")
        ),
        selectPageLabels = SelectPageLabels(
          title = Some(language.messages("address.choose.title")),
          heading = Some(language.messages("address.choose.heading"))
        ),
        lookupPageLabels = LookupPageLabels(
          title = Some(language.messages("address.find.title")),
          heading = Some(language.messages("address.find.heading"))
        ),
        editPageLabels = EditPageLabels(
          title = Some(language.messages("address.edit.title")),
          heading = Some(language.messages("address.edit.heading"))
        ),
        confirmPageLabels = ConfirmPageLabels(
          title = Some(language.messages("address.review.title")),
          heading = Some(language.messages("address.review.heading")),
          submitLabel = Some(language.messages("site.continue"))
        ),
        countryPickerLabels = CountryPickerPageLabels(
          title = Some(language.messages("address.countryPicker.title")),
          heading = Some(language.messages("address.countryPicker.heading"))
        ),
        international = InternationalLanguageLabels(
          editPageLabels = InternationalEditPageLabels(
            title = Some(language.messages("address.edit.title")),
            heading = Some(language.messages("address.edit.heading")),
            postcodeLabel = Some(language.messages("address.edit.postcode.international"))
          ),
          confirmPageLabels = InternationalConfirmPageLabels(
            title = Some(language.messages("address.review.title")),
            heading = Some(language.messages("address.review.heading")),
            submitLabel = Some(language.messages("site.continue"))
          )
        )
      )

    AddressLookupRequest(
      version = 2,
      options = journeyOptions,
      labels = JourneyLabels(
        en = languageLabels(eng),
        cy = languageLabels(wel)
      )
    )
  }

}
