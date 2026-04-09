# EBICGames — Multiplayer Gaming Platform

![EBICGames Logo](src/main/resources/ca.ucalgary.seng300/images/Logo.png)
A JavaFX-based multiplayer gaming platform featuring real-time gameplay, player authentication, and persistent player profiles.

---

## Features

- **Multiple Games**: Connect Four, Tic Tac Toe, and Rock Paper Scissors
- **Player Authentication**: Secure login and signup system
- **Player Profiles**: User accounts with persistent statistics and game history
- **Real-time Multiplayer**: Network-based gameplay with live notifications
- **Turn Notifications**: Push notifications for game turn updates
- **Game Statistics**: Track wins, losses, and player rankings

---

## Tech Stack

- **Language**: Java 25+
- **UI Framework**: JavaFX
- **Build Tool**: Maven
- **Architecture**: Layered architecture with core logic, services, networking, and UI components

---

## How to Run

### System Requirements

Confirm you have **all** of the following:

- **JDK 25** installed
- **IntelliJ IDEA** (Community or Ultimate) — recommended
- Git installed

### Setup Steps

#### 1. Clone the Repository

```bash
git clone <repo-url>
cd <repo-directory>
```

#### 2. Open the Project in IntelliJ

1. Open IntelliJ IDEA
2. Choose **Open**
3. Select the root folder of the repository
4. When prompted:
   - Trust the project
   - Allow IntelliJ to import the Maven project

#### 3. Verify the JDK in IntelliJ

1. Go to **File → Project Structure → Project**
2. Confirm:
   - Project SDK: **JDK 25**
   - Language level: **25**

### Running the Application

This application requires both a **server** and a **client** to run.

#### Step 1: Start the Server

**Option A - Run ServerApp in IntelliJ (Recommended)**

1. Open the file [src/main/java/ca/ucalgary/seng300/app/ServerApp.java](src/main/java/ca/ucalgary/seng300/app/ServerApp.java)
2. Right-click on the file and select **Run 'ServerApp'**
3. The server will start on port 3000.

**Option B - Run Server from Terminal (macOS, Linux, and Windows)**

From the project root directory:

```bash
mvn exec:java -Dexec.mainClass="ca.ucalgary.seng300.app.ServerApp"
```

The server will start on port 3000. You should see Javalin startup messages.

> **Note**: If you get "Port already in use", kill any existing process: `lsof -i :3000` (macOS/Linux) or `netstat -ano | findstr :3000` (Windows), then try again.

#### Step 2: Start the Client (in a new terminal or IntelliJ window)

You can start one or multiple clients in parallel to test multiplayer gameplay.

**Option A - Run from the Terminal (Recommended for Multiple Clients)**

This project uses the Maven Wrapper — no need to install Maven separately.

**macOS or Linux:**
```bash
./mvnw javafx:run
```

**Windows (PowerShell):**
```bash
.\mvnw.cmd javafx:run
```

> **Tip**: Open multiple terminal sessions and run this command in each to spawn multiple game clients for testing multiplayer gameplay.

**Option B - Run in IntelliJ (Single Client)**

1. Open the Maven tool window
2. Expand: **Project → Plugins → javafx**
3. Double-click: **javafx:run**

A JavaFX window should open.

Alternatively, create a run configuration in IntelliJ for convenience:

1. Go to **Run → Edit Configurations**
2. Click **+ New**
3. Select **Maven**
4. Set:
   - **Name**: `javafx:run`
   - **Command**: `javafx:run`
5. Click **OK**
6. Now you can run from **Run → Run 'javafx:run'**

### Important: Do NOT Run MainApp Directly

Do not click the green Run button on MainApp in IntelliJ. This will result in a `JavaFX runtime components are missing` error. Always use `javafx:run` instead.

### Expected Result

- Server terminal shows: `Listening on http://localhost:3000/` and `Javalin started in Xms \o/`
- A JavaFX window opens for the client
- No Java runtime errors appear
- You're ready to use the application

---

## Project Architecture

### High-Level Overview

The application follows a layered architecture:

- **Core Layer** (`core/`): Game logic, state management, and business rules
- **Service Layer** (`service/`): Application services for authentication, profiles, and game management
- **Networking Layer** (`NetworkingBusses/`): Real-time multiplayer communication
- **UI Layer** (`ui/`): JavaFX controllers and views
- **Domain Layer** (`domain/`): Data models and entities
- **Game Engines** (`game/engine/`): Individual game implementations

For detailed architecture documentation, see the [docs/](docs/) folder:
- State machines: [01 state/](docs/01%20state/)
- Component structure: [02 structure/](docs/02%20structure/)
- Use cases: [03 useCases/](docs/03%20useCases/)
- Sequence diagrams: [04 sequence/](docs/04%20sequence/)

---

## Project Structure

```
ebicgames/
├── src/
│   ├── main/
│   │   ├── java/ca/ucalgary/seng300/
│   │   │   ├── app/              # Application entry point
│   │   │   ├── core/             # Core game logic
│   │   │   ├── domain/           # Data models
│   │   │   ├── game/             # Game engines and state
│   │   │   ├── service/          # Application services
│   │   │   ├── ui/               # JavaFX controllers
│   │   │   └── NetworkingBusses/ # Network communication
│   │   └── resources/            # FXML files and images
│   └── test/
│       └── java/ca/ucalgary/seng300/
│           ├── games/            # Game logic tests
│           ├── integration/       # Integration tests
│           ├── platform/         # Platform tests
│           └── player/           # Player tests
├── docs/                         # Detailed architecture documentation
├── pom.xml                       # Maven configuration
└── mvnw, mvnw.cmd              # Maven Wrapper scripts
```

---

## Running Tests

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=<GameLogicTest>
```

Replace `<GameLogicTest>` with the actual test class name.

**From IntelliJ:**
1. Right-click on the test file (e.g., `GameLogicTest.java`)
2. Select **Run 'GameLogicTest'**

### Run Tests from IntelliJ

1. Right-click on the `src/test` folder or a specific test file
2. Select **Run 'All Tests'** or **Run '[TestClassName]'**
3. View results in the **Run** panel

---

## Team Members

### Backend/Core Logic
- Caleb Gacek
- Aaditya Dhungana
- Denis Torjai
- Quinn Schulz
- Vipula Sundar
- Danny Nguyen
- Maryna Hez

### UI/Frontend
- Kaitlyn Thai
- Alex Oros
- Jose ZEA
- Kevin Hu
- Sonia Popa
- Gurjeet Grewal
- Haider Shah
- Parjyot Pannu

### Testing
- Aaditya Dhungana
- Kaitlyn Thai
- Alex Oros
- Sonia Popa
- Justin Speers
- Quinn Schulz

### Integration
- Caleb Gacek
- Aaditya Dhungana

### Rules & Validation
- Quinn Schulz
- Aaditya Dhungana
- Caleb Gacek
- Denis Torjai
- Danny Nguyen

---

## Troubleshooting

### Common Issues

**JavaFX runtime components are missing**
- **Cause**: Running MainApp directly instead of using `javafx:run`
- **Solution**: Use Maven to run the project (see [How to Run](#how-to-run))

**Wrong JDK version**
- **Cause**: Project SDK is not set to JDK 25
- **Solution**: Go to **File → Project Structure → Project** and set SDK to JDK 25

**Maven dependencies not downloading**
- **Cause**: First run may take time
- **Solution**: Wait 1-2 minutes for Maven to download dependencies. Check internet connection.

**Module not recognized**
- **Cause**: Maven not imported properly
- **Solution**: Right-click `pom.xml` in IntelliJ and select **Add as Maven Project**

