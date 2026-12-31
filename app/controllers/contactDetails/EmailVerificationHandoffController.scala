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

package controllers.contactDetails

import config.FrontendAppConfig
import connectors.{EmailVerificationConnector, UserAnswersConnector}
import controllers.actions.*
import models.errors.ApiError.UnauthorisedError
import models.{CheckMode, FinalCheckMode, Mode, NormalMode}
import pages.contactDetails.*
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.contactDetails.StartEmailVerificationJourneyHelper

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class EmailVerificationHandoffController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    requireCbam: CbamEoriRequiredAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    emailVerificationConnector: EmailVerificationConnector,
    startJourneyHelper: StartEmailVerificationJourneyHelper,
    config: FrontendAppConfig,
    val controllerComponents: MessagesControllerComponents
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  def onPageLoad(mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      request.userAnswers
        .get(EmailAddressPage)
        .fold {
          logger.warn("[EmailVerificationHandoffController][onPageLoad] No email address in user answers")
          Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
        } { emailAddress =>
          emailVerificationConnector.getEmailVerificationStatus(request.credId).value.flatMap {
            case Left(error)            =>
              logger.warn(
                s"[EmailVerificationHandoffController][onPageLoad] Unable to get email verification status: $error"
              )
              Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
            case Right(successResponse) =>
              if (successResponse.isVerified(emailAddress)) {
                for {
                  updatedAnswers <- Future.fromTry(request.userAnswers.set(EmailVerifiedPage, true))
                  _              <- userAnswersConnector.set(updatedAnswers)
                } yield mode match {
                  case NormalMode     => Redirect(routes.ContactByPhoneController.onPageLoad(NormalMode))
                  case CheckMode      => Redirect(routes.CheckContactDetailsController.onPageLoad())
                  case FinalCheckMode => Redirect(controllers.routes.CheckAndSubmitController.onPageLoad())
                }
              } else if (successResponse.isLocked(emailAddress)) {
                Future.successful(Redirect(controllers.contactDetails.routes.EmailRequestLimitController.onPageLoad()))
              } else {
                val emailVerificationRequest = startJourneyHelper.createRequest(request.credId, emailAddress, mode)
                emailVerificationConnector.startEmailVerification(emailVerificationRequest).value.map {
                  case Right(redirectUri)      =>
                    Redirect(s"${config.emailVerificationFrontendHost}${redirectUri.redirectUri}")
                  case Left(UnauthorisedError) =>
                    Redirect(controllers.contactDetails.routes.EmailRequestLimitController.onPageLoad())
                  case Left(error)             =>
                    logger.warn(
                      s"[EmailVerificationHandoffController][onPageLoad] Unable to start email verification journey: $error"
                    )
                    Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
                }
              }
          }
        }

    }
}
