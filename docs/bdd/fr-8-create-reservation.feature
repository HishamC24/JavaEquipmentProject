Feature: FR-8 Create Reservation
Scenario: Student successfully reserves available equipment
    Given the user "student" has the role STUDENT
    And equipment "101" is available
    When "student" reserves equipment "101"
    Then a reservation is created with status ACTIVE
    And the reservation belongs to "student" for equipment "101"
    And equipment "101" has status RESERVED
    And equipment "101" is no longer available for another reservation
    And the reservation appears in the current reservations of "student"

  Scenario: Faculty successfully reserves available equipment
    Given the user "faculty" has the role FACULTY
    And equipment "101" is available
    When "faculty" reserves equipment "101"
    Then a reservation is created for "faculty"

  Scenario: Reserve equipment that does not exist
    Given the user "student1" has the role STUDENT
    And no equipment with id "999" exists
    When "student1" tries to reserve equipment "999"
    Then the reservation is rejected because the equipment was not found
    And no reservation is created

Scenario: Staff successfully reserves available equipment
    Given the user "staff" has the role STAFF
    And equipment "101" is available
    When "staff" reserves equipment "101"
    Then a reservation is created for "staff"
