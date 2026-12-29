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

import base.SpecBase
import models.{CheckMode, FinalCheckMode, UserAnswers}
import pages.contactDetails.*
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{ActionItem, SummaryList}

class CheckContactDetailsHelperSpec extends SpecBase {

  val helper = new CheckContactDetailsHelper

  implicit val messages: Messages = messages(app)

  private val completeAnswers: UserAnswers = emptyUserAnswers
    .withPage(ContactNamePage, testName)
    .withPage(JobTitlePage, testJobTitle)
    .withPage(EmailAddressPage, testEmail)
    .withPage(EmailVerifiedPage, true)
    .withPage(ContactByPhonePage, true)
    .withPage(PhoneNumberPage, testPhone)
    .withPage(AddressPage, testAddress)

  ".getSummaryList" must {

    "return None" when {
      "required answers are missing" in {
        val userAnswers1 = emptyUserAnswers
          .withPage(ContactNamePage, testName)

        val userAnswers2 = emptyUserAnswers
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)

        val userAnswers3 = emptyUserAnswers
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)

        val userAnswers4 = emptyUserAnswers
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)

        val userAnswers5 = emptyUserAnswers
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)
          .withPage(PhoneNumberPage, testPhone)

        val userAnswers6 = emptyUserAnswers
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)
          .withPage(AddressPage, testAddress)

        (for {
          userAnswers  <-
            Seq(emptyUserAnswers, userAnswers1, userAnswers2, userAnswers3, userAnswers4, userAnswers5, userAnswers6)
          isFinalCheck <- Seq(true, false)
        } yield (userAnswers, isFinalCheck))
          .foreach { (userAnswers, isFinalCheck) =>
            helper.getSummaryList(userAnswers, isFinalCheck) mustBe None
          }
      }

      "the email address is not verified" in {
        (for {
          userAnswers  <-
            Seq(completeAnswers.withoutPage(EmailVerifiedPage), completeAnswers.withPage(EmailVerifiedPage, false))
          isFinalCheck <- Seq(true, false)
        } yield (userAnswers, isFinalCheck))
          .foreach { (userAnswers, isFinalCheck) =>
            helper.getSummaryList(userAnswers, isFinalCheck) mustBe None
          }
      }
    }

    "return a summary list" when {
      "phone number is present" in {
        val expectedKeys =
          List("Name", "Job title", "Email address", "Can we contact you by phone?", "Phone number", "Address")

        val expectedValues = List(testName, testJobTitle, testEmail, "Yes", testPhone, testAddress.htmlString)

        def expectedActions(isFinalCheck: Boolean): Seq[ActionItem] = Seq(
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.ContactNameController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.ContactNameController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("name")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.JobTitleController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.JobTitleController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("job title")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.EmailAddressController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.EmailAddressController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("email address")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck)
                controllers.contactDetails.routes.ContactByPhoneController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.ContactByPhoneController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("whether we can contact you by phone")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.PhoneNumberController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.PhoneNumberController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("phone number")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.AddressLookupController.initialise(FinalCheckMode).url
              else controllers.contactDetails.routes.AddressLookupController.initialise(CheckMode).url,
            visuallyHiddenText = Some("address")
          )
        )

        Seq(true, false).foreach { isFinalCheck =>
          val summaryList: SummaryList = helper
            .getSummaryList(completeAnswers, isFinalCheck)
            .getOrElse(fail("Expected a summary list to be returned"))

          summaryList.rows.map(_.key.content.asHtml.toString)   mustBe expectedKeys
          summaryList.rows.map(_.value.content.asHtml.toString) mustBe expectedValues
          summaryList.rows.map(_.actions.get.items.head)        mustBe expectedActions(isFinalCheck)
        }
      }

      "phone number is absent" in {
        val userAnswers = completeAnswers
          .withPage(ContactByPhonePage, false)
          .withoutPage(PhoneNumberPage)

        val expectedKeys =
          List("Name", "Job title", "Email address", "Can we contact you by phone?", "Address")

        val expectedValues = List(testName, testJobTitle, testEmail, "No", testAddress.htmlString)

        def expectedActions(isFinalCheck: Boolean): Seq[ActionItem] = Seq(
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.ContactNameController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.ContactNameController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("name")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.JobTitleController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.JobTitleController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("job title")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.EmailAddressController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.EmailAddressController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("email address")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck)
                controllers.contactDetails.routes.ContactByPhoneController.onPageLoad(FinalCheckMode).url
              else controllers.contactDetails.routes.ContactByPhoneController.onPageLoad(CheckMode).url,
            visuallyHiddenText = Some("whether we can contact you by phone")
          ),
          ActionItem(
            content = Text("Change"),
            href =
              if (isFinalCheck) controllers.contactDetails.routes.AddressLookupController.initialise(FinalCheckMode).url
              else controllers.contactDetails.routes.AddressLookupController.initialise(CheckMode).url,
            visuallyHiddenText = Some("address")
          )
        )

        Seq(true, false).foreach { isFinalCheck =>
          val summaryList: SummaryList = helper
            .getSummaryList(userAnswers, isFinalCheck)
            .getOrElse(fail("Expected a summary list to be returned"))

          summaryList.rows.map(_.key.content.asHtml.toString)   mustBe expectedKeys
          summaryList.rows.map(_.value.content.asHtml.toString) mustBe expectedValues
          summaryList.rows.map(_.actions.get.items.head)        mustBe expectedActions(isFinalCheck)
        }
      }
    }
  }
}
