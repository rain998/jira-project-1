# Test Reports
## User Acceptance Test Report
User Story: User Registration
UAT Score: 3 – Good
The registration process was generally intuitive and easy to use. Users can navigate to the registration page, enter a username and password, and submit the form without unnecessary steps. The application provides a straightforward experience, and successful registration confirms that the account has been created. During testing, the unique username validation test revealed a minor issue: when attempting to register with a username that already exists, the application did not display the expected alert message. Although the duplicate username test did not produce the expected user feedback, the registration functionality otherwise worked as intended. The interface is functional and sufficiently clear, but improved feedback for invalid registration attempts would make the experience more user-friendly and inspire greater confidence.


User Story: Secure User Login
UAT Score: 1 – Bad
Although the login process allows users to successfully authenticate and access the Planetarium, testing revealed a serious security flaw. By sending HTTP requests directly, it is possible to access other users' moon data and delete their moons without proper authorization. This means the application does not adequately restrict users to their own resources. This behavior undermines user privacy, account security, and confidence in the application. While the login interface itself is straightforward and easy to use, the underlying authorization controls do not meet the expectations of a secure user experience. The application requires significant security improvements before this User Story can be considered successfully fulfilled.


User Story: View Planets and Moons
UAT Score: 3 – Good
The Planetarium makes it easy for users to view the planets and moons they have added. The information is presented clearly, allowing users to review their findings without unnecessary navigation or complicated steps. The interface provides an intuitive experience, and the ability to access previously added information makes tracking discoveries convenient. The viewing functionality worked as intended during testing, providing a smooth and reliable experience that meets the user's expectations.


User Story: Add New Planets and Moons
UAT Score: 3 – Good
The process of adding new planets and moons is intuitive and straightforward. Users can enter the necessary information and submit their findings without difficulty. The application successfully adds new entries to the Planetarium and makes them available for users to view. The workflow is easy to follow, and the interface provides a convenient way to update personal findings. The functionality worked as intended during testing and provides an excellent user experience.


User Story: Remove Planets and Moons
UAT Score: 2 – Ok
The application provides a straightforward way for users to remove planets and moons from their Planetarium. The removal process is easy to understand and allows users to correct or update their findings without unnecessary complications. During testing, the application successfully removed the selected entries, and the changes were reflected in the Planetarium. The workflow is intuitive, efficient, and fulfills its intended purpose, providing an excellent user experience. However, there is a major security issue where users can delete other users' planets and moons.

## Security Test Report
SEC-001: Passwords Never Visible in Plaintext

Status: ***PASS***

Objective: Verify that user passwords are not exposed in plaintext through the application's user interface, DOM, or login API response.

Actions Performed:
1.	Opened all application pages and inspected the login and registration pages.
2.	Used XPath to locate password-related elements and entered a test password to verify that it was not visibly displayed in plaintext.
3.	Logged into the application as Batman.
4.	Inspected the DOM using XPath to determine whether Batman's password was exposed anywhere on the page.
5.	Reviewed the login POST request log to inspect the request body and API response.

Expected Result: Passwords should not be visible in the application interface or returned in plaintext in API responses.

Actual Result:
-	Passwords were not observed in plaintext in the inspected DOM elements.
-	The login API response returned the password field as null.
-	No password exposure was identified during the performed checks.

Conclusion: The application passed the password visibility checks performed. No plaintext password exposure was observed in the inspected interface or login response.

---

SEC-002: Users Can Only Interact With Their Own Resources

Status: ***FAIL Major***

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

SEC-003: Only Authenticated Users Can Access the Home Page
 
Status: ***PASS***

Objective: Verify that unauthenticated users cannot access the application's protected home page or protected API endpoints.

Actions Performed:
1.	Without logging into the application, navigated directly to: http://localhost:8080/planetarium
2.	Verified whether the protected home page was accessible without authentication.
3.	Used Postman to send API requests without first authenticating.
4.	Inspected the HTTP response status codes.

Expected Result: Unauthenticated users should not be able to access protected application pages or API endpoints. Requests made without valid authentication should be rejected with HTTP 401 Unauthorized.

Actual Result:
- The protected home page was not displayed when accessed without authentication.
- API requests made without authentication returned HTTP 401 Unauthorized.
- No unauthorized access to the protected resources was observed.

Conclusion: The application passed this security requirement. Authentication checks successfully prevented unauthenticated access to the protected home page and API endpoints.

## Defect Report
DEF-001: PNG uploads for moons and planets 

Status: Fail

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

DEF-002: Registering with an existing username gives no error message

Status: Fail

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
