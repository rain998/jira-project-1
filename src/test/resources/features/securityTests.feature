Feature: Security Tests
  This feature covers the three security benchmarks in the SRS

  # SID 1
  Scenario Outline: Passwords should never be visible in plain text
    Given The user is on the login page
    When The user logs in with credentials: "<username>", "<password>"
    Then The password should not be visible in the DOM: "<password>"
    Examples:
    | username | password |
    | Batman | Iamthenight1939 |

  # SID 2
  Scenario Outline: Users should only be able to interact with resources they have added to the Planetarium
    Given The user is on the login page
    When The user logs in with credentials: "<username>", "<password>"
    Then Other user resources should not be visible: "<notMyPlanet>"
    Examples:
    | username | password | notMyPlanet |
    | Batman   | Iamthenight1939 | Mars |
    | Superman | Iamop1938       | Earth  |


  # SID 3
  Scenario: Only logged in Users should be able to access the Planetarium home page
    Given The user is on the login page
    When The user attempts to access planetarium without logging in
    Then Login page should be displayed