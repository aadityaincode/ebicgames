## Platform Use Case Descriptions ##

### UC-01: Create account ###

Primary actor: User
Goal: Register Profile.
Preconditions: User does not have an existing account.
Trigger: User selects "Create a new Account".

Main success scenario:
User enters required details for account creation.
System validates User Input and Account is created.
System confirms account creation, and logs them in.

Postconditions: Account created, user is now authenticated and logged in.

### UC-02: Login account ###

Primary actor: User
Goal: Authenticate and access dashboard.
Preconditions: User has an account.

Trigger: User selects “Login”.

Main success scenario:
System displays login form.
User enters login credentials.
System validates credentials.
System establishes an authenticated session.
System displays the dashboard.

Postconditions: User is now authenticated.

### UC-03: View Games ###

Primary actor: User
Goal: View a list of available games on the platform.
Preconditions: None.

Trigger: None.

Main success scenario:
System displays a list of available games.

Postconditions: None.

### UC-04: View dashboard ###

Primary actor: Authenticated User
Goal: Access authenticated options (lobby, queue, chat, join game when ready).
Preconditions: User is authenticated.

Trigger: User logs in or navigates to dashboard.

Main success scenario:
System displays dashboard options and current status (in lobby, in queue, game ready, etc.).

Postconditions: None.

### UC-05: View Profiles ###

Primary actor: Authenticated User.
Goal: See other User's profiles.
Preconditions: User is authenticated.

Trigger: User clicks on another user's profile.

Main success scenario:
System displays Profile view of another user (recent games played, elo, win/loss streak).

Postconditions: None.

### UC-06: View Leaderboards ###

Primary actor: Authenticated User.
Goal: See other leaderboard (displayed by wins, matches played, and elo).
Preconditions: User is authenticated, player is looking at a game.

Trigger: User clicks on view leaderboard.

Main success scenario:
System displays game's leaderboard.

Postconditions: None.

### UC-07: View game lobby ###

Primary actor: Authenticated User
Goal: View available game lobbies.
Preconditions: User is authenticated, game lobbies exist.

Trigger: Authenticated User selects a game and chooses “View lobbies”.

Main success scenario:
System displays available lobbies.
System shows lobby participants and lobby chat.

### UC-08: Create game lobby ###

Primary actor: Authenticated User
Goal: Creat a public/private lobby for a specified game.
Preconditions: User is authenticated; User is viewing existing game lobbies.

Trigger: User selects "Create lobby" on the game page.

Main success scenario:
System displays available lobbies (display none if none are available).
Authenticated user selects "Create lobby", (User can set public/private).
System creates lobby, and automatically makes the authenticated user join.
System shows lobby participants and lobby chat.

Postconditions: Lobby is created, and Authenticated User is in the selected lobby.

### UC-09: Join game lobby ###

Primary actor: Authenticated User
Goal: Enter a lobby for a specific game (typically to coordinate and chat).
Preconditions: User is authenticated; User is viewing existing game lobbies.

Trigger: User selects a displayed lobby and chooses “Join lobby”.

Main success scenario:
System displays available lobbies.
Authenticated User joins the lobby (Authenticated User is prompted for the lobby password if its set to private).
System shows lobby participants and lobby chat.

Postconditions: Authenticated User is in the selected lobby.

### UC-10: Enqueue for next available game ###

Primary actor: Authenticated User
Goal: Wait to be matched/assigned into the next available game session.
Preconditions: User is authenticated; game supports queueing.

Trigger: User selects “Enqueue” on a game from the dashboard.

Main success scenario:
System places authenticated user into the queue.
System shows queue status (position, estimated wait, etc. if applicable).
When a session is available, the system notifies the user that the game is ready.

Postconditions: User is either still queued or has a “game ready” status.

### UC-11: Chat ###

Primary actor: Authenticated User
Goal: Send/receive chat messages.
Preconditions: User is authenticated, User is in an active lobby.

Trigger: User opens chat UI (In Lobby).

Main success scenario:
User enters a message.
System broadcasts the message to the lobby channel.
User receives messages from others.

Postconditions: Chat history updated.

### UC-12: Join game ###

Primary actor: Authenticated User
Goal: Enter the active game session once it starts.
Preconditions: User is authenticated; In Matchmaking/Or in a Lobby.

Trigger: Matchmaking (Player selects Join Game). Lobby (Host selects Start Game).

Main success scenario:
System verifies the user is assigned to the session.
System connects the user to the game session.
System displays the game.

Postconditions: User is in actively searching for a game or is in a lobby.
