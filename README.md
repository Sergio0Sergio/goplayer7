# SGF Go Game Viewer

A Java application for parsing and viewing SGF (Smart Game Format) files used for recording Go games.

## Features

- **SGF Parser**: Parses SGF files and extracts game information and moves
- **Game Model**: Represents Go games with players, moves, and metadata
- **Interactive Viewer**: Command-line interface for viewing SGF files
- **GUI Application**: Full-featured graphical user interface with board visualization
- **Comprehensive Testing**: Unit tests for parser functionality

## Project Structure

```
src/main/java/com/goplayer/sgfviewer/
├── Main.java                 # Main application entry point (GUI)
├── SgfViewerExample.java     # Example usage of the SGF parser
├── model/
│   ├── Game.java            # Game model class
│   ├── Move.java            # Move model class
│   └── Player.java          # Player enum (BLACK/WHITE)
├── parser/
│   └── SgfParser.java       # SGF file parser
├── controller/
│   └── GameStateController.java  # Game state management
└── ui/
    ├── SgfViewerFrame.java  # Main GUI window
    └── GoBoardPanel.java    # Go board visualization

src/test/java/com/goplayer/sgfviewer/
├── MainTest.java
├── parser/
│   └── SgfParserTest.java   # Unit tests for SGF parser
├── controller/
│   └── GameStateControllerTest.java
└── logic/
    └── GoLogicTest.java

src/main/resources/
├── application.properties   # Application configuration
└── example.sgf             # Sample SGF file for testing
```

## Usage

### Running the Application

#### GUI Mode (Recommended)
Launch the full-featured graphical interface:
```bash
mvn compile exec:java -Dexec.mainClass="com.goplayer.sgfviewer.Main"
```

The GUI includes:
- Visual Go board with stone placement
- Navigation controls (|<, <, >, >|)
- File menu for opening SGF files
- Game information display
- Move counter and current position indicator

#### Command Line Mode
```bash
mvn compile exec:java -Dexec.mainClass="com.goplayer.sgfviewer.Main" -Dexec.args="path/to/game.sgf"
```

#### Using the Example
```bash
mvn compile exec:java -Dexec.mainClass="com.goplayer.sgfviewer.SgfViewerExample" -Dexec.args="src/main/resources/example.sgf"
```

### Quick Start Scripts

For convenience, use the provided scripts:

**Windows:**
```bash
run-gui.bat
```

**Linux/Mac:**
```bash
chmod +x run-gui.sh
./run-gui.sh
```

### SGF File Format Support

The parser supports the following SGF properties:
- `GM[1]` - Game type (Go)
- `SZ[19]` - Board size (default: 19x19)
- `PB[...]` - Black player name
- `PW[...]` - White player name
- `KM[...]` - Komi value
- `RE[...]` - Game result
- `B[...]` - Black move coordinates
- `W[...]` - White move coordinates
- `[]` - Pass move

### Coordinate System

- SGF coordinates use lowercase letters 'a' through 's'
- Top-left corner is 'aa'
- Bottom-right corner is 'ss'
- Empty brackets `[]` indicate a pass move
- Board coordinates are 0-indexed (0,0) to (18,18) for 19x19 boards

## Example Output

```
=== Game Information ===
Board Size: 19x19
Black Player: Honinbo Shusaku
White Player: Gennan Inseki
Komi: 6.50
Result: B+Resign
Total Moves: 10

=== Game Moves ===
  1: BLACK - pd (15,3)
  2: WHITE - dd (3,3)
  3: BLACK - pq (15,16)
  4: WHITE - dp (3,15)
  5: BLACK - fc (5,2)
  6: WHITE - cf (2,5)
  7: BLACK - nc (13,2)
  8: WHITE - qo (16,14)
  9: BLACK - ql (16,11)
 10: WHITE - op (14,15)
```

## Building and Testing

### Compile the project
```bash
mvn compile
```

### Run tests
```bash
mvn test
```

### Package the application
```bash
mvn package
```

## Sample SGF Files

The project includes a sample SGF file at `src/main/resources/example.sgf` that demonstrates a famous game between Honinbo Shusaku and Gennan Inseki.

## GUI Features

The graphical interface provides:

- **Visual Board**: 19x19 Go board with proper grid lines and star points
- **Stone Placement**: Black and white stones displayed at correct positions
- **Navigation**: Move through the game with previous/next buttons
- **Game Info**: Display player names, komi, and result
- **File Operations**: Open SGF files via menu or drag-and-drop
- **Responsive Design**: Window resizing with proper scaling

## Development

### Adding New Features

1. **New SGF Properties**: Extend the `SgfParser` class to handle additional SGF properties
2. **Game Analysis**: Add methods to the `Game` class for analyzing game positions
3. **GUI Enhancements**: Add features like stone numbering, territory estimation, or variation support
4. **Export**: Add functionality to export games in different formats

### Parser Limitations

- Currently supports basic SGF properties
- Does not handle variations (branching game trees)
- Does not parse game comments or annotations
- Limited to standard 19x19 boards (configurable via SZ property)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit a pull request

## License

This project is provided as-is for educational purposes.