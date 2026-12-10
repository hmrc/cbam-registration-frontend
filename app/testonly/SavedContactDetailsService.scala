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

package testonly

import models.ContactInformation
import models.errors.ApiError.InternalServerError
import types.ResultT

class SavedContactDetailsService {

  // TODO: Remove and make actual call to get contact details in controller
  def getOrganisationContactDetails(eori: String): ResultT[ContactInformation] =
    eori.takeRight(1) match {
      case "9" => ResultT.fromError(InternalServerError)
      case "8" =>
        // No phone number
        ResultT.fromValue(
          ContactInformation(
            streetAndNumber = "18 Arundel Mews",
            city = "Worthing",
            postalCode = Some("BN11 5RG"),
            countryCode = "GB",
            telephoneNumber = None,
            emailAddress = "jane.doe@example.com"
          )
        )
      case "7" =>
        // Non-UK with no postcode
        ResultT.fromValue(
          ContactInformation(
            streetAndNumber = "1 Example Road",
            city = "New York",
            postalCode = None,
            countryCode = "US",
            telephoneNumber = Some("+1 123456789"),
            emailAddress = "john.doe@example.com"
          )
        )
      case "6" =>
        // Country name not found
        ResultT.fromValue(
          ContactInformation(
            streetAndNumber = "18 Arundel Mews",
            city = "Worthing",
            postalCode = Some("BN11 5RG"),
            countryCode = "XX",
            telephoneNumber = Some("07123456789"),
            emailAddress = "john.doe@example.com"
          )
        )
      case _   =>
        ResultT.fromValue(
          ContactInformation(
            streetAndNumber = "18 Arundel Mews",
            city = "Worthing",
            postalCode = Some("BN11 5RG"),
            countryCode = "GB",
            telephoneNumber = Some("07123456789"),
            emailAddress = "john.doe@example.com"
          )
        )
    }
}
