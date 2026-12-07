User Story: User Registration
UAT Score: 3 – Good
The registration process was generally intuitive and easy to use. Users can navigate to the registration page, enter a username and password, and submit the form without unnecessary steps. The application provides a straightforward experience, and successful registration confirms that the account has been created. During testing, the unique username validation test revealed a minor issue: when attempting to register with a username that already exists, the application did not display the expected alert message. Although the duplicate username test did not produce the expected user feedback, the registration functionality otherwise worked as intended. The interface is functional and sufficiently clear, but improved feedback for invalid registration attempts would make the experience more user-friendly and inspire greater confidence.


User Story: Secure User Login
UAT Score: 1 – Bad
Although the login process allows users to successfully authenticate and access the Planetarium, testing revealed a serious security flaw. By sending HTTP requests directly, it is possible to access other users' moon data and delete their moons without proper authorization. This means the application does not adequately restrict users to their own resources. This behavior undermines user privacy, account security, and confidence in the application. While the login interface itself is straightforward and easy to use, the underlying authorization controls do not meet the expectations of a secure user experience. The application requires significant security improvements before this User Story can be considered successfully fulfilled.


User Story: View Planets and Moons
UAT Score: 4 – Exceptional
The Planetarium makes it easy for users to view the planets and moons they have added. The information is presented clearly, allowing users to review their findings without unnecessary navigation or complicated steps. The interface provides an intuitive experience, and the ability to access previously added information makes tracking discoveries convenient. The viewing functionality worked as intended during testing, providing a smooth and reliable experience that meets the user's expectations.


User Story: Add New Planets and Moons
UAT Score: 4 – Exceptional
The process of adding new planets and moons is intuitive and straightforward. Users can enter the necessary information and submit their findings without difficulty. The application successfully adds new entries to the Planetarium and makes them available for users to view. The workflow is easy to follow, and the interface provides a convenient way to update personal findings. The functionality worked as intended during testing and provides an excellent user experience.


User Story: Remove Planets and Moons
UAT Score: 4 – Exceptional
The application provides a straightforward way for users to remove planets and moons from their Planetarium. The removal process is easy to understand and allows users to correct or update their findings without unnecessary complications. During testing, the application successfully removed the selected entries, and the changes were reflected in the Planetarium. The workflow is intuitive, efficient, and fulfills its intended purpose, providing an excellent user experience.

