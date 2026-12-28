# Defect Report

---
DEF-001: PNG uploads for moons and planets fail (System Layer)

Priority: Medium

Objective: Verify that moons and planets can be created with a JPEG or PNG image. Will reject unfamiliar formats.

Actions Performed:
1. Logged into the application.
2. Selected “Moon” in the drop-down. Entered a name and planet ID. Attached a .png file and clicked Submit.
3. Selected Planet in the drop-down. Entered the planet name. Attached a '.png' file and clicked Submit.
4. Repeat submissions with different image formats.

Expected Result: PNG is supported. Moons and planets should be created and appear in the table. Unsupported formats should be rejected.

Actual Result:
- Neither the new moon nor the new planet was added to the table. And no error alert appeared.
- The database has no new moon row, causing the moon not to be saved.
- JPEG uploads

Conclusion: Application failed to meet the PNG image requirement for the moon and planet.

---

DEF-002: Registering with an existing username gives no error message (System Layer)

Priority: Low

Objective: Verify that usernames must be unique and that the user is told when the username is taken.

Actions Performed:
1. Open the registration page.
2. Enter a reused username and password.
3. Click Create.

Expected Result: The registration should be rejected and an error message informing the user that the username is already taken.

Actual Result:
- No alert appears.
- Test validate username uniqueness fails.

Conclusion: The application failed to meet the user feedback expectation. The user receives no feedback even after the backend rejects the requests correctly.

---

DEF-003: Users can interact with other users' resources (System and API Layer)

Priority: ***Highest***

Objective: Verify that authenticated users can only view, access, and modify resources belonging to their own accounts.

Actions Performed:
1.	Logged into the application as Batman and inspected the page to verify that Superman's resources were not displayed.
2.	Repeated the process while logged in as Superman to verify that Batman's resources were not displayed.
3.	Used Postman to authenticate as Batman.
4.	While authenticated as Batman, manually sent an API request attempting to retrieve Superman's planet resources: GET http://localhost:8080/planetarium/user/2/planet
5.	Attempted to delete Superman's Mars resource using the following request: DELETE http://localhost:8080/planetarium/user/2/planet/Mars

Expected Result: Authenticated users should only be able to access, view, create, update, or delete resources associated with their own accounts. Requests attempting to access or modify another user's resources should be rejected with an appropriate authorization error.

Actual Result:
- Batman and Superman could not see each other's resources through the normal application interface.
- However, while authenticated as Batman, direct API requests successfully accessed Superman's planet resources.
- Batman was also able to delete Superman's Mars resource through a direct API request.

Security Impact: This behavior indicates a potential Broken Object Level Authorization (BOLA) vulnerability, also commonly associated with Insecure Direct Object Reference (IDOR). An authenticated user can manipulate user identifiers in API requests to access or delete resources belonging to other users.

Conclusion: The application failed this security requirement. Although the user interface correctly separates resources between accounts, the backend API does not adequately enforce resource ownership. Authorization must be enforced server-side rather than relying on the user interface to restrict access.

---

DEF-004: Incorrect error message given when creating planet/moon with invalid owner (API and Service Layer)

Priority: Low

Objective: Verify that the message "Invalid owner identifier" and "Invalid planet identifier" is given when a user
tries to create planet or moon with an owner ID that doesn't exist.

Actions Performed:
1. Logged in as Batman
2. Made POST request to "http://localhost:8080/planetarium/user/-1/planet" with body `{"planetName": "TestPlanet", "ownerId": -1}`
3. Made POST request to "http://localhost:8080/planetarium/planet/-1/moon" with body `{"moonName": "TestMoon", "ownerId": -1}`
4. Executed `MoonServiceImp.createMoon()` using a Moon object with `planetId: -1`

Expected Result: For planets, the message "Invalid owner identifier" and for moons, "Invalid planet identifier"

Actual Result: For planets, the message "Could not create Planet" and for moons, "Could not create new moon"

Conclusion: The application failed to give the correct error message.

---

DEF-005: Database does not check for invalid image types (Repository Layer)

Priority: Low

Objective: Verify that the database checks the image type and returns an exception when the type is incorrect

Actions Performed:
1. Executed `PlanetDaoImp.createPlanet()` with a Planet object containing a GIF image.
2. Executed `MoonDaoImp.createMoon()` with a Moon object containing a GIF image.

Expected Result: A SQLException to be thrown with a message detailing what constraint was broken.

Actual Result: No exception was thrown and the planet/moon was created successfully.

Conclusion: The database does not check for invalid image types. Because it is a SQLite database, that functionality
is not possible. Other databases can implement this feature.

---

DEF-006: Service layer does not check for ownership before deleting a moon (Service Layer). Similar to DEF-003

Priority: **High**

Objective: Verify a user cannot delete a moon belonging to another user

Actions Performed: Executed `MoonServiceImp.deleteMoon()` with a Moon object containing details belonging to
Superman (assuming Batman is logged in)

Expected Result: A MoonFail exception with the message "Invalid planet identifier"

Actual Result: No exception was thrown

Conclusion: The Moon Service layer does not perform any checks before calling the Repository Layer to
delete the moon.

---

DEF-007: Incorrect error message creating user with invalid password (Service Layer)

Priority: Low

Objective: Verify the message "Invalid password" is returned when creating a user with an invalid password

Actions Performed: Executed `UserServiceImp.createUser()` with a User object containing `"password": "_Passw0rd"`

Expected Result: A UserFail exception with the message "Invalid password"

Actual Result: A UserFail exception with the message "Failed to create user, please try again"

Conclusion: The User Service layer does not check that the password must begin with a letter.