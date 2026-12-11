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

package services

import models.Country
import play.api.Environment
import play.api.libs.json.*

import javax.inject.{Inject, Singleton}
import scala.collection.mutable.ArrayBuffer
import scala.io.Source

@Singleton
class CountryService @Inject (environment: Environment) {

  private def mdgCountryCodes(fileName: String): List[String] =
    Source
      .fromInputStream(
        environment
          .resourceAsStream(fileName)
          .getOrElse(throw new IllegalArgumentException(s"Could not read list of country codes from $fileName"))
      )
      .getLines()
      .mkString
      .split(',')
      .map(_.replace("\"", ""))
      .toList

  private def countryList: List[Country] =
    environment
      .resourceAsStream("/ecc-location-autocomplete-canonical-list.json")
      .map(Json.parse) match {
      case Some(JsArray(countries)) =>
        countries.toList
          .collect { case JsArray(ArrayBuffer(name: JsString, code: JsString)) =>
            Country(countryCode(code.value), name.value)
          }
          .filter(country => mdgCountryCodes("/mdg-country-codes.csv").contains(country.code))
      case _                        =>
        val error = "Could not read JSON array of countries from /ecc-location-autocomplete-canonical-list.json"
        throw new IllegalArgumentException(error)
    }

  private def countryCode: String => String = cc => cc.split(":")(1).trim

  def getCountryName(countryCode: String): Option[String] =
    countryList.find(_.code == countryCode).map(_.name)

}
