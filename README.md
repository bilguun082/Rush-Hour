# Rush Hour — Two-Player Edition

A two-player Rush Hour game built in **Java 21 / Maven** with a **JavaFX** graphical interface, an embedded **H2** database for persistence, and three canonical **GoF design patterns**.

## Quick Start

```bash
# Build
mvn package -DskipTests

# Run (via JavaFX plugin)
mvn javafx:run

# Run tests
mvn test
```

## Project Structure

```
src/
├── main/java/org/example/rushhour/
│   ├── model/           # Pure domain: Board, Vehicle, Position, Move, GameState, Player
│   ├── ai/              # RandomAiEngine — uniform random 1-turn move sampling
│   ├── pattern/
│   │   ├── strategy/    # MoveStrategy interface + HumanInputStrategy + RandomAiStrategy
│   │   ├── factory/     # BoardLoader abstract + DefaultBoardLoader + JsonBoardLoader
│   │   └── state/       # GameTurnState interface + HumanTurnState + MachineTurnState + GameOverState
│   ├── repository/      # DatabaseManager (H2 JDBC) + GameResultRepository
│   └── ui/              # JavaFX: RushHourApp, GameController, BoardView, GameSceneBuilder, StatusBar
├── main/resources/
│   ├── default_board.json
│   └── schema.sql
└── test/java/org/example/rushhour/
    ├── VehicleMovementTest.java
    ├── BoundaryCollisionTest.java
    ├── TurnAndStateTest.java
    └── AiGenerationTest.java
```

## Design Patterns

| Pattern | Interface | Implementations | Why |
|---------|-----------|-----------------|-----|
| **Strategy** | `MoveStrategy` | `HumanInputStrategy`, `RandomAiStrategy` | Decouples move selection from the controller; swapping human ↔ AI needs zero controller changes |
| **Factory Method** | `BoardLoader` | `DefaultBoardLoader`, `JsonBoardLoader` | Decouples level loading; `BoardLoaderFactory` selects the loader at runtime |
| **State** | `GameTurnState` | `HumanTurnState`, `MachineTurnState`, `GameOverState` | Eliminates if/else cascades for turn logic; `GameOverState` is a provable no-op terminal |

## Game Rules

- **6 × 12** grid, **exit row = 2**
- **Car A** (red, Player 1) — exits the **right** edge (phantom column 12)
- **Car B** (purple, AI) — exits the **left** edge (phantom column −1)
- Click a vehicle to select it, set steps with the spinner, then press a direction arrow
- AI plays automatically after each human move

## Database

H2 file-based database at `./data/rushhour_db`. Schema:

```sql
CREATE TABLE IF NOT EXISTS game_results (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    played_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    board_rows       INT NOT NULL,
    board_cols       INT NOT NULL,
    winner           VARCHAR(20) NOT NULL,
    total_moves      INT NOT NULL,
    duration_seconds INT
);
```

To inspect after a game:
```
java -cp ~/.m2/repository/com/h2database/h2/2.2.224/h2-2.2.224.jar org.h2.tools.Shell
URL: jdbc:h2:./data/rushhour_db
SELECT * FROM game_results;
```
