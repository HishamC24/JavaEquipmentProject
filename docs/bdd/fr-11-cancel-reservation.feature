Feature: FR-11 Cancel Reservation
  As a student
  I want to cancel an existing reservation
  So that equipment I no longer need becomes available to others

  Scenario: Successfully cancel a reservation
    Given a student has an active reservation for equipment 107
    And the reservation is eligible for cancellation
    When the student cancels the reservation
    Then the system marks the reservation as canceled
    And updates the equipment status to AVAILABLE
    And displays a confirmation message

  
Scenario: Attempt to cancel another user's reservation
    Given a reservation for equipment 108 belongs to another student
    When a student attempts to cancel that reservation
    Then the system does not allow them to select that item
    And the reservation remains active
