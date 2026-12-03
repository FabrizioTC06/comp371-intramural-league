# Campus Intramural League Manager

COMP 371 – Object Oriented Modeling and Design · Final Project (Individual)
Author: Fabrizio Teodor Celis

A console application that helps a campus recreation centre run intramural sports leagues.
League coordinators can create leagues, register teams, schedule matches, record results,
forfeits and cancellations, and view standings. Each sport (Soccer, Basketball, Volleyball)
applies its own roster limits, draw rule and points system. All data is stored in MongoDB.

## Technology

| Item | Version |
|---|---|
| JDK | **21** (`maven.compiler.release` = 21) |
| Build tool | Maven 3.9+ |
| Database | MongoDB Atlas (any MongoDB 6+ server works, including local) |
| MongoDB Java driver | `mongodb-driver-sync` 5.5.1 |
| Tests | JUnit 5.11.4 |

## Build

```bash
mvn clean compile
```

## MongoDB configuration (no credentials are stored in this repository)

The application reads its connection string from the environment variable **`MONGODB_URI`**.
Optionally, `MONGODB_DATABASE` changes the database name (default: `intramural_league`).

1. Create a MongoDB Atlas cluster (the free M0 tier is enough), a database user,
   and allow your IP address under **Network Access**.
2. Copy the connection string from **Connect → Drivers → Java**. It has this shape:
   `mongodb+srv://<username>:<password>@<cluster-host>/`
3. Set the variable before running:
   - **IntelliJ:** Run → Edit Configurations → `Main` → Environment variables →
     `MONGODB_URI=<your connection string>`
   - **Windows PowerShell:** `$env:MONGODB_URI="<your connection string>"`
   - **macOS / Linux:** `export MONGODB_URI="<your connection string>"`
   - **Local MongoDB:** `MONGODB_URI=mongodb://localhost:27017`

Collections created automatically: `leagues`, `teams` (players embedded), `matches`.

## Run the application

- **IntelliJ:** run `comp371.intramural.app.Main` (with `MONGODB_URI` set).
- **Maven:** `mvn compile exec:java`

## Sample data

Choose menu option **9. Load sample data** on first run. It creates:
- *Fall Soccer League* — 4 teams, 4 scheduled matches
- *Winter Basketball League* — 3 teams, 2 scheduled matches

Sample data is only loaded when the database has no leagues, so it is never duplicated.
To register your own team, enter players as `studentId:name` separated by commas, e.g.
`S5001:Ana,S5002:Ben,S5003:Cy,S5004:Dee,S5005:Eli,S5006:Fay,S5007:Gus`.

## Run the automated tests

```bash
mvn test
```

Or in IntelliJ: right-click `src/test/java` → **Run 'All Tests'**.
The tests use in-memory repositories, so **no MongoDB connection is needed** to run them.

## Business rules

| Rule | Description |
|---|---|
| BR-1 | Roster size must be within the sport's limits (Soccer 7–15, Basketball 5–10, Volleyball 6–12). |
| BR-2 | A student cannot play for two teams in the same league. |
| BR-3 | Team names are unique within a league. |
| BR-4 | A match is between two different teams of the same league. |
| BR-5 | A team cannot have two matches on the same date (cancelled matches excepted). |
| BR-6 | Only a SCHEDULED match can be completed, forfeited or cancelled. |
| BR-7 | Scores cannot be negative. |
| BR-8 | Draws are allowed only where the sport allows them (Soccer yes; Basketball/Volleyball no). |
| BR-9 | Points: Soccer W3/D1/L0, Basketball W2/L0, Volleyball W3/L0; a forfeit is a win for the opponent; cancelled matches do not count. |

## Project structure

```
src/main/java/comp371/intramural/
├── app/          Main (composition root)
├── ui/           ConsoleUI
├── service/      LeagueService, MatchService, StandingsService, StandingsCalculator, SampleDataLoader
├── domain/       League, Team, Player, Match, TeamStanding, MatchState (+ 4 states)
│   └── rules/    SportRules (+ Soccer/Basketball/Volleyball), SportRulesRegistry
└── repository/   League/Team/MatchRepository interfaces
    ├── mongo/    MongoDB implementations + MongoConnection
    └── memory/   In-memory implementations (used by tests)
src/test/java/comp371/intramural/   JUnit tests
```

## Links

- **Git repository:** https://github.com/REPLACE-WITH-YOUR-USERNAME/comp371-intramural-league
- **Technical demonstration video:** REPLACE-WITH-YOUR-VIDEO-LINK
