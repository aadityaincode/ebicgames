

UС Diagram (Authentication UC Descriptions)
Use Case ID UC-A1
## Use Case Name Login
## Primary Actor Player
Description This use case describes how a registered player logs into the platform.
The use case begins when the player selects the Login option and ends when the player is
successfully authenticated, or the login attempt fails.
## Preconditions
- The player has an existing account
- The player is not currently logged in
Trigger The player selects the Login option.
## Main Flow
(Basic)
- The player enters username/email and password.
- The system validates the provided credentials.
- The system creates an authenticated session.
- The system grants the player access to the platform.
## Alternative Flows
- A1: Invalid credentials → system displays an error message and allows retry.
- A2: Authentication service unavailable → system displays an error message.
## Postconditions
## (success)
- The player is authenticated and has an active session.


Use Case ID UC-A2
## Use Case Name Register / Create Account
## Primary Actor Player
Description This use case describes how a new player creates an account on the platform.
The use case begins when the player selects the Register option and ends when the account
is successfully created.
## Preconditions
- The player is not logged in
- The username/email is not already in use
Trigger The player selects the Register / Create Account option.
## Main Flow
(Basic)
- The player enters the required registration information.
- The system validates the provided information.
- The system creates a new player account.
- The system confirms successful registration.
## Alternative Flows
- A1: Username/email already exists → system displays an error message.
- A2: Invalid or incomplete input → system requests corrected information.
## Postconditions
## (success)
- A new player account exists
- The player can proceed to log in


Use Case ID UC-A3

## Use Case Name Reset / Forgot Password
## Primary Actor Player
Description This use case describes how a player resets a forgotten password.
The use case begins when the player selects the Reset/Forgot Password option and ends when
the password is successfully updated.
## Preconditions
- The player is not logged in
- The player has an existing account
Trigger The player selects the Reset / Forgot Password option from the Login screen.
## Main Flow
(Basic)
- The player provides an account identifier (e.g., email or username).
- The system initiates the password reset process.
- The player sets a new password.
- The system confirms the password reset.
## Alternative
## Flows
- A1: Account identifier not found → system displays a neutral message.
- A2: Reset link or code expired/invalid → system allows retry.
## Postconditions
## (success)
- The player’s password is updated
- The player can log in using the new password

Use Case ID UC-A4
## Use Case Name Logout
## Primary Actor Player
Description This use case describes how a logged-in player logs out of the platform.
The use case begins when the player selects the Logout option and ends when the session
is terminated.
## Preconditions
- The player is logged in
Trigger The player selects the Logout option.
Main Flow (Basic) 1. The player initiates the logout action.
- The system terminates the active session.
- The system returns the player to the Login screen.
## Alternative Flows
- A1: Session already expired → system redirects to Login screen.

## Postconditions
## (success)
- The player is logged out
- The active session is terminated
