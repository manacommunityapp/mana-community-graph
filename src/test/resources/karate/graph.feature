Feature: Social/Entity Graph discovery microservice RBAC

  Background:
    * url baseUrl

  Scenario: Unauthenticated graph calls fail and admin discovery endpoints reject residents
    * configure headers = null
    Given path '/api/graph/discover/search'
    And param q = 'community'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/graph/discover/search'
    And param q = 'community'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200

    Given path '/api/graph/discover/inter-community'
    And param q = 'community'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 403

    Given path '/api/graph/discover/inter-community'
    And param q = 'community'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200
