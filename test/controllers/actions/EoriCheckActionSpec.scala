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

package controllers.actions

import base.SpecBase
import controllers.checkDetails.routes
import models.requests.DataRequest
import play.api.http.Status.SEE_OTHER
import play.api.mvc.{AnyContentAsEmpty, Result}
import play.api.test.FakeRequest
import play.api.test.Helpers.LOCATION

import scala.concurrent.Future

class EoriCheckActionSpec extends SpecBase {

  class Harness extends EoriCheckActionImpl {
    def actionFilter[A](request: DataRequest[A]): Future[Option[Result]] = filter(request)
  }

  private def dataRequest(hasEori: Boolean, cdsEori: Option[String]): DataRequest[AnyContentAsEmpty.type] =
    DataRequest(FakeRequest(), testCredId, hasEori, cdsEori, cbamEori = None, emptyUserAnswers)

  "EoriCheckAction" must {

    "redirect to the no EORI number page when the user has no EORI" in {
      val result = new Harness().actionFilter(dataRequest(hasEori = false, cdsEori = None)).futureValue.value

      result.header.status                mustBe SEE_OTHER
      result.header.headers.get(LOCATION) mustBe Some(routes.NoEORINumberController.onPageLoad().url)
    }

    "redirect to the subscribe to CDS page when the user has an EORI but no CDS enrolment" in {
      val result = new Harness().actionFilter(dataRequest(hasEori = true, cdsEori = None)).futureValue.value

      result.header.status                mustBe SEE_OTHER
      result.header.headers.get(LOCATION) mustBe Some(routes.NeedToSubscribeCDSController.onPageLoad().url)
    }

    "allow the request through when the user has an EORI and a CDS enrolment" in {
      new Harness().actionFilter(dataRequest(hasEori = true, cdsEori = Some(testEori))).futureValue mustBe None
    }
  }
}
