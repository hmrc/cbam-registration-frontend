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

package models.addressLookup

import play.api.libs.json.{Json, OFormat}

case class JourneyLabels(
    en: LanguageLabels,
    cy: LanguageLabels
)

object JourneyLabels {
  implicit val format: OFormat[JourneyLabels] = Json.format[JourneyLabels]
}

case class LanguageLabels(
    appLevelLabels: AppLevelLabels,
    selectPageLabels: SelectPageLabels,
    lookupPageLabels: LookupPageLabels,
    editPageLabels: EditPageLabels,
    confirmPageLabels: ConfirmPageLabels,
    countryPickerLabels: CountryPickerPageLabels,
    international: InternationalLanguageLabels
)

object LanguageLabels {
  implicit val format: OFormat[LanguageLabels] = Json.format[LanguageLabels]
}

case class AppLevelLabels(navTitle: Option[String] = None, phaseBannerHtml: Option[String] = None)

object AppLevelLabels {
  implicit val format: OFormat[AppLevelLabels] = Json.format[AppLevelLabels]
}

case class SelectPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    headingWithPostcode: Option[String] = None,
    proposalListLabel: Option[String] = None,
    submitLabel: Option[String] = None,
    searchAgainLinkText: Option[String] = None,
    editAddressLinkText: Option[String] = None
)

object SelectPageLabels {
  implicit val format: OFormat[SelectPageLabels] = Json.format[SelectPageLabels]
}

case class LookupPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    afterHeadingText: Option[String] = None,
    filterLabel: Option[String] = None,
    postcodeLabel: Option[String] = None,
    submitLabel: Option[String] = None,
    noResultsFoundMessage: Option[String] = None,
    resultLimitExceededMessage: Option[String] = None,
    manualAddressLinkText: Option[String] = None
)

object LookupPageLabels {
  implicit val format: OFormat[LookupPageLabels] = Json.format[LookupPageLabels]
}

case class EditPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    line1Label: Option[String] = None,
    line2Label: Option[String] = None,
    line3Label: Option[String] = None,
    townLabel: Option[String] = None,
    postcodeLabel: Option[String] = None,
    countryLabel: Option[String] = None,
    submitLabel: Option[String] = None,
    organisationLabel: Option[String] = None
)

object EditPageLabels {
  implicit val format: OFormat[EditPageLabels] = Json.format[EditPageLabels]
}

case class ConfirmPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    infoSubheading: Option[String] = None,
    infoMessage: Option[String] = None,
    submitLabel: Option[String] = None,
    searchAgainLinkText: Option[String] = None,
    changeLinkText: Option[String] = None,
    confirmChangeText: Option[String] = None
)

object ConfirmPageLabels {
  implicit val format: OFormat[ConfirmPageLabels] = Json.format[ConfirmPageLabels]
}

case class CountryPickerPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    countryLabel: Option[String] = None,
    afterHeadingText: Option[String] = None,
    submitLabel: Option[String] = None
)

object CountryPickerPageLabels {
  implicit val format: OFormat[CountryPickerPageLabels] = Json.format[CountryPickerPageLabels]
}

case class InternationalLanguageLabels(
    editPageLabels: InternationalEditPageLabels,
    confirmPageLabels: InternationalConfirmPageLabels
)

object InternationalLanguageLabels {
  implicit val format: OFormat[InternationalLanguageLabels] = Json.format[InternationalLanguageLabels]
}

case class InternationalEditPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    line1Label: Option[String] = None,
    line2Label: Option[String] = None,
    line3Label: Option[String] = None,
    townLabel: Option[String] = None,
    postcodeLabel: Option[String] = None,
    countryLabel: Option[String] = None,
    submitLabel: Option[String] = None,
    organisationLabel: Option[String] = None
)

object InternationalEditPageLabels {
  implicit val format: OFormat[InternationalEditPageLabels] = Json.format[InternationalEditPageLabels]
}

case class InternationalConfirmPageLabels(
    title: Option[String] = None,
    heading: Option[String] = None,
    infoSubheading: Option[String] = None,
    infoMessage: Option[String] = None,
    submitLabel: Option[String] = None,
    searchAgainLinkText: Option[String] = None,
    changeLinkText: Option[String] = None,
    confirmChangeText: Option[String] = None
)

object InternationalConfirmPageLabels {
  implicit val format: OFormat[InternationalConfirmPageLabels] = Json.format[InternationalConfirmPageLabels]
}
