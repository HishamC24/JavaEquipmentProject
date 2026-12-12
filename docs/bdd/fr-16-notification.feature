Feature: FR-16 Reservation Notification
  As a student or faculty member
  I want to be notified when my reservation is created
  So that I know it was successful

  Scenario: Notification after a successful reservation
    Given equipment 126 named "Dell Laptop" is available
    And the student is below the reservation limit
    When the student reserves equipment 126
    Then the reservation is saved
    And the system sends a notification to the student
    And the notification includes the equipment name "Dell Laptop"
    And the notification includes the reservation ID

  Scenario: No notification when the reservation is rejected
    Given equipment 127 is CHECKED_OUT
    When the student attempts to reserve equipment 127
    Then the system rejects the reservation
    And no notification is sent

Feature: Checkout Notification
  As a student or faculty member
  I want to be notified when equipment is checked out to me
  So that I know the due date

  Scenario: Notification after a successful checkout
    Given equipment 128 named "Canon Camera" is available
    When the staff member checks out equipment 128 to a student
    Then the checkout is saved
    And the system sends a notification to the student
    And the notification includes the equipment name "Canon Camera"
    And the notification includes the due date

  Scenario: No notification when the checkout is rejected
    Given equipment 129 is in MAINTENANCE
    When the staff member attempts to check out equipment 129 to a student
    Then the system rejects the checkout
    And no notification is sent

Feature: Swappable Notification Mechanism
  As a developer
  I want notifications sent through an INotificationService interface
  So that the delivery method can be changed or mocked in tests without modifying business logic

  Scenario: Service sends notifications through the interface
    Given the checkout service is created with an INotificationService
    When a checkout is completed successfully
    Then the service calls the notification interface
    And the service does not reference EmailNotificationService

  Scenario: Unit test verifies the notification with a mock
    Given the checkout service is created with a Mockito mock of INotificationService
    When a checkout is completed successfully
    Then the test verifies that the mock received the checkout notification
    And no real email logic runs
