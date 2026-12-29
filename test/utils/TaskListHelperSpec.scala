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

package utils

import base.SpecBase
import models.{NormalMode, UserAnswers}
import pages.contactDetails.*
import pages.{ImportWeightPage, SectorsToImportPage, TotalValueImportedPage}
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.tasklist.{TaskList, TaskListItem, TaskListItemStatus, TaskListItemTitle}
import viewmodels.govuk.all.{FluentTag, HintViewModel, TagViewModel}

class TaskListHelperSpec extends SpecBase {

  val helper = new TaskListHelper

  implicit val messages: Messages = messages(app)

  ".createTaskList" must {

    "return the task list with 'Review and submit' unavailable" when {
      "import details and contact details are both incomplete" in {
        val expectedTaskList = TaskList(
          Seq(
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add CBAM import details")),
              hint = None,
              status = TaskListItemStatus(tag = Some(TagViewModel(Text("Incomplete")).blue())),
              href = Some(controllers.importDetails.routes.TotalValueImportedController.onPageLoad(NormalMode).url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add contact details")),
              hint = Some(
                HintViewModel(
                  Text("We need the contact details of the person who will manage your organisation’s CBAM compliance")
                )
              ),
              status = TaskListItemStatus(tag = Some(TagViewModel(Text("Incomplete")).blue())),
              href = Some(controllers.contactDetails.routes.ContactNameController.onPageLoad(NormalMode).url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Review and submit")),
              hint = Some(HintViewModel(Text("Check your answers before submitting your registration"))),
              status = TaskListItemStatus(
                content = Text("Cannot start yet"),
                classes = "govuk-task-list__status--cannot-start-yet"
              ),
              href = None
            )
          )
        )

        helper.createTaskList(emptyUserAnswers) mustBe expectedTaskList
      }

      "only import details are complete" in {
        val userAnswers: UserAnswers = emptyUserAnswers
          .withPage(TotalValueImportedPage, BigDecimal(63000))
          .withPage(SectorsToImportPage, List("Hydrogen", "Iron and steel"))
          .withPage(ImportWeightPage("hydrogen"), BigDecimal(1.234567))
          .withPage(ImportWeightPage("iron-and-steel"), BigDecimal(233332))

        val expectedTaskList = TaskList(
          Seq(
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add CBAM import details")),
              hint = None,
              status = TaskListItemStatus(content = Text("Completed")),
              href = Some(controllers.importDetails.routes.CheckImportDetailsController.onPageLoad().url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add contact details")),
              hint = Some(
                HintViewModel(
                  Text("We need the contact details of the person who will manage your organisation’s CBAM compliance")
                )
              ),
              status = TaskListItemStatus(tag = Some(TagViewModel(Text("Incomplete")).blue())),
              href = Some(controllers.contactDetails.routes.ContactNameController.onPageLoad(NormalMode).url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Review and submit")),
              hint = Some(HintViewModel(Text("Check your answers before submitting your registration"))),
              status = TaskListItemStatus(
                content = Text("Cannot start yet"),
                classes = "govuk-task-list__status--cannot-start-yet"
              ),
              href = None
            )
          )
        )

        helper.createTaskList(userAnswers) mustBe expectedTaskList
      }

      "only contact details are complete" in {
        val userAnswers: UserAnswers = emptyUserAnswers
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)
          .withPage(PhoneNumberPage, testPhone)
          .withPage(AddressPage, testAddress)

        val expectedTaskList = TaskList(
          Seq(
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add CBAM import details")),
              hint = None,
              status = TaskListItemStatus(tag = Some(TagViewModel(Text("Incomplete")).blue())),
              href = Some(controllers.importDetails.routes.TotalValueImportedController.onPageLoad(NormalMode).url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add contact details")),
              hint = Some(
                HintViewModel(
                  Text("We need the contact details of the person who will manage your organisation’s CBAM compliance")
                )
              ),
              status = TaskListItemStatus(content = Text("Completed")),
              href = Some(controllers.contactDetails.routes.CheckContactDetailsController.onPageLoad().url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Review and submit")),
              hint = Some(HintViewModel(Text("Check your answers before submitting your registration"))),
              status = TaskListItemStatus(
                content = Text("Cannot start yet"),
                classes = "govuk-task-list__status--cannot-start-yet"
              ),
              href = None
            )
          )
        )

        helper.createTaskList(userAnswers) mustBe expectedTaskList
      }
    }

    "return the task list with 'Review and submit' available" when {
      "import details and contact details are both complete" in {
        val userAnswers: UserAnswers = emptyUserAnswers
          .withPage(TotalValueImportedPage, BigDecimal(63000))
          .withPage(SectorsToImportPage, List("Hydrogen", "Iron and steel"))
          .withPage(ImportWeightPage("hydrogen"), BigDecimal(1.234567))
          .withPage(ImportWeightPage("iron-and-steel"), BigDecimal(233332))
          .withPage(ContactNamePage, testName)
          .withPage(JobTitlePage, testJobTitle)
          .withPage(EmailAddressPage, testEmail)
          .withPage(EmailVerifiedPage, true)
          .withPage(ContactByPhonePage, true)
          .withPage(PhoneNumberPage, testPhone)
          .withPage(AddressPage, testAddress)

        val expectedTaskList = TaskList(
          Seq(
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add CBAM import details")),
              hint = None,
              status = TaskListItemStatus(content = Text("Completed")),
              href = Some(controllers.importDetails.routes.CheckImportDetailsController.onPageLoad().url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Add contact details")),
              hint = Some(
                HintViewModel(
                  Text("We need the contact details of the person who will manage your organisation’s CBAM compliance")
                )
              ),
              status = TaskListItemStatus(content = Text("Completed")),
              href = Some(controllers.contactDetails.routes.CheckContactDetailsController.onPageLoad().url)
            ),
            TaskListItem(
              title = TaskListItemTitle(content = Text("Review and submit")),
              hint = Some(HintViewModel(Text("Check your answers before submitting your registration"))),
              status = TaskListItemStatus(tag = Some(TagViewModel(Text("Incomplete")).blue())),
              href = Some(controllers.routes.CheckAndSubmitController.onPageLoad().url)
            )
          )
        )

        helper.createTaskList(userAnswers) mustBe expectedTaskList
      }
    }
  }
}
