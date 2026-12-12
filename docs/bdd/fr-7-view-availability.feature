Feature: FR-7 REST API
  As a client application,
  I want to use the system's main operations through REST endpoints that send and receive JSON,
  so that the system can be used from outside the JavaFX interface.

  Scenario: List equipment as JSON
    Given the system contains 8 equipment items
    When a client sends GET /api/equipment
    Then the response status is 200 OK
    And the response body is a JSON list of 8 items

  Scenario: Create a reservation through the API
    Given equipment 101 is available
    And user 2 is below the reservation limit
    When a client sends POST /api/reservations with body {"userId": 2, "equipmentId": 101}
    Then the response status is 201 Created
    And the response body contains a reservation with status "ACTIVE"

  Scenario: Reserve equipment that is not available
    Given equipment 102 is checked out
    When a client sends POST /api/reservations with body {"userId": 1, "equipmentId": 102}
    Then the response status is 409 Conflict
    And the response body contains an error message explaining why

  Scenario: Request equipment that does not exist
    When a client sends GET /api/equipment/999
    Then the response status is 404 Not Found
    And the response body contains the message "Equipment 999 not found"

  Scenario: Non-staff user tries to add equipment
    Given user 1 is a student
    When a client sends POST /api/equipment with header X-Staff-Id: 1
    Then the response status is 403 Forbidden

  Scenario: Cancel a reservation through the API
    Given user 2 has an active reservation for equipment 101
    When a client sends DELETE /api/reservations/{id} with header X-User-Id: 2
    Then the response status is 200 OK
    And the reservation status is "CANCELLED"
    And equipment 101 is available again
