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

import connectors.{AddressLookupConnector, UserAnswersConnector}
import controllers.actions.*
import models.{FinalCheckMode, Mode}
import pages.contactDetails.*
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.contactDetails.StartAddressLookupJourneyHelper

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class AddressLookupController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    requireCbam: CbamEoriRequiredAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    addressLookupConnector: AddressLookupConnector,
    startJourneyHelper: StartAddressLookupJourneyHelper,
    val controllerComponents: MessagesControllerComponents
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  def initialise(mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      val addressLookupRequest = startJourneyHelper.createRequest(mode)
      addressLookupConnector.initialiseJourney(addressLookupRequest).value.map {
        case Left(error)        =>
          logger.warn(s"[AddressLookupController][initialise] Unable to initialise address lookup journey: $error")
          Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
        case Right(redirectUrl) =>
          Redirect(redirectUrl)
      }
    }

  def getAddress(id: String, mode: Mode): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      addressLookupConnector.getAddress(id).value.flatMap {
        case Left(error)                  =>
          logger.warn(s"[AddressLookupController][getAddress] Unable to get confirmed address: $error")
          Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
        case Right(addressLookupResponse) =>
          for {
            updatedAnswers <- Future.fromTry(request.userAnswers.set(AddressPage, addressLookupResponse.address))
            _              <- userAnswersConnector.set(updatedAnswers)
          } yield mode match {
            case FinalCheckMode => Redirect(controllers.routes.CheckAndSubmitController.onPageLoad())
            case _              => Redirect(routes.CheckContactDetailsController.onPageLoad())
          }
      }
    }
}
