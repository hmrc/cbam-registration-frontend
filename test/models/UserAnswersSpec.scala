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

import base.SpecBase
import pages.*
import pages.contactDetails.*
import play.api.libs.json.Json

import java.time.LocalDate

class UserAnswersSpec extends SpecBase {

  "UserAnswers" must {
    val userAnswers: UserAnswers = emptyUserAnswers.copy(
      data = Json.obj("foo" -> "bar", "bool" -> true)
    )

    val json =
      s"""{"_id":"$testCredId","data":{"foo":"bar","bool":true},"lastUpdated":{"$$date":{"$$numberLong":"1718118467838"}}}"""

    "serialise to json" in {
      Json.toJson(userAnswers).toString mustBe json
    }

    "deserialise from json" in {
      Json.parse(json).as[UserAnswers] mustBe userAnswers
    }
  }

  ".liabilityDetails" when {
    "user answers are missing the required data" must {
      "return None" in {
        val userAnswers1 = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, true)

        val userAnswers2 = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, true)
          .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))

        val userAnswers3 = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, true)
          .withPage(ExpectToExceedThresholdPage, LocalDate.now(clock))
          .withPage(BackwardLookingThresholdPage, true)

        val userAnswers4 = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, false)
          .withPage(BackwardLookingThresholdPage, false)

        val userAnswers5 = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, false)
          .withPage(BackwardLookingThresholdPage, true)

        Seq(emptyUserAnswers, userAnswers1, userAnswers2, userAnswers3, userAnswers4, userAnswers5).foreach {
          _.liabilityDetails mustBe None
        }
      }
    }

    "only the forward looking threshold is met" must {
      "return the forward looking threshold date" in {
        val userAnswers = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, true)
          .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 2))
          .withPage(BackwardLookingThresholdPage, false)

        userAnswers.liabilityDetails mustBe Some(
          LiabilityDetails(LocalDate.of(2027, 3, 2), isForwardLookEarliest = true)
        )
      }
    }

    "only the backward looking threshold is met" must {
      "return the backward looking threshold date when it is the 1st of month" in {
        val userAnswers = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, false)
          .withPage(BackwardLookingThresholdPage, true)
          .withPage(BackwardLookingDatePage, LocalDate.of(2027, 3, 1))

        userAnswers.liabilityDetails mustBe Some(
          LiabilityDetails(LocalDate.of(2027, 3, 1), isForwardLookEarliest = false)
        )
      }

      "return the 1st of the next month when the backward looking threshold date is not the 1st of month" in {
        val userAnswers = emptyUserAnswers
          .withPage(ForwardLookingThresholdPage, false)
          .withPage(BackwardLookingThresholdPage, true)
          .withPage(BackwardLookingDatePage, LocalDate.of(2027, 3, 15))

        userAnswers.liabilityDetails mustBe Some(
          LiabilityDetails(LocalDate.of(2027, 4, 1), isForwardLookEarliest = false)
        )
      }
    }

    "the forward and backward looking thresholds are met" must {
      "compare the dates and return the earlier liability start date" when {
        "the forward looking date is earlier" in {
          val userAnswers = emptyUserAnswers
            .withPage(ForwardLookingThresholdPage, true)
            .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 2))
            .withPage(BackwardLookingThresholdPage, true)
            .withPage(BackwardLookingDatePage, LocalDate.of(2027, 3, 15))

          userAnswers.liabilityDetails mustBe Some(
            LiabilityDetails(LocalDate.of(2027, 3, 2), isForwardLookEarliest = true)
          )
        }

        "the forward and backward looking dates are equal (1st of month)" in {
          val userAnswers = emptyUserAnswers
            .withPage(ForwardLookingThresholdPage, true)
            .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 1))
            .withPage(BackwardLookingThresholdPage, true)
            .withPage(BackwardLookingDatePage, LocalDate.of(2027, 3, 1))

          userAnswers.liabilityDetails mustBe Some(
            LiabilityDetails(LocalDate.of(2027, 3, 1), isForwardLookEarliest = true)
          )
        }

        "the forward and backward looking dates are equal (not 1st of month)" in {
          val userAnswers = emptyUserAnswers
            .withPage(ForwardLookingThresholdPage, true)
            .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 2))
            .withPage(BackwardLookingThresholdPage, true)
            .withPage(BackwardLookingDatePage, LocalDate.of(2027, 3, 2))

          userAnswers.liabilityDetails mustBe Some(
            LiabilityDetails(LocalDate.of(2027, 3, 2), isForwardLookEarliest = true)
          )
        }

        "the backward looking date is earlier even after adjustment to the next 1st of month" in {
          val userAnswers = emptyUserAnswers
            .withPage(ForwardLookingThresholdPage, true)
            .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 2))
            .withPage(BackwardLookingThresholdPage, true)
            .withPage(BackwardLookingDatePage, LocalDate.of(2027, 2, 15))

          userAnswers.liabilityDetails mustBe Some(
            LiabilityDetails(LocalDate.of(2027, 3, 1), isForwardLookEarliest = false)
          )
        }

        "the backward looking date is earlier, but equals the forward looking date after adjustment to the next 1st of month" in {
          val userAnswers = emptyUserAnswers
            .withPage(ForwardLookingThresholdPage, true)
            .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 1))
            .withPage(BackwardLookingThresholdPage, true)
            .withPage(BackwardLookingDatePage, LocalDate.of(2027, 2, 15))

          userAnswers.liabilityDetails mustBe Some(
            LiabilityDetails(LocalDate.of(2027, 3, 1), isForwardLookEarliest = true)
          )
        }

        "the backward looking date is earlier, but becomes later after adjustment to the next 1st of month" in {
          val userAnswers = emptyUserAnswers
            .withPage(ForwardLookingThresholdPage, true)
            .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 20))
            .withPage(BackwardLookingThresholdPage, true)
            .withPage(BackwardLookingDatePage, LocalDate.of(2027, 3, 15))

          userAnswers.liabilityDetails mustBe Some(
            LiabilityDetails(LocalDate.of(2027, 3, 20), isForwardLookEarliest = true)
          )
        }
      }
    }
  }

  ".importDetailsComplete" must {
    val completeAnswers = emptyUserAnswers
      .withPage(TotalValueImportedPage, BigDecimal(63000))
      .withPage(SectorsToImportPage, List("Aluminium", "Hydrogen", "Iron and steel"))
      .withPage(ImportWeightPage("aluminium"), BigDecimal(1000))
      .withPage(ImportWeightPage("hydrogen"), BigDecimal(1.234567))
      .withPage(ImportWeightPage("iron-and-steel"), BigDecimal(233332))

    "return false when user answers are missing import details" in {
      val userAnswers1 = emptyUserAnswers.withPage(TotalValueImportedPage, BigDecimal(63000))

      val userAnswers2 = emptyUserAnswers
        .withPage(TotalValueImportedPage, BigDecimal(63000))
        .withPage(SectorsToImportPage, List("Aluminium", "Hydrogen", "Iron and steel"))

      val userAnswers3 = completeAnswers
        .withoutPage(ImportWeightPage("hydrogen"))
        .withoutPage(ImportWeightPage("iron-and-steel"))

      val userAnswers4 = completeAnswers.withoutPage(ImportWeightPage("aluminium"))

      Seq(emptyUserAnswers, userAnswers1, userAnswers2, userAnswers3, userAnswers4)
        .foreach(_.contactDetailsComplete mustBe false)
    }

    "return true when user answers contain all required import details" in {
      completeAnswers.importDetailsComplete mustBe true
    }
  }

  ".contactDetailsComplete" must {
    val completeAnswers = emptyUserAnswers
      .withPage(ContactNamePage, testName)
      .withPage(JobTitlePage, testJobTitle)
      .withPage(EmailAddressPage, testEmail)
      .withPage(EmailVerifiedPage, true)
      .withPage(ContactByPhonePage, true)
      .withPage(PhoneNumberPage, testPhone)
      .withPage(AddressPage, testAddress)

    "return false" when {
      "user answers are missing contact details" in {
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

        Seq(emptyUserAnswers, userAnswers1, userAnswers2, userAnswers3, userAnswers4, userAnswers5, userAnswers6)
          .foreach(_.contactDetailsComplete mustBe false)
      }

      "the email address is not verified" in {
        Seq(
          completeAnswers.withoutPage(EmailVerifiedPage),
          completeAnswers.withPage(EmailVerifiedPage, false)
        ).foreach(_.contactDetailsComplete mustBe false)
      }
    }

    "return true when user answers contain all required contact details" when {
      "phone number is present" in {
        completeAnswers.contactDetailsComplete mustBe true
      }

      "phone number is absent" in {
        val userAnswers = completeAnswers
          .withPage(ContactByPhonePage, false)
          .withoutPage(PhoneNumberPage)

        userAnswers.contactDetailsComplete mustBe true
      }
    }
  }

  ".getExistingImportWeightAnswers" should {

    "return an empty Map when there are no existing answers" in {
      emptyUserAnswers.getExistingImportWeightAnswers mustBe Map()
    }

    "return any existing weight answers as key/value pairs" in {
      val userAnswers = emptyUserAnswers
        .withPage(ImportWeightPage("cardboard"), BigDecimal(50))
        .withPage(ImportWeightPage("titanium"), BigDecimal(20))
        .withPage(ImportWeightPage("silicon"), BigDecimal(80))

      userAnswers.getExistingImportWeightAnswers mustBe Map(
        "importWeight-cardboard" -> BigDecimal(50),
        "importWeight-titanium"  -> BigDecimal(20),
        "importWeight-silicon"   -> BigDecimal(80)
      )
    }

    "not return irrelevant answers" in {
      val userAnswers = emptyUserAnswers
        .withPage(ForwardLookingThresholdPage, true)
        .withPage(ExpectToExceedThresholdPage, LocalDate.of(2027, 3, 20))
        .withPage(SectorsToImportPage, List("cardboard", "titanium", "silicon"))

      userAnswers.getExistingImportWeightAnswers mustBe Map()
    }
  }
}
