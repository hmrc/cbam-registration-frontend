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

case class JourneyOptions(
    continueUrl: String,
    serviceHref: String,
    signOutHref: String,
    accessibilityFooterUrl: String,
    deskProServiceName: String,
    showPhaseBanner: Boolean,
    alphaPhase: Boolean,
    disableTranslations: Boolean,
    includeHMRCBranding: Boolean,
    ukMode: Boolean,
    selectPageConfig: SelectPageConfig,
    confirmPageConfig: Option[ConfirmPageConfig] = None,
    manualAddressEntryConfig: ManualAddressEntryConfig,
    timeoutConfig: TimeoutConfig,
    pageHeadingStyle: String
)

object JourneyOptions {
  implicit val format: OFormat[JourneyOptions] = Json.format[JourneyOptions]
}

case class SelectPageConfig(
    showNoneOfTheseOption: Boolean
)

object SelectPageConfig {
  implicit val format: OFormat[SelectPageConfig] = Json.format[SelectPageConfig]
}

case class ConfirmPageConfig(
    showSearchAgainLink: Boolean,
    showSubHeadingAndInfo: Boolean,
    showChangeLink: Boolean,
    showConfirmChangeText: Boolean
)

object ConfirmPageConfig {
  implicit val format: OFormat[ConfirmPageConfig] = Json.format[ConfirmPageConfig]
}

case class ManualAddressEntryConfig(
    mandatoryFields: MandatoryFieldsConfigModel,
    showOrganisationName: Boolean
)

object ManualAddressEntryConfig {
  implicit val format: OFormat[ManualAddressEntryConfig] = Json.format[ManualAddressEntryConfig]
}

case class MandatoryFieldsConfigModel(
    addressLine1: Boolean,
    addressLine2: Boolean,
    addressLine3: Boolean,
    postcode: Boolean,
    town: Boolean
)

object MandatoryFieldsConfigModel {
  implicit val format: OFormat[MandatoryFieldsConfigModel] = Json.format[MandatoryFieldsConfigModel]
}

case class TimeoutConfig(
    timeoutAmount: Int,
    timeoutUrl: String
)

object TimeoutConfig {
  implicit val format: OFormat[TimeoutConfig] = Json.format[TimeoutConfig]
}
