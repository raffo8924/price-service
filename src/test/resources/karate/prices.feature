Feature: Prices API - applicable price

  Background:
    * url baseUrl
    * path 'prices'
    * header Accept = 'application/json'

  Scenario Outline: Get applicable price for <applicationDate>
    Given param applicationDate = <applicationDate>
    And param productId = <productId>
    And param brandId = <brandId>
    When method GET
    Then status 200

    And match response.productId == <productId>
    And match response.brandId == <brandId>
    And match response.priceList == <priceList>
    And match response.price == <price>
    And match response.currency == 'EUR'

    # Fechas: robusto ante milis / offset (Z, +00:00, etc.)
    And match response.startDate == <startDateRegex>
    And match response.endDate == <endDateRegex>

    Examples:
      | applicationDate           | productId | brandId | priceList | price | startDateRegex                     | endDateRegex                       |
      | '2020-06-14T10:00:00Z'    | 35455     | 1       | 1         | 35.50 | '#regex ^2020-06-14T00:00:00.*'    | '#regex ^2020-12-31T23:59:59.*'    |
      | '2020-06-14T16:00:00Z'    | 35455     | 1       | 2         | 25.45 | '#regex ^2020-06-14T15:00:00.*'    | '#regex ^2020-06-14T18:30:00.*'    |
      | '2020-06-14T21:00:00Z'    | 35455     | 1       | 1         | 35.50 | '#regex ^2020-06-14T00:00:00.*'    | '#regex ^2020-12-31T23:59:59.*'    |
      | '2020-06-15T10:00:00Z'    | 35455     | 1       | 3         | 30.50 | '#regex ^2020-06-15T00:00:00.*'    | '#regex ^2020-06-15T11:00:00.*'    |
      | '2020-06-16T21:00:00Z'    | 35455     | 1       | 4         | 38.95 | '#regex ^2020-06-15T16:00:00.*'    | '#regex ^2020-12-31T23:59:59.*'    |

  # -------------------------
  # PRICE_NOT_FOUND (404)
  # -------------------------
  Scenario: No applicable price found for given criteria
    Given param applicationDate = '2019-01-01T00:00:00Z'
    And param productId = 35455
    And param brandId = 1
    When method GET
    Then status 404

    And match response.code == 'PRICE_NOT_FOUND'
    And match response.message == 'No applicable price found for given criteria'

  # ---------------------------------------
  # INVALID_PARAMETER (400)
  # ---------------------------------------
  Scenario Outline: Invalid parameter <paramName> returns INVALID_PARAMETER
    Given param applicationDate = <applicationDate>
    And param productId = <productId>
    And param brandId = <brandId>
    When method GET
    Then status 400

    And match response.code == 'INVALID_PARAMETER'
    And match response.message == <messageRegex>

    Examples:
      | paramName         | applicationDate              | productId   | brandId           | messageRegex                                              |
      | 'applicationDate' | '2019-01-01T00:00:00Zx'      | 35455       | 1                 | "#regex ^Invalid value for parameter 'applicationDate'.*" |
      | 'productId'       | '2019-01-01T00:00:00Z'       | 'acme'      | 1                 | "#regex ^Invalid value for parameter 'productId'.*"       |
      | 'brandId'         | '2019-01-01T00:00:00Z'       | 35455       | 'PollosHermanos'  | "#regex ^Invalid value for parameter 'brandId'.*"         |

 # ---------------------------------------------------------
 # MISSING_PARAMETER (400)
 # ---------------------------------------------------------
 Scenario Outline: Missing <paramName> returns MISSING_PARAMETER
   * params {}
   * params <query>

   When method GET
   Then status 400
   And match response.code == 'MISSING_PARAMETER'
   And match response.message contains <expectedMessage>

 Examples:
   | paramName       | query                                                            | expectedMessage                               |
   | applicationDate | { productId: 35455, brandId: 1 }                                 | 'Missing required parameter: applicationDate' |
   | productId       | { applicationDate: '2019-01-01T00:00:00Z', brandId: 1 }          | 'Missing required parameter: productId'       |
   | brandId         | { applicationDate: '2019-01-01T00:00:00Z', productId: 35455 }    | 'Missing required parameter: brandId'         |
