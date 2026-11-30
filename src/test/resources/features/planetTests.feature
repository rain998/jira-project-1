Feature: Planet requirements in the browser
  Background:
    Given I log in as Batman

  # PID1, PID2, PID6: workbook data rows 16-21
  Scenario Outline: Planet name validation without an image
    When I submit a planet named "<name>"
    Then the planet submission should be "<result>" in the browser
    Examples:
      | name                            | result  |
      | p                               | valid   |
      | Planet00000000000000000000000   | valid   |
      |                                 | invalid |
      | Planet0000000000000000000000000 | invalid |
      | Planet_- 2                      | valid   |
      | Planet_- 2%                     | invalid |

  # PID3, AID2: seed names are reserved
  Scenario Outline: A seed planet name cannot be reused
    When I submit a planet named "<name>"
    Then the planet submission should be "invalid" in the browser
    Examples:
      | name  |
      | Earth |
      | Mars  |

  # PID3: names are unique
  Scenario: A planet name cannot be reused
    When I submit a planet named "Unique Planet"
    Then the planet should appear in Batman's table
    When I submit a planet named "Unique Planet" again
    Then the duplicate planet should be rejected

  # PID4: planets belong to their creator
  Scenario: Batman sees his planet and Superman does not
    When I submit a planet named "Owned Planet"
    Then the planet should appear in Batman's table
    When I log out and log in as Superman
    Then I should not see the planet named "Owned Planet"

  # PID5, PID7: image upload (workbook rows 25-27)
  Scenario Outline: Planet image formats
    When I submit a planet named "<name>" with a <format> image
    Then the planet image submission should be "<result>" in the browser
    Examples:
      | name       | format | result  |
      | JPG Planet | JPEG   | valid   |
      | PNG Planet | PNG    | valid   |
      | GIF Planet | GIF    | invalid |
