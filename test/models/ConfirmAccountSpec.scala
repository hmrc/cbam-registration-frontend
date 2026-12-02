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

package models

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.i18n.{Messages, MessagesApi}
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import uk.gov.hmrc.govukfrontend.views.Aliases.Text

class ConfirmAccountSpec extends AnyWordSpec with Matchers {

  private implicit val messages: Messages =
    new GuiceApplicationBuilder().build().injector.instanceOf[MessagesApi].preferred(FakeRequest())

  "ConfirmAccount" must {

    "map the yes and no options to true and false" in {
      ConfirmAccount.values mustEqual Seq(("yes", true), ("no", false))
    }

    "build the radio options with boolean values" in {
      val options = ConfirmAccount.options

      options.map(_.content) mustEqual Seq(Text("Yes"), Text("No, I need to register a different importer"))
      options.map(_.value)   mustEqual Seq(Some("true"), Some("false"))
      options.map(_.id)      mustEqual Seq(Some("value_0"), Some("value_1"))
    }
  }
}
