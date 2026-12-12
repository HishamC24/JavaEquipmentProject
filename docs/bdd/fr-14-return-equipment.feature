Feature: FR-14 Process a Return
  As a staff member
  I want to process the return of checked-out equipment
  So that the equipment can be used by others again

  Scenario: Successfully return checked-out equipment
    Given a student has an active checkout of equipment 110
    And equipment 110 is CHECKED_OUT
    When the staff member processes the return of the checkout
    Then the system marks the checkout as returned
    And records the return date
    And updates the equipment status to AVAILABLE
    And the student's active checkout count decreases by one
    And displays a confirmation message

Feature: Reject Invalid Returns
  As a staff member
  I want the system to reject returns for equipment that is not checked out
  So that records do not become inconsistent

Feature: Restrict Returns to Staff
  As a system owner
  I want only authorized staff to process returns
  So that students and faculty cannot alter checkout records

  Scenario: Student or faculty member attempts a return
    Given equipment 112 has an active checkout
    When a student or faculty member attempts to process the return
    Then the system rejects the return with an authorization error
    And the checkout remains active
    And equipment 112 remains CHECKED_OUT

  Scenario: Staff member completes a return
    Given equipment 112 has an active checkout
    When a staff member processes the return
    Then the system completes the return
    And equipment 112 becomes AVAILABLE
