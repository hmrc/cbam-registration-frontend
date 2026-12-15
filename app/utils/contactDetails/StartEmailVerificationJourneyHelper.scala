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
import play.api.i18n.{Lang, Messages, MessagesApi, MessagesImpl}

import java.net.URLEncoder
import javax.inject.Inject

class StartEmailVerificationJourneyHelper @Inject() (
    config: FrontendAppConfig
)(implicit messagesApi: MessagesApi) {

  def createRequest(
      credId: String,
      emailAddress: String,
      mode: Mode
  )(implicit messages: Messages): EmailVerificationRequest = {
    val language: String = messages.lang.code

    val enterEmailAddressPageUrl: String =
      s"${config.host}${controllers.contactDetails.routes.EmailAddressController.onPageLoad(mode).url}"

    val continueUrl: String =
      s"${config.host}${controllers.contactDetails.routes.EmailVerificationResultController.onPageLoad(mode).url}"

    val emailModel: EmailModel = EmailModel(
      address = emailAddress,
      enterUrl = enterEmailAddressPageUrl
    )

    val eng: Messages = MessagesImpl(Lang("en"), messagesApi)
    val wel: Messages = MessagesImpl(Lang("cy"), messagesApi)

    val labels: Labels = Labels(
      cy = LanguageInfo(
        pageTitle = wel.messages("service.name"),
        userFacingServiceName = wel.messages("emailVerification.signature")
      ),
      en = LanguageInfo(
        pageTitle = eng.messages("service.name"),
        userFacingServiceName = eng.messages("emailVerification.signature")
      )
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
