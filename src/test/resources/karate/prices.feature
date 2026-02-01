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
