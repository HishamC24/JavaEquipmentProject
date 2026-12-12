Feature: FR-13 Record Checkout Date
  As a staff member
  I want the system to automatically record the checkout date when I check out equipment
  So that there is an accurate record of when the user took it

  Scenario: Checkout date is recorded automatically
    Given equipment 101 is available
    And a staff member is processing a checkout for a student
    When the staff member checks out equipment 101 to the student
    Then the system creates a checkout record
    And the checkout date is the date the checkout was processed

  Scenario: Client cannot set the checkout date
    Given equipment 101 is available
    When a checkout request includes a checkout date of a different day
    Then the system ignores the date supplied in the request
    And the checkout date is the date the checkout was processed

  Scenario: Failed checkout saves no checkout date
    Given equipment 102 is in maintenance
    When the staff member attempts to check out equipment 102 to the student
    Then the system rejects the checkout
    And displays an error message
    And no checkout record or checkout date is saved

Feature: Calculate and Record Due Date
  As a staff member
  I want the system to calculate and record a due date at checkout
  So that the user and I know when the equipment must be returned

  Scenario: Student due date uses the student loan period
    Given equipment 103 is available
    And the loan period for students is 7 days
    When the staff member checks out equipment 103 to a student
    Then the due date is the checkout date plus 7 days
    And the due date is included in the checkout response

  Scenario: Staff due date uses the faculty loan period
    Given equipment 104 is available
    And the loan period for faculty is 14 days
    When the staff member checks out equipment 104 to a faculty member
    Then the due date is the checkout date plus 14 days
    And the due date is included in the checkout response

  Scenario: Due date is never earlier than the checkout date
    Given equipment 105 is available
    And the loan period for a role is misconfigured as a negative number of days
    When the staff member checks out equipment 105
    Then the system rejects the checkout
    And displays an error message
    And no checkout record is saved

Feature: View Checkout Dates
  As a student or faculty member
  I want to see the checkout date and due date of my active checkouts
  So that I can return equipment on time

  Scenario: View active checkouts with their dates
    Given a student has an active checkout of equipment 106
    When the student views their checkouts
    Then the system lists equipment 106
    And shows its checkout date and due date

  Scenario: Returned equipment is not listed
    Given a student returned equipment 107 yesterday
    When the student views their checkouts
    Then equipment 107 is not in the list

  Scenario: User sees only their own checkouts
    Given a student has an active checkout of equipment 106
    And another user has an active checkout of equipment 108
    When the student views their checkouts
    Then the list contains equipment 106
    And the list does not contain equipment 108
