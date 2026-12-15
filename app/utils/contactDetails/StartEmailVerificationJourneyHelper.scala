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
import models.emailVerification.*
import play.api.i18n.Messages

import java.net.URLEncoder
import javax.inject.Inject

class StartEmailVerificationJourneyHelper @Inject() (
    config: FrontendAppConfig
) {

  def createRequest(
      credId: String,
      emailAddress: String,
      mode: Mode
  )(implicit messages: Messages): EmailVerificationRequest = {
    val language: String = messages.lang.code

    val enterEmailAddressPageUrl: String =
      s"${config.host}${controllers.contactDetails.routes.EmailAddressController.onPageLoad(mode)}"

    val continueUrl: String =
      s"${config.host}${controllers.contactDetails.routes.EmailVerificationResultController.onPageLoad(mode)}"

    val emailModel: EmailModel = EmailModel(
      address = emailAddress,
      enterUrl = enterEmailAddressPageUrl
    )

    val languageInfo: LanguageInfo = LanguageInfo(
      pageTitle = messages("service.name"),
      userFacingServiceName = messages("emailVerification.signature")
    )

    val labels: Labels = Labels(
      cy = languageInfo,
      en = languageInfo
    )

    EmailVerificationRequest(
      credId = credId,
      continueUrl = continueUrl,
      origin = URLEncoder.encode(messages("emailVerification.signature"), "utf-8"),
      deskproServiceName = "cbam-registration-frontend",
      accessibilityStatementUrl = config.accessibilityStatementUrl,
      backUrl = enterEmailAddressPageUrl,
      email = emailModel,
      labels = labels,
      lang = language,
      useNewGovUkServiceNavigation = true
    )
  }

}
