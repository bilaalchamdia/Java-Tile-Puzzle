# Java Tile Puzzle

A group-developed JavaFX tile-merging puzzle inspired by 2048. Players
move and combine numbered tiles on a 4 by 4 grid to reach the target tile
while managing the available space and score.

## Features

- Directional movement and tile merging.
- Random tile generation and score tracking.
- Animated tile movement and drawing.
- Win and game-over detection.
- Restart functionality.
- Limited-use undo, tile swapping and tile destruction power-ups.

## Technologies

- Java
- JavaFX
- Maven

## Requirements

- JDK 25
- Apache Maven

## Installation

Clone this repository using its HTTPS URL, or download and extract it.

Open a terminal in the repository root (the folder containing `pom.xml`).

Check your development environment:

```bash
java -version
mvn -version
```

On macOS, if Maven uses a different Java installation, select JDK 25 in
the current terminal:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
```

Launch the application:

```bash
mvn clean javafx:run
```

Maven downloads the JavaFX dependencies and compiles the application.

## Playing the game

1. Select Start from the File menu.
2. Use the on-screen direction buttons to slide the tiles.
3. Combine matching tiles to increase the score and aim for the target
   tile of 2048.
4. Use the Undo, Swap and Destroy controls when needed. Each power-up
   has a limit of three uses per game.
5. Select Restart to begin a new game.

The game includes a Controls menu explaining the available actions.

## Project structure

```text
.
├── pom.xml
├── .gitignore
├── README.md
└── src/main/java/
    ├── Main.java             # JavaFX window and input handling
    ├── Game.java             # Game rules, score and tile movement
    ├── Grid.java             # Grid data structure
    ├── Animation.java        # Drawing and animation configuration
    ├── AnimationHandler.java # Tile movement animation
    ├── ButtonFactory.java    # User interface button creation
    ├── PowerUpManager.java   # Power-up state and usage limits
    └── TileColour.java       # Tile colour mapping
```

## Contributors

This game was developed collaboratively by:

- Adam Abdelmeguid
- Bilaal Chamdia
- Farhan Ahmed
- Haoren Wang

This is a portfolio copy of a shared project, not the work of a single
developer. The existing in-application contributor credits are preserved.

The gameplay is inspired by 2048; this is the group's Java implementation
with additional power-up mechanics.

## Limitations

The original source has been retained. The Maven configuration is provided
for independent testing; the complete application has not been re-tested
in a clean JavaFX environment.
