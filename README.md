# Pokemon Battle

**Team members:** Sophie Tu and Akhil Meduri
**Language:** Java 25 (Gradle)
**UI:** Java Swing

## Project description
A simplified Pokemon battle game with 5 types (Fire, Water, Grass, Ice, Rock),
10 Pokemon, and 20 moves.

1. The user chooses one of 10 Pokemon.
2. The computer is randomly assigned one of the remaining 9.
3. The user picks 4 of the 20 moves. Moves deal more or less damage depending on
   the move's type and the opponent's type.
4. The user and computer take turns attacking until one Pokemon faints.

All game data (type chart, Pokemon stats, moves) is loaded from CSV files in
`src/main/resources/data/`, so the game can be changed without changing code.

## How to run the tests
```
./gradlew test
```
## How to Run
Requires Java 25. From the project folder:
```
./gradlew run
```

## Test Coverage
Method coverage of the core model code is 94% (87 of 93 methods). Instruction
coverage is 92% and branch coverage is 86%. UI code (`pokemonbattle.ui`) and `Main`
are excluded from the report, since UI coverage isn't graded.
Generated with `./gradlew test jacocoTestReport`:

![Coverage report](docs/Coverage.png)

## Architecture

| Package | Responsibility |
|---|---|
| `pokemonbattle.data` | Reading CSV files (`CsvSource`, `ResourceCsvSource`), random numbers (`RandomSource`) |
| `pokemonbattle.type` | Types and the effectiveness chart (`Type`, `TypeChart`) |
| `pokemonbattle.move` | Moves and the move factory (`Move`, `MoveFactory`) |
| `pokemonbattle.pokemon` | Pokemon, its Builder, and the Pokemon factory (`Pokemon`, `PokemonFactory`) |
| `pokemonbattle.battle` | Battle, move selection strategies, battle listeners |
| `pokemonbattle.battle.game` | `GameSetup` (what the UI uses to create Pokémon, moves and the computer's strategy) and `Difficulty` |
| `pokemonbattle.ui` | `GameWindow` (Swing UI: choose a Pokémon, 4 moves and a difficulty, then battle) |

## Design patterns

### 1. Builder: `Pokemon.Builder`
**Problem:** A Pokemon has many fields (name, type, HP, speed, level, and a list
of up to 4 moves the player chooses). A constructor with that many parameters is
easy to call in the wrong order, and an invalid Pokemon could slip into the game.

**How we use it:** `Pokemon` can only be created through its static inner
`Builder`. The constructor is private. The Builder sets each field with method
chaining, and `level` is optional (it defaults to 50). `build()` checks every
rule before creating the Pokemon: it needs a name and a type, HP and speed must
be positive, the level must be 1–100, and it must have 1–4 moves with no
duplicates. If any rule is broken, `build()` throws an exception, so an invalid
Pokemon can never exist.

```java
Pokemon blastoise = Pokemon.builder()
        .name("Blastoise").type(water).hp(79).speed(78)
        .moves(chosenMoves)
        .build();
```

### 2. Factory: `PokemonFactory` and `MoveFactory`
**Problem:** The game needs to create Pokemon and moves by name ("Blastoise",
"Surf") without the rest of the code knowing about CSV files, type lookups, or
how a Pokemon is assembled. Hard-coding 10 Pokemon would mean `new` calls or a
switch statement scattered through the code.

**How we use it:** Both factories load their data from CSV into a map at
startup. Callers ask by name, for example `pokemonFactory.create("Blastoise",
moves)` or `moveFactory.create("Surf")`, and get a finished object back.
Adding a Pokemon or move means adding a CSV row, not changing code.
`PokemonFactory` uses `Pokemon.Builder` internally, acting as the Builder's
*director*. It returns a new Pokemon on every call, so battles never share HP.
The factories also handle the game's random choices:
`PokemonFactory.randomOpponent(playerChoice)` picks the computer's Pokemon from
the other 9, and `MoveFactory.randomMoves(4)` picks the computer's moves.

**Factory vs. Builder:** the Factory decides *which* object to create. The
Builder handles *how* to assemble a complex object step by step.

### 3. Strategy: `MoveStrategy`
**Problem:** the computer needs a way to pick its move each turn, and Battle shouldn't be tied to one way of choosing.\
**How we use it**: MoveStrategy is an interface with one method, selectMove(attacker, defender). It has two implementations: RandomMoveSelection picks a random move from the attacker’s list, and BestMatchupSelection picks the move that deals the most damage to the defender. Battle only knows the interface, and a strategy is passed in through its constructor.\
**Why it fits**: adding a new way to choose (for example a human prompt) means adding a class, not editing Battle.\
Damage rule: damage is basePower × effectiveness, rounded to the nearest whole number (Move.damageAgainst). Both the battle and the best-matchup strategy use the same method.

### 4. Observer: `BattleListener` 
**Problem**: the battle needs to report what happens without knowing where the output goes.\
**How we use it**: Battle is the subject. It keeps a list of `BattleListener`s and calls them for six events: battle started, turn started, move used, damage dealt, Pokémon fainted, and battle ended. Battle never prints or draws anything itself. In the game, `GameWindow` registers a listener that updates the HP labels and the battle log. `ConsoleBattleListener` is a second listener that prints the same events as text, and it's used in tests.\
**Why it fits**: a new kind of output (for example a sound effect or a save file) can be added as another listener without changing Battle.

## OO principles

### Coding to abstractions
- Every class that reads data depends on the `CsvSource` interface, never on
  `ResourceCsvSource` or a file path.
- Moves, Pokemon, and the type chart all hold the `Type` interface. Only
  `TypeChart` knows about the concrete `ChartType`, which is package-private so
  no other code can depend on it.
- Randomness goes through the `RandomSource` interface, never `java.util.Random`
  directly.

### Polymorphism
- `CsvSource` has different implementations that callers treat the same way:
  `ResourceCsvSource` reads a real file, and tests pass in a lambda with fake
  data. `TypeChart`, `MoveFactory`, and `PokemonFactory` just call
  `source.read()` and don't know which one they got.
- `RandomSource` works the same way: `JavaRandomSource` in the game and
  `FixedRandomSource` in tests.
- Type effectiveness has no if/else or switch. `ChartType.effectivenessAgainst()`
  is a single map lookup, and each type answers for itself.
- `MoveStrategy` has two implementations (`RandomMoveSelection`, `BestMatchupSelection`). `Difficulty` picks one by overriding a method in each enum constant, so there is no switch.
- `BattleListener` has two implementations (the listener inside `GameWindow`, and `ConsoleBattleListener`). `Battle` calls the same methods on whichever listeners it was given.
### Dependency injection
All dependencies are passed in through constructors (constructor injection).
No class creates its own collaborators:
```java
RandomSource random = new JavaRandomSource();
TypeChart types = new TypeChart(new ResourceCsvSource("/data/type_chart.csv"));
MoveFactory moves = new MoveFactory(new ResourceCsvSource("/data/moves.csv"), types, random);
PokemonFactory pokemon = new PokemonFactory(new ResourceCsvSource("/data/pokemon.csv"), types, random);

GameSetup setup = new GameSetup(pokemon, moves, random);
new GameWindow(setup).show();
```
`Main` is the assembler: it creates every object and passes it into the next one.
`Battle` gets its `MoveStrategy` the same way, through its constructor. Tests do the
same wiring but pass in `FixedRandomSource` and fake CSV data to get predictable results.

## Tests
There are 74 test runs. Some highlights:

| Test | What it checks |
|---|---|
| `TypeChartTest.waterIsSuperEffectiveAgainstFire` | Water vs. Fire = 2.0 |
| `TypeChartTest.fireIsNotVeryEffectiveAgainstWater` | Fire vs. Water = 0.5 |
| `TypeChartTest.rockIsNeutralAgainstRock` | Rock vs. Rock = 1.0 |
| `TypeChartTest.rowWithMissingMultipliersThrows` | A broken CSV row is rejected (uses a fake `CsvSource`) |
| `PokemonBuilderTest.moreThanFourMovesThrows` | The Builder rejects a 5th move |
| `PokemonBuilderTest.duplicateMoveThrows` | The Builder rejects the same move twice |
| `PokemonBuilderTest.missingNameThrows` | The Builder rejects a Pokemon with no name |
| `PokemonTest.takeDamageStopsAtZero` | HP never goes below 0 |
| `PokemonTest.faintsAtZeroHp` | A Pokemon at 0 HP has fainted |
| `PokemonFactoryTest.createsBlastoiseAsWaterType` | The factory builds the right Pokemon from CSV |
| `PokemonFactoryTest.eachCreateReturnsANewPokemon` | Two battles never share one Pokemon |
| `PokemonFactoryTest.randomOpponentIsNeverThePlayersChoice` | Runs for every random value 0–8; the computer never gets the player's Pokemon |
| `MoveFactoryTest.randomMovesHasNoDuplicates` | The computer's 4 random moves are all different |
|`MoveTest.superEffectiveMoveDoublesDamage`|Water Gun (40) vs. Fire = 80 damage|
|`ConsoleBattleListenerTest.announcesDamageAndRemainingHp`| The listener reports "Typhlosion took 10 damage (68/78 HP left)."|
| `BattleTest.theFasterPokemonGoesFirst` | Lycanroc (speed 82) attacks before Blastoise (speed 78) |
| `BattleTest.theBattleEndsWhenAPokemonFaints` | The battle stops and listeners are told who fainted and who won |
| `BattleTest.noTurnsHappenAfterTheBattleEnds` | No damage or events once the battle is over |
| `MoveSelectionStrategyTest.bestMatchupPicksTheBestMove` | The Hard strategy picks the move that deals the most damage |
| `GameSetupTest.opponentIsNeverThePlayersChoice` | The computer never gets the player's Pokémon |
| `GameSetupTest.hardDifficultyUsesBestMatchupSelection` | `Difficulty.HARD` creates a `BestMatchupSelection` |


