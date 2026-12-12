Feature: Create reservation

  Scenario: Student successfully reserves available equipment
    Given the user "student1" has the role STUDENT
    And equipment "101" is available
    When "student1" reserves equipment "101"
    Then a reservation is created with status ACTIVE
    And the reservation belongs to "student1" for equipment "101"
    And equipment "101" has status RESERVED
    And equipment "101" is no longer available for another reservation
    And the reservation appears in the current reservations of "student1"

  Scenario: Faculty successfully reserves available equipment
    Given the user "faculty1" has the role FACULTY
    And equipment "101" is available
    When "faculty1" reserves equipment "101"
    Then a reservation is created for "faculty1"

  Scenario: Reserve equipment that does not exist
    Given the user "student1" has the role STUDENT
    And no equipment with id "999" exists
    When "student1" tries to reserve equipment "999"
    Then the reservation is rejected because the equipment was not found
    And no reservation is created

  Scenario: Unknown user tries to reserve equipment
    Given no user with id "ghost" exists
    When "ghost" tries to reserve equipment "101"
    Then the reservation is rejected because the user was not found
    And no reservation is created