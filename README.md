# Snake Game with Levels

A classic Snake game in Java with levels, obstacles, and persistent highscores.

## Description

A full-featured Snake game built with Java Swing. Navigate through 10 different levels with rock obstacles, eat food to grow, and compete for highscores stored in an SQLite database.

## Features

- 10 unique levels with rock obstacles
- SQLite database for persistent highscores
- Arrow keys and WASD controls
- Score and level tracking
- Game over detection (walls, self, rocks)
- Highscore leaderboard

## Game Controls

- **Arrow Keys / WASD** - Move snake
- **Menu** - View highscores, restart game

## How It Works

1. Snake starts in center with random direction
2. Eat food to grow and earn points
3. Avoid walls, rocks, and your own tail
4. Complete levels by reaching score thresholds
5. Enter name to save highscore on game over

## Usage

```bash
# Compile (needs SQLite JDBC driver)
javac -cp "lib/*" *.java

# Run
java -cp ".;lib/*" SnakeGameMain
```

## Files

- `SnakeGameMain.java` - Main game and UI
- `Snake.java` - Snake logic and movement
- `Level.java` - Level loading from files
- `GamePanel.java` - Rendering component
- `DatabaseManager.java` - SQLite highscores
- `levels/` - 10 level definition files
- `lib/sqlite-jdbc.jar` - Database driver
