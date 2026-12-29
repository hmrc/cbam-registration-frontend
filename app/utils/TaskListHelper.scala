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

import models.{NormalMode, UserAnswers}
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.tasklist.{TaskList, TaskListItem, TaskListItemStatus, TaskListItemTitle}
import viewmodels.govuk.all.{FluentTag, HintViewModel, TagViewModel}

class TaskListHelper {

  def createTaskList(userAnswers: UserAnswers)(implicit messages: Messages): TaskList = {
    val importDetailsComplete: Boolean  = userAnswers.importDetailsComplete
    val contactDetailsComplete: Boolean = userAnswers.contactDetailsComplete
    val detailsComplete: Boolean        = importDetailsComplete && contactDetailsComplete

    val importDetailsItem = TaskListItem(
      title = TaskListItemTitle(content = Text(messages("taskList.importDetails.title"))),
      status = if (importDetailsComplete) completed else incomplete,
      href =
        if (importDetailsComplete) Some(controllers.importDetails.routes.CheckImportDetailsController.onPageLoad().url)
        else Some(controllers.importDetails.routes.TotalValueImportedController.onPageLoad(NormalMode).url)
    )

    val contactDetailsItem = TaskListItem(
      title = TaskListItemTitle(content = Text(messages("taskList.contactDetails.title"))),
      hint = Some(HintViewModel(Text(messages("taskList.contactDetails.hint")))),
      status = if (contactDetailsComplete) completed else incomplete,
      href =
        if (contactDetailsComplete)
          Some(controllers.contactDetails.routes.CheckContactDetailsController.onPageLoad().url)
        else Some(controllers.contactDetails.routes.ContactNameController.onPageLoad(NormalMode).url)
    )

    val reviewAndSubmitItem = TaskListItem(
      title = TaskListItemTitle(content = Text(messages("taskList.reviewAndSubmit.title"))),
      hint = Some(HintViewModel(Text(messages("taskList.reviewAndSubmit.hint")))),
      status = if (detailsComplete) incomplete else cannotStartYet,
      href = if (detailsComplete) Some(controllers.routes.CheckAndSubmitController.onPageLoad().url) else None
    )

    TaskList(items = Seq(importDetailsItem, contactDetailsItem, reviewAndSubmitItem))
  }

  private def incomplete(implicit messages: Messages): TaskListItemStatus = TaskListItemStatus(
    tag = Some(TagViewModel(Text(messages("taskList.status.incomplete"))).blue())
  )

  private def completed(implicit messages: Messages): TaskListItemStatus = TaskListItemStatus(
    content = Text(messages("taskList.status.completed"))
  )

  private def cannotStartYet(implicit messages: Messages): TaskListItemStatus = TaskListItemStatus(
    content = Text(messages("taskList.status.cannotStartYet")),
    classes = "govuk-task-list__status--cannot-start-yet"
  )

}
