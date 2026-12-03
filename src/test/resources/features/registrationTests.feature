Feature: User Registration
  Background:
    Given The registration system is available

  # UID1 - Usernames must be unique
  Scenario Outline: Validate username uniqueness
    When A user registers with username: "<username>" and password: "<password>"
    Then Username validation should be: "<result>"
    Examples:
      | username |password| result |
      | username01 |Password123| valid |
      | Batman     |Password123| invalid    |

  # UID2 - Username length
  Scenario Outline: Validate username length
    When A user registers with username: "<username>" and password: "<password>"
    Then Username validation should be: "<result>"
    Examples:
      | username |password| result |
      | Ab3_- |Password123   | valid |
      | Ab3_-0000000000000000000000000 |Password123| valid |
      | Ab3_ |Password123                          | invalid |
      | Ab3_-000000000000000000000000000 |Password123| invalid |

  # UID3 - Password length
  Scenario Outline: Validate password length
    When A user registers with password: "<password>" and username: "<username>"
    Then Password validation should be: "<result>"
    Examples:
      |username| password | result |
      |Username01| Pass0 | valid |
      |Username02| Password-_00000000000000000000 | valid |
      |Username03| Pas0 | invalid |
      |Username04| Password00000000000000000000000 | invalid |

  # UID4 - Username must start with a letter
  Scenario Outline: Validate username starts with a letter
    When A user registers with username: "<username>" and password: "<password>"
    Then Username validation should be: "<result>"
    Examples:
      | username |password| result |
    # | username | valid | #This line is redundant (line 20)
      | _InvalidUsername |Password123| invalid |
      | 1InvalidUsername |Password123| invalid |

  # UID5 - Password must start with a letter
  Scenario Outline: Validate password starts with a letter
    When A user registers with password: "<password>" and username: "<username>"
    Then Password validation should be: "<result>"
    Examples:
      |username| password | result |
    # | Password-_00000000000000000000 | valid | #This line is redundant (line 31)
      |Username05| _password | invalid |
      |Username06| 1password | invalid |

  # UID6 - Username supports uppercase, lowercase, numeric, dashes, and underscores
  Scenario Outline: Validate allowed username characters
    When A user registers with username: "<username>" and password: "<password>"
    Then Username validation should be: "<result>"
    Examples:
      | username |password| result |
    # | Ab3_-    | valid  | #This line is redundant (line 20)
      | Username% |Password123| invalid |

  # UID7 - Password must contain lowercase, uppercase, and numeric characters
  Scenario Outline: Validate password requirements
    When A user registers with password: "<password>" and username: "<username>"
    Then Password validation should be: "<result>"
    Examples:
      |username| password | result |
    # | Password-_00000000000000000000 | valid | #This line is redundant (line 32)
      |Username08| Password-_0% | invalid |
      |Username09| password | invalid |

  # UID8 - Passwords should support dashes and underscores
  # This scenario seems redundant
  #Scenario Outline: Validate dashes and underscores are allowed
   # When A user registers with password: "<password>"
    #Then Password validation should be: "<result>"
    #Examples:
    #| password | result |
    # | Password-_00000000000000000000 | valid | #This line is redundant (line 32)
    # Sad path really isn't necessary since we're only checking if those characters are supported