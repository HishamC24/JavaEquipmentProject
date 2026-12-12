Feature: FR-5 Equipment administration
  Staff manage the equipment catalog.

  Scenario: Staff adds new equipment
    Given the user "staff1" has the role STAFF
    And no equipment with id "101" exists
    When "staff1" adds equipment "101" named "Canon EOS R6" of type "Camera" with status AVAILABLE
    Then equipment "101" is saved
    And equipment "101" is marked available

  Scenario: Staff updates existing equipment
    Given the user "staff1" has the role STAFF
    And equipment "101" exists with status AVAILABLE
    When "staff1" updates equipment "101" to name "Canon EOS R6 Mark II" and status MAINTENANCE
    Then equipment "101" is saved with name "Canon EOS R6 Mark II"
    And equipment "101" has status MAINTENANCE
    And equipment "101" is not marked available

  Scenario: Student tries to add equipment
    Given the user "student1" has the role STUDENT
    When "student1" tries to add equipment "101"
    Then the option to add equipment is not available as they “Manage Equipment” tab is not   available for students
    And no equipment is saved

  Scenario: Staff adds equipment with a duplicate id
    Given the user "staff" has the role STAFF
    And equipment "101" already exists
    When "staff" tries to add equipment "101"
    Then the request is rejected because the equipment already exists
    And no equipment is saved