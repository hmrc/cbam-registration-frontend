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

import connectors.UserAnswersConnector
import controllers.actions.*
import forms.contactDetails.SavedContactDetailsFormProvider
import models.{Address, NormalMode, UserAnswers}
import pages.contactDetails.*
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.*
import services.CountryService
import testonly.SavedContactDetailsService
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.contactDetails.SavedContactDetailsHelper
import views.html.contactDetails.SavedContactDetailsView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}
import scala.util.Success

class SavedContactDetailsController @Inject() (
    override val messagesApi: MessagesApi,
    userAnswersConnector: UserAnswersConnector,
    identify: IdentifierAction,
    requireCbam: CbamEoriRequiredAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    helper: SavedContactDetailsHelper,
    savedContactDetailsService: SavedContactDetailsService,
    countryService: CountryService,
    formProvider: SavedContactDetailsFormProvider,
    val controllerComponents: MessagesControllerComponents,
    view: SavedContactDetailsView
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport
    with Logging {

  private val form = formProvider()

  def onPageLoad(): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      val eori = request.cbamEori.get
      // TODO: Retrieve contact details from API
      savedContactDetailsService.getOrganisationContactDetails(eori).value.map {
        case Left(error)               =>
          logger.warn(s"[SavedContactDetailsController][onPageLoad] Unable to retrieve contact details: $error")
          Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
        case Right(contactInformation) =>
          countryService.getCountryName(contactInformation.countryCode) match {
            case None              =>
              logger.warn(
                "[SavedContactDetailsController][onPageLoad] Unable to display contact details - country name not found for country code"
              )
              Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
            case Some(countryName) =>
              val preparedForm = request.userAnswers.get(SavedContactDetailsPage) match {
                case None        => form
                case Some(value) => form.fill(value)
              }
              val summaryList  = helper.getSummaryList(
                contactInformation.emailAddress,
                contactInformation.telephoneNumber,
                contactInformation.toAddress(countryName)
              )
              Ok(view(preparedForm, summaryList))
          }
      }
    }

  def onSubmit(): Action[AnyContent] =
    (identify andThen requireCbam andThen getData andThen requireData).async { implicit request =>
      val eori = request.cbamEori.get
      // TODO: Retrieve contact details from API
      savedContactDetailsService.getOrganisationContactDetails(eori).value.flatMap {
        case Left(error)               =>
          logger.warn(s"[SavedContactDetailsController][onPageLoad] Unable to retrieve contact details: $error")
          Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
        case Right(contactInformation) =>
          countryService.getCountryName(contactInformation.countryCode) match {
            case None              =>
              logger.warn(
                "[SavedContactDetailsController][onPageLoad] Unable to display contact details - country name not found for country code"
              )
              Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
            case Some(countryName) =>
              form
                .bindFromRequest()
                .fold(
                  formWithErrors => {
                    val summaryList = helper.getSummaryList(
                      contactInformation.emailAddress,
                      contactInformation.telephoneNumber,
                      contactInformation.toAddress(countryName)
                    )
                    Future.successful(BadRequest(view(formWithErrors, summaryList)))
                  },
                  value =>
                    saveAnswersAndRedirect(
                      value,
                      request.userAnswers,
                      contactInformation.emailAddress,
                      contactInformation.telephoneNumber,
                      contactInformation.toAddress(countryName)
                    )
                )
          }
      }
    }

  private def saveAnswersAndRedirect(
      pageAnswer: Boolean,
      userAnswers: UserAnswers,
      email: String,
      maybePhone: Option[String],
      address: Address
  )(implicit hc: HeaderCarrier): Future[Result] =
    if (pageAnswer) {
      for {
        updatedAnswers1 <- Future.fromTry(userAnswers.set(SavedContactDetailsPage, pageAnswer))
        updatedAnswers2 <- Future.fromTry(updatedAnswers1.set(EmailAddressPage, email))
        updatedAnswers3 <- Future.fromTry(updatedAnswers2.set(EmailVerifiedPage, true))
        updatedAnswers4 <- Future.fromTry(updatedAnswers3.set(HavePhonePage, maybePhone.isDefined))
        updatedAnswers5 <-
          Future.fromTry(
            maybePhone.fold(Success(updatedAnswers4))(phone => updatedAnswers4.set(PhoneNumberPage, phone))
          )
        updatedAnswers6 <- Future.fromTry(updatedAnswers5.set(AddressPage, address))
        _               <- userAnswersConnector.set(updatedAnswers6)
      } yield Redirect(Call("GET", "/todo-43"))
    } else {
      val changedFromYes = userAnswers.get(SavedContactDetailsPage).contains(true)
      for {
        answersWithPagesRemoved <-
          if (changedFromYes)
            Future.fromTry(
              userAnswers.remove(
                List(EmailAddressPage, EmailVerifiedPage, HavePhonePage, PhoneNumberPage, AddressPage)
              )
            )
          else Future.fromTry(Success(userAnswers))
        updatedAnswers          <- Future.fromTry(answersWithPagesRemoved.set(SavedContactDetailsPage, pageAnswer))
        _                       <- userAnswersConnector.set(updatedAnswers)
      } yield Redirect(routes.EmailAddressController.onPageLoad(NormalMode))
    }
}
