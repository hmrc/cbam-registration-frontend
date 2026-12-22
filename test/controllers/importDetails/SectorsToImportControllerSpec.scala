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

package controllers.importDetails

import base.SpecBase
import connectors.SectorRetrievalConnector
import forms.importDetails.SectorsToImportFormProvider
import models.errors.ApiError.InternalServerError
import models.{NormalMode, SectorsToImport}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.{reset, times, verify, when}
import pages.SectorsToImportPage
import play.api.data.Form
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import types.ResultT
import uk.gov.hmrc.govukfrontend.views.viewmodels.checkboxes.CheckboxItem
import views.html.importDetails.SectorsToImportView

import scala.concurrent.Future

class SectorsToImportControllerSpec extends SpecBase {

  val mockSectorRetrievalConnector: SectorRetrievalConnector = mock[SectorRetrievalConnector]

  lazy val sectorsToImportRoute: String = routes.SectorsToImportController.onPageLoad(NormalMode).url

  val formProvider                      = new SectorsToImportFormProvider()
  val form: Form[List[String]]          = formProvider()
  val checkboxItems: List[CheckboxItem] = SectorsToImport.checkboxItems(testSectorList)

  override def beforeEach(): Unit = {
    super.beforeEach()
    reset(mockSectorRetrievalConnector)
  }

  "SectorsToImport Controller" must {

    "return OK and the correct view for a GET" in {
      when(mockSectorRetrievalConnector.getSectors()(any())).thenReturn(ResultT.fromValue(testSectorList))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[SectorRetrievalConnector].toInstance(mockSectorRetrievalConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, sectorsToImportRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[SectorsToImportView]

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form, checkboxItems, NormalMode)(request, messages(application)).toString

        verify(mockSectorRetrievalConnector, times(1)).getSectors()(any())
      }
    }

    "populate the view correctly on a GET when the question has previously been answered" in {
      when(mockSectorRetrievalConnector.getSectors()(any())).thenReturn(ResultT.fromValue(testSectorList))

      val userAnswers = emptyUserAnswers.withPage(SectorsToImportPage, List("Aluminium", "Cement"))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[SectorRetrievalConnector].toInstance(mockSectorRetrievalConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, sectorsToImportRoute)

        val view = application.injector.instanceOf[SectorsToImportView]

        val result = route(application, request).value

        status(result)          mustEqual OK
        contentAsString(result) mustEqual view(form.fill(List("Aluminium", "Cement")), checkboxItems, NormalMode)(
          request,
          messages(application)
        ).toString

        verify(mockSectorRetrievalConnector, times(1)).getSectors()(any())
      }
    }

    "redirect to Journey Recovery for a GET when the sector list cannot be retrieved" in {
      when(mockSectorRetrievalConnector.getSectors()(any())).thenReturn(ResultT.fromError(InternalServerError))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[SectorRetrievalConnector].toInstance(mockSectorRetrievalConnector))
        .build()

      running(application) {
        val request = FakeRequest(GET, sectorsToImportRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockSectorRetrievalConnector, times(1)).getSectors()(any())
      }
    }

    "redirect to the next page when valid data is submitted" in {
      when(mockUserAnswersConnector.set(any())(any())) thenReturn Future.successful(true)

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[SectorRetrievalConnector].toInstance(mockSectorRetrievalConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, sectorsToImportRoute)
            .withFormUrlEncodedBody(("value[0]", "Item1"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.ImportWeightController.onPageLoad("item1", NormalMode).url

        verify(mockSectorRetrievalConnector, times(0)).getSectors()(any())
      }
    }

    "return a Bad Request and errors when invalid data is submitted" in {
      when(mockSectorRetrievalConnector.getSectors()(any())).thenReturn(ResultT.fromValue(testSectorList))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[SectorRetrievalConnector].toInstance(mockSectorRetrievalConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, sectorsToImportRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val boundForm = form.bind(Map("value" -> "invalid value"))

        val view = application.injector.instanceOf[SectorsToImportView]

        val result = route(application, request).value

        status(result)          mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm, checkboxItems, NormalMode)(
          request,
          messages(application)
        ).toString

        verify(mockSectorRetrievalConnector, times(1)).getSectors()(any())
      }
    }

    "redirect to Journey Recovery for a POST when invalid data is submitted and the sector list cannot be retrieved" in {
      when(mockSectorRetrievalConnector.getSectors()(any())).thenReturn(ResultT.fromError(InternalServerError))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[SectorRetrievalConnector].toInstance(mockSectorRetrievalConnector))
        .build()

      running(application) {
        val request =
          FakeRequest(POST, sectorsToImportRoute)
            .withFormUrlEncodedBody(("value", "invalid value"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url

        verify(mockSectorRetrievalConnector, times(1)).getSectors()(any())
      }
    }

    "redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, sectorsToImportRoute)

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }

    "redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request =
          FakeRequest(POST, sectorsToImportRoute)
            .withFormUrlEncodedBody(("value[0]", "Item1"))

        val result = route(application, request).value

        status(result)                 mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
