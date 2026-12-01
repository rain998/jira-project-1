Feature: Moon management

  Background:
    Given User is logged into Planetarium
    And The user has an existing planet

    #MID1 Moon names should be between 1-30 characters
  Scenario Outline: Validate moon name length
    When A user creates a moon with name "<moonName>"
    Then Moon name validation should be "<result>"
    Examples:
    | moonName                          | result  |
    | M                                 | valid   |
    | Moon0000000000000000000000000     | valid   |
    | Moon00000000000000000000000000    | valid   |
    |                                   | invalid |
    | Moon000000000000000000000000000   | invalid |

  #MID2 Moon names should support lower case, upper case, numeric characters, white space, underscores, and dashes
  Scenario Outline: Validate moon name support lower case, upper case, numeric characters, white space, underscores, and dashes
    When A user creates a moon with name "<moonName>"
    Then Moon name validation should be "<result>"
    Examples:
      | moonName      | result  |
      | Moon-_ 2      | valid   |
      | Moon-_ 2%     | invalid |


  #MID3 Moons should have unique names
  Scenario:Validate Moons name uniqueness
    Given A moon with name "Moon-_ 2" already exists
    When A user creates a moon with name "Moon-_ 2"
    Then Moon name validation should be "invalid"



#  #MID4 Moons should be “owned” by the Planet the User adding the moon associated it with
#  Sc