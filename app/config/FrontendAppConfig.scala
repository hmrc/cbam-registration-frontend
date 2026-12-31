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

package config

import com.google.inject.{Inject, Singleton}
import models.Mode
import play.api.Configuration
import play.api.i18n.Lang
import play.api.mvc.RequestHeader
import uk.gov.hmrc.play.bootstrap.config.ServicesConfig

@Singleton
class FrontendAppConfig @Inject() (configuration: Configuration, servicesConfig: ServicesConfig) {

  val host: String    = configuration.get[String]("host")
  val appName: String = configuration.get[String]("appName")

  private val cbamRegistrationBackendHost: String = servicesConfig.baseUrl("cbam-registration-backend")
  val cbamRegistrationBackendBaseUrl: String      = s"$cbamRegistrationBackendHost/cbam-registration-backend"

  private val contactHost                  = configuration.get[String]("contact-frontend.host")
  private val contactFormServiceIdentifier = "cbam-registration-frontend"

  def feedbackUrl(implicit request: RequestHeader): String =
    s"$contactHost/contact/beta-feedback?service=$contactFormServiceIdentifier&backUrl=${host + request.uri}"

  val loginUrl: String          = configuration.get[String]("urls.login")
  val loginContinueUrl: String  = configuration.get[String]("urls.loginContinue")
  val signOutUrl: String        = configuration.get[String]("urls.signOut")
  val serviceTimeoutUrl: String = configuration.get[String]("urls.serviceTimeout")
  val signInToStartUrl: String  = s"$signOutUrl?continue=$loginContinueUrl"

  private val exitSurveyBaseUrl: String = configuration.get[String]("feedback-frontend.host")
  val exitSurveyUrl: String             = s"$exitSurveyBaseUrl/feedback/cbam-registration-frontend?useServiceNavigation"

  val accessibilityStatementUrl: String =
    s"${configuration.get[String]("accessibility-statement.host")}${configuration.get[String]("accessibility-statement.url")}"

  val languageTranslationEnabled: Boolean = configuration.get[Boolean]("features.welsh-translation")
  val returnsServiceAvailable: Boolean    = configuration.get[Boolean]("features.returns-available")

  def languageMap: Map[String, Lang] = Map(
    "en" -> Lang("en"),
    "cy" -> Lang("cy")
  )

  val timeout: Int   = configuration.get[Int]("timeout-dialog.timeout")
  val countdown: Int = configuration.get[Int]("timeout-dialog.countdown")

  val cbamEnrolmentKey: String  = configuration.get[String]("enrolments.enrolmentKey.cbam")
  val cdsEnrolmentKey: String   = configuration.get[String]("enrolments.enrolmentKey.cds")
  val eoriIdentifierKey: String = configuration.get[String]("enrolments.identifierKey.eori")

  def userAnswersGetUrl(credId: String): String       = s"$cbamRegistrationBackendBaseUrl/user-answers/$credId"
  def userAnswersSetUrl: String                       = s"$cbamRegistrationBackendBaseUrl/user-answers"
  def userAnswersCreateUrl(credId: String): String    = s"$cbamRegistrationBackendBaseUrl/user-answers/create/$credId"
  def userAnswersDeleteUrl(credId: String): String    = s"$cbamRegistrationBackendBaseUrl/user-answers/delete/$credId"
  def userAnswersKeepAliveUrl(credId: String): String =
    s"$cbamRegistrationBackendBaseUrl/user-answers/keep-alive/$credId"
  def userAnswersClearAllUrl: String                  = s"$cbamRegistrationBackendBaseUrl/test-only/user-answers/clear-all"

  val sectorRetrievalUrl: String = s"$cbamRegistrationBackendBaseUrl/sector-information/sectors"

  private val emailVerificationStubEnabled: Boolean = configuration.get[Boolean]("features.email-verification-stub")
  private val addressLookupStubEnabled: Boolean     = configuration.get[Boolean]("features.address-lookup-stub")

  val emailVerificationFrontendHost: String = configuration.get[String]("email-verification-frontend.host")
  private val emailVerificationHost: String = servicesConfig.baseUrl("email-verification")
  private val cbamStubHost: String          = servicesConfig.baseUrl("cbam-stub")

  def getEmailVerificationStatusUrl(credId: String): String = {
    val host    = if (emailVerificationStubEnabled) cbamStubHost else emailVerificationHost
    val baseUrl = configuration.get[String]("microservice.services.email-verification.urls.getVerificationStatus")
    s"$host$baseUrl/$credId"
  }
  val startEmailVerificationJourneyUrl: String              =
    s"$emailVerificationHost${configuration.get[String]("microservice.services.email-verification.urls.startJourney")}"

  private val addressLookupFrontendHost: String = servicesConfig.baseUrl("address-lookup-frontend")

  def addressLookupContinueUrl(mode: Mode): String          =
    configuration.get[String](s"microservice.services.address-lookup-frontend.urls.continue$mode")
  def addressLookupInitialiseUrl: String                    = {
    val host = if (addressLookupStubEnabled) cbamStubHost else addressLookupFrontendHost
    s"$host${configuration.get[String]("microservice.services.address-lookup-frontend.urls.initialise")}"
  }
  def addressLookupGetAddressUrl(journeyId: String): String = {
    val host    = if (addressLookupStubEnabled) cbamStubHost else addressLookupFrontendHost
    val baseUrl = configuration.get[String]("microservice.services.address-lookup-frontend.urls.getAddress")
    s"$host$baseUrl?id=$journeyId"
  }
}
