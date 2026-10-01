# Rush Hour — Two-Player NxM Edition

A complete, extensible, and thoroughly tested implementation of **Two-Player Rush Hour** on an **$N \times M$ rectangular board**, featuring a **command-line interface**, an interactive **2-person game board editor**, a **uniform-random machine opponent**, local **relational database persistence (H2)**, structured **game logging**, three **GoF design patterns** (Strategy, Factory Method, State), and **60 comprehensive automated tests**.

---

## 1. Quick Start

### Build & Run Tests
```bash
# Set JAVA_HOME if needed
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home

# Compile and execute the full test suite (60 unit & integration tests)
mvn test

# Package executable JAR
mvn package -DskipTests

# Run the interactive console interface
java -cp target/rushhour-1.0-SNAPSHOT.jar:target/classes:$(mvn dependency:build-classpath | grep -A 1 'Dependencies classpath:' | tail -1) org.example.rushhour.ui.ConsoleUI
# Or run directly with Maven exec:
mvn compile exec:java -Dexec.mainClass="org.example.rushhour.ui.ConsoleUI"
```

---

## 2. Project Architecture & Layering

```
src/
├── main/
│   ├── java/org/example/rushhour/
│   │   ├── model/           # Pure domain logic (100% pure Java, zero UI or DB imports)
│   │   │   ├── Board.java         # N×M grid, ray-cast collision detection, exit checks
│   │   │   ├── Vehicle.java       # Vehicle entity: head position, length, orientation, target flag
│   │   │   ├── Position.java      # Immutable record (0-indexed row, 0-indexed col)
│   │   │   ├── Orientation.java   # HORIZONTAL (left/right) vs VERTICAL (up/down)
│   │   │   ├── Move.java          # Immutable record (vehicle, signed integer delta)
│   │   │   ├── Player.java        # Human vs AI player entity
│   │   │   └── GameState.java     # Match container: turn sequencing, timers, winner
│   │   ├── ai/              # Machine opponent
│   │   │   └── RandomAiEngine.java # 1-turn reachable state space enumeration + uniform 1/K sampling
│   │   ├── pattern/         # GoF Design Patterns
│   │   │   ├── strategy/    # Strategy Pattern: MoveStrategy, HumanConsoleStrategy, RandomAiStrategy
│   │   │   ├── factory/     # Factory Method Pattern: BoardLoader, DefaultBoardLoader, JsonBoardLoader, TxtBoardLoader, BoardLoaderFactory
│   │   │   └── state/       # State Pattern: GameTurnState, TurnContext, HumanTurnState, MachineTurnState, GameOverState
│   │   ├── repository/      # Relational DB Persistence (H2 / JDBC PreparedStatement)
│   │   │   ├── DatabaseManager.java       # Connection lifecycle & schema auto-migration
│   │   │   ├── GameResultRepository.java  # Match history & duration persistence
│   │   │   └── BoardRepository.java       # Board Editor layout persistence (JSON in SQL)
│   │   ├── logging/         # Game Logging
│   │   │   └── GameLogger.java            # JUL wrapper writing to rushhour.log + console
│   │   └── ui/              # Command-line presentation & Board Editor
│   │       ├── ConsoleUI.java        # Main interactive CLI application & menus
│   │       ├── BoardEditor.java      # Interactive 2-person NxM board editor with DB save/load
│   │       ├── GameSession.java      # Game loop controller implementing TurnContext
│   │       ├── BoardRenderer.java    # ASCII board visualizer with exit indicators
│   │       ├── CoordinateParser.java # User coordinate (a1..l6) <-> 0-indexed Position converter
│   │       └── MoveParser.java       # Command interpreter with support for direction aliases
│   └── resources/
│       ├── schema.sql         # DDL statements for H2 database
│       ├── default_board.json # Level configuration in JSON
│       └── default_board.txt  # Level configuration in TXT
└── test/
    └── java/org/example/rushhour/
        ├── VehicleMovementTest.java          # 11 tests: axis enforcement, long slides, obstacles
        ├── BoundaryCollisionTest.java        # 11 tests: grid edges, phantom exit cells, win logic
        ├── AiGenerationTest.java             # 5 tests: 1-turn state space, locked board, uniform sampling
        ├── TurnAndStateTest.java             # 7 tests: human first, state transitions, game over no-op
        ├── BoardEditorAndValidationTest.java # 8 tests: custom NxM, vehicle add/remove, DB board persistence
        ├── BoardLoaderTest.java              # 6 tests: Default, JSON, TXT loaders & fallbacks
        ├── CoordinateAndMoveParserTest.java  # 10 tests: coordinate mappings & move command syntax
        └── DatabaseRepositoryTest.java       # 2 tests: JDBC transactions, table schema, recent match queries
```

---

## 3. Game Rules & Mechanics

1. **Board Grid:** An $N \times M$ grid ($N$ rows, $M$ columns). By default, $N=6, M=12$.
   - Columns are indexed with letters: `a, b, c, ...`
   - Rows are numbered from top to bottom: `1, 2, 3, ... N`
   - The core game engine is independent of this coordinate notation and uses internal 0-indexed `Position(row, col)`.
2. **Hero Cars & Exit Conditions:**
   - **Hero Car A (Player 1 - Human):** Horizontal car aiming for the **rightmost edge** (phantom column $M$).
   - **Hero Car B (Player 2 - Machine):** Horizontal car aiming for the **leftmost edge** (phantom column $-1$).
   - Cars A and B can reside on independent, separate rows.
   - Win condition: A hero car successfully slides out of the grid boundaries through its assigned margin exit coordinate.
3. **Contiguous Sliding & Ray-Cast Check:**
   - On their turn, a player may select **any** vehicle (their hero car, opponent hero car, or any neutral obstacle) and slide it along its fixed axis.
   - Long slides permitted: a car may slide any distance $\Delta$ across contiguous empty cells.
   - Vehicles cannot jump, rotate, or overlap.
4. **Machine Player Algorithm:**
   - Evaluates all possible board transitions reachable in exactly 1 turn across all vehicles.
   - Selects one move uniformly at random ($1/K$ probability).

---

## 4. GoF Design Patterns

| Pattern | Interfaces & Classes | Role & Benefit in Project |
| :--- | :--- | :--- |
| **Strategy** | `MoveStrategy`<br>├── `HumanConsoleStrategy`<br>└── `RandomAiStrategy` | Decouples move selection from game flow. Swapping human input for AI or a network opponent requires zero changes to the game loop. |
| **Factory Method** | `BoardLoader`<br>├── `DefaultBoardLoader`<br>├── `JsonBoardLoader`<br>└── `TxtBoardLoader`<br>`BoardLoaderFactory` | Decouples level loading from file formats. Adding support for XML or YAML requires only a new subclass without modifying existing loaders (Open/Closed Principle). |
| **State** | `GameTurnState`<br>├── `HumanTurnState`<br>├── `MachineTurnState`<br>└── `GameOverState`<br>`TurnContext` | Replaces `if/else` turn switching. Enforces strict alternation and guarantees `GameOverState` acts as a terminal no-op that blocks unauthorized moves after game end. |

---

## 5. Local SQL Database (H2)

Database is stored at `./data/rushhour_db` in file mode.
Tables:
- **`game_results`**: Records match timestamp, board name, dimensions, winner, total moves, and elapsed seconds.
- **`boards`**: Stores user-created board layouts saved from the Board Editor as JSON strings.

---

## 6. Evaluation Defense Checklist

- **Coordinates:** User notation (`a1` to `l6`) is mapped by `CoordinateParser` to 0-indexed `Position(row=0, col=0)`.
- **Ray-cast collision check:** `Board.canMove()` iterates cell-by-cell between current leading edge and target destination, checking bounds and occupancy.
- **AI 1-turn state space:** `RandomAiEngine.generateAllMoves()` iterates all vehicles, probes both directions cell-by-cell, collecting each distinct reachable distance into a list, and calls `pickRandom()` with uniform $1/K$ sampling.
- **Database transaction:** `GameResultRepository` and `BoardRepository` use `conn.setAutoCommit(false)`, set parameters on `PreparedStatement`, execute, and call `conn.commit()`.
- **GoF patterns:**
  - Strategy: `MoveStrategy` in `org.example.rushhour.pattern.strategy`
  - Factory Method: `BoardLoader` in `org.example.rushhour.pattern.factory`
  - State: `GameTurnState` in `org.example.rushhour.pattern.state`
