# Structure Class Diagram (UI and Navigation)

**Issue:** #22  

---

## Description

This structure class diagram shows the UI screens, components, board rendering classes, and navigation system for the multiplayer game platform. It defines what the user sees and interacts with, while delegating other logic to backend services built by other teams.

As the CLIENT/UI sub-team, we're handling everything on the user-facing side. This includes all the screens players navigate through - login, lobby, game room, profile, and leaderboard. Each screen has its own job, but they all share common functionality like showing/hiding and handling input, which is why they extend from BaseScreen. The lobby is the main hub composed of several UI components: TopNavBar for navigation, ChatPanel for messaging, GameListPanel for browsing games, and MatchmakingPanel for finding opponents. We used composition here because these components only make sense as parts of the lobby, not standalone screens.

For game rendering, we created an abstract GameBoard class that handles common grid operations, with specific implementations for TicTacToeBoard and ConnectFourBoard. This lets us add new games later without rebuilding everything. Our UI connects to backend services from other teams - Platform Core (Issue #5) for matchmaking and user authentication, and Game Engine (Issue #21) for move validation and game logic. We show these as dependencies but don't define them since that's their responsibility.

---

## Classes Defined

### Screens
- **BaseScreen** (abstract) - Common screen functionality
- **LoginScreen** - Authentication UI
- **LobbyScreen** - Main hub for browsing and matchmaking
- **GameRoomScreen** - Active game display
- **ProfileScreen** - User profile and stats
- **LeaderboardScreen** - Rankings

### Components
- **TopNavBar** - Navigation and search
- **ChatPanel** - Messaging
- **GameListPanel** - Game browser
- **GameCard** - Individual game display
- **MatchmakingPanel** - Matchmaking controls
- **UserPanel** - User info

### Board Rendering
- **GameBoard** (abstract) - Base board class
- **TicTacToeBoard** - Tic-tac-toe rendering
- **ConnectFourBoard** - Connect Four rendering

### Navigation
- **NavigationController** - Screen transitions

---

## Integration Points

UI screens depend on backend services from:
- **Platform Core (Issue #5):** MatchmakingService, UserService
- **Game Engine (Issue #21):** GameEngine

These are shown as dependencies but not fully defined, as they belong to other teams.

---

## PlantUML Code
```plantuml
@startuml 
title Structure Class Diagram - UI and Navigation 

skinparam classAttributeIconSize 0

' UI Screen Classes
abstract class BaseScreen {
  - title: String
  - isVisible: boolean
  - scene: Scene
  + show(): void
  + hide(): void
  + render(): void
  + handleInput(): void
}

class LoginScreen {
  - usernameField: TextField
  - passwordField: PasswordField
  + login(): void
  + authenticate(): void
  + showError(message: String): void
}

class LobbyScreen {
  - topNav: TopNavBar
  - chatPanel: ChatPanel
  - gameListPanel: GameListPanel
  - userPanel: UserPanel
  - matchmakingPanel: MatchmakingPanel
  + joinGame(gameId: String): void
  + refresh(): void
  + searchUsers(query: String): void
  + showLeaderboard(): void
}

class GameRoomScreen {
  - gameBoard: GameBoard
  - playersList: List<Player>
  - gameChat: ChatPanel
  - turnIndicator: TurnIndicator
  + makeMove(position: int): void
  + leaveGame(): void
  + updateBoard(): void
  + displayTurn(): void
}

class ProfileScreen {
  - username: String
  - stats: PlayerStats
  - matchHistory: List<Match>
  + viewHistory(): void
  + editProfile(): void
  + displayStats(): void
}

class LeaderboardScreen {
  - rankings: List<PlayerRank>
  - filterOptions: FilterOptions
  + refresh(): void
  + filterByGame(gameType: String): void
  + displayRankings(): void
}

' UI Components
class TopNavBar {
  - logo: Image
  - searchBar: TextField
  + search(query: String): void
  + navigateHome(): void
}

class ChatPanel {
  - messages: List<Message>
  - chatMode: ChatMode
  - inputField: TextField
  + sendMessage(text: String): void
  + toggleMode(mode: ChatMode): void
  + displayMessage(message: Message): void
}

class GameListPanel {
  - games: List<Game>
  - gameCards: List<GameCard>
  + browseGames(): void
  + displayGames(): void
  + refreshList(): void
}

class GameCard {
  - gameName: String
  - activePlayers: int
  - thumbnail: Image
  + join(): void
  + browse(): void
  + updatePlayerCount(): void
}

class MatchmakingPanel {
  - mode: MatchmakingMode
  - onlinePlayers: int
  + selectRandomGame(): void
  + selectSpecificGame(): void
  + updateOnlineCount(): void
}

class UserPanel {
  - username: String
  - userIcon: Image
  + viewProfile(): void
  + signOut(): void
}

' Game Board Classes
abstract class GameBoard {
  # gridSize: int
  # cells: List<Cell>
  + {abstract} render(): void
  + updateCell(position: int, value: String): void
  + clear(): void
}

class TicTacToeBoard {
  - boardState: String[][]
  + render(): void
  + isValidMove(position: int): boolean
}

class ConnectFourBoard {
  - columns: int
  - rows: int
  + render(): void
  + dropPiece(column: int): void
}

' Navigation Controller
class NavigationController {
  - currentScreen: BaseScreen
  - screenStack: Stack<BaseScreen>
  + navigateTo(screen: BaseScreen): void
  + goBack(): void
  + getCurrentScreen(): BaseScreen
}

' Backend Services (from other teams)
class MatchmakingService <<Platform Core>> {
}

class GameEngine <<Game Engine>> {
}

class UserService <<Platform Core>> {
}

' Inheritance
BaseScreen <|-- LoginScreen
BaseScreen <|-- LobbyScreen
BaseScreen <|-- GameRoomScreen
BaseScreen <|-- ProfileScreen
BaseScreen <|-- LeaderboardScreen

GameBoard <|-- TicTacToeBoard
GameBoard <|-- ConnectFourBoard

' Composition
LobbyScreen *-- TopNavBar
LobbyScreen *-- ChatPanel
LobbyScreen *-- GameListPanel
LobbyScreen *-- UserPanel
LobbyScreen *-- MatchmakingPanel

GameListPanel *-- "0..*" GameCard

GameRoomScreen *-- GameBoard
GameRoomScreen *-- ChatPanel

' Navigation
NavigationController --> BaseScreen : navigates

' Dependencies
LobbyScreen ..> MatchmakingService : <<uses>>
GameRoomScreen ..> GameEngine : <<uses>>
ProfileScreen ..> UserService : <<uses>>
LoginScreen ..> UserService : <<uses>>

note right of MatchmakingService
  Backend service defined
  in Issue #5 (Platform Core)
end note

note right of GameEngine
  Backend service defined
  in Issue #21 (Game Engine)
end note

@enduml
``` 