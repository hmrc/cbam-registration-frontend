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

package controllers

import base.SpecBase
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{reset, times, verify, when}
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import utils.TaskListHelper
import views.html.TaskListView

class TaskListControllerSpec extends SpecBase {

  val mockHelper: TaskListHelper = mock[TaskListHelper]

  lazy val taskListRoute: String = routes.TaskListController.onPageLoad().url

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockHelper)
  }

  "TaskList Controller" must {

    "return OK and the correct view for a GET" in {
      when(mockHelper.createTaskList(any())(any())).thenReturn(testTaskList)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[TaskListHelper].toInstance(mockHelper))
        .build()

      running(application) {
        val request = FakeRequest(GET, taskListRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[TaskListView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(testTaskList, "11 July 2024")(request, messages(application)).toString

        verify(mockHelper, times(1)).createTaskList(eqTo(emptyUserAnswers))(any())
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, taskListRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
