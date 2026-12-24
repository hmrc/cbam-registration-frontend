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

package views

import common.TestData
import play.twirl.api.Html
import utils.ViewTestHelpers
import views.html.TaskListView

class TaskListViewSpec extends ViewTestHelpers with TestData {

  implicit val viewTest: ViewTest = new ViewTest {
    override val page: Html          = inject[TaskListView].apply(testTaskList, "11 July 2024")
    override val pageTitle: String   = "Register for CBAM"
    override val pageHeading: String = "Register for CBAM"
  }

  "TaskListView" should {
    basicChecks()

    checkLinkOnPage(
      "Task 1",
      "/task-list-item-1",
      ".govuk-task-list > li:nth-child(1) > div.govuk-task-list__name-and-hint > .govuk-link"
    )
    checkContentOnPage("Completed", ".govuk-task-list > li:nth-child(1) > div.govuk-task-list__status")
    checkLinkOnPage(
      "Task 2",
      "/task-list-item-2",
      ".govuk-task-list > li:nth-child(2) > div.govuk-task-list__name-and-hint > .govuk-link"
    )
    checkContentOnPage(
      "Task 2 hint",
      ".govuk-task-list > li:nth-child(2) > div.govuk-task-list__name-and-hint > .govuk-task-list__hint"
    )
    checkContentOnPage("Incomplete", ".govuk-task-list > li:nth-child(2) > div.govuk-task-list__status > .govuk-tag")
    checkContentOnPage(
      "Task 3",
      ".govuk-task-list > li:nth-child(3) > div.govuk-task-list__name-and-hint > div:nth-child(1)"
    )
    checkContentOnPage(
      "Task 3 hint",
      ".govuk-task-list > li:nth-child(3) > div.govuk-task-list__name-and-hint > .govuk-task-list__hint"
    )
    checkContentOnPage("Cannot start yet", ".govuk-task-list > li:nth-child(3) > div.govuk-task-list__status")

    checkLinkOnPage("Save and come back later", "/todo-answers-saved", ".govuk-body:nth-of-type(1) > .govuk-link")
    checkContentOnPage("Your answers will be saved until 11 July 2024.", ".govuk-body:nth-of-type(2)")
  }
}
