@home @moon
Feature: Moon management

  Background:
    Given User is logged into Planetarium
    And The user has an existing planet



  #MID1 Moon names should be between 1-30 characters
  #MID2 Moon names should support lower case, upper case, numeric characters, white space, underscores, and dashes
  @MID1 @MID2
  Scenario Outline: Validate moon name length and supported characters
    When The user submits a moon with name "<moonName>"
    Then The moon name should be "<result>"
    Examples:
      | moonName                          | result  |
      | M                                 | valid   |
      | Moon0000000000000000000000000     | valid   |
      | Moon00000000000000000000000000    | valid   |
      |                                   | invalid |
      | Moon000000000000000000000000000   | invalid |
      | Moon-_ 2                          | valid   |
      | Moon-_ 2%                         | invalid |


  #MID3 Moons should have unique names
  @MID3
  Scenario: Validate moon name uniqueness
    Given A moon with name "Moon-_ 2" already exists
    When The user submits a moon with name "Moon-_ 2"
    Then The moon name should be "invalid"



#  #MID4 Moons should be “owned” by the Planet the User adding the moon associated it with
  @MID4
  Scenario: Validate moon ownership
    When The user submits a moon named "OwnershipMoon" for planet "1"
    Then The moon "OwnershipMoon" should belong to planet "1"


    #MID5 Moons should be deleted when their associated planet is deleted
  @MID5
  Scenario: Validate deletion of associated moons
    Given The user creates a planet named "DeleteTestPlanet"
    And The user creates a moon named "DeleteTestMoon" for planet "DeleteTestPlanet"
    When The user deletes the planet "DeleteTestPlanet"
    Then The moon "DeleteTestMoon" should no longer exist

    #MID6 Moons should support an associated image
  @MID6
  Scenario: Validate moon image association
    When The user submits a moon named "ImageMoon" with a "JPEG" image
    Then The moon "ImageMoon" should have an associated image


#MID7 Moon images should be optional
  @MID7
  Scenario: Validate moon creation without an image
    When The user submits a moon with name "NoImageMoon"
    Then The moon name should be "valid"


#MID8 Moon images should support JPEG and PNG formats
  @MID8
  Scenario Outline: Validate supported moon image formats
    When The user submits a moon named "<moonName>" with a "<format>" image
    Then The moon image submission should be "<result>"

    Examples:
      | moonName | format | result  |
      | JPEGMoon | JPEG   | valid   |
      | PNGMoon  | PNG    | valid   |
      | GIFMoon  | GIF    | invalid |
      | BMPMoon  | BMP    | invalid |