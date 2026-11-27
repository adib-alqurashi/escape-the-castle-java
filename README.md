<div align="center">

# Escape the Castle

**A Java console game in which the player collects items, unlocks doors, and completes ordered missions to escape a castle within a limited number of moves.**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Interface](https://img.shields.io/badge/Interface-Console-4D4D4D?style=for-the-badge)
![Data Structures](https://img.shields.io/badge/Data%20Structures-Custom%20Linked%20List-6f42c1?style=for-the-badge)

</div>

---

## Course Context

This repository holds my project for **ICS 202: Data Structures and Algorithms** (Term 261) at King Fahd University of Petroleum and Minerals (KFUPM). The supplied brief does not allow the Java collection classes `ArrayList`, `LinkedList`, `HashMap`, `Stack`, and `TreeMap`, so I wrote my own linked-list and queue classes.

## Team

| Role | Name |
| --- | --- |
| Member 1 | Adib Alqurashi |
| Member 2 | ____________________ |

## Overview

`CastleGame` loads a castle from a text file: rooms, bidirectional connections, locked doors, items, ordered missions, the starting room, the exit room, and the move budget. The player then moves between rooms, collects items, and unlocks doors with keys. The player wins by completing every mission and reaching the exit before the moves run out.

## Features

- Castle configuration loaded from a text file, with validation and clear error messages
- Movement between connected rooms, with locked doors
- Item collection and key-based door unlocking
- Ordered missions: collect items in the required order, then reach the exit
- Undo of moves, collections, and unlocks
- Status, inventory, and mission views
- Move budget with win and loss endings
- Leaderboard of players who escaped

## Getting Started

Requirements: a JDK with `javac` and `java`.

```bash
javac -d out src/*.java
java -cp out Main
```

When the game asks for the castle file, enter `data/castle.txt`.

## How to Play

Main menu:

| Choice | Action |
| :-: | --- |
| 1 | Start a new game (castle file path and player name are requested) |
| 2 | View the leaderboard |
| 3 | Exit the program |

During a game:

| Choice | Action | Input requested |
| :-: | --- | --- |
| 1 | Move | Name of the room to move to |
| 2 | Collect | Item ID |
| 3 | Use item | Item ID, then the room the locked door leads to |
| 4 | Undo | None |
| 5 | View inventory | None |
| 6 | View missions | None |
| 7 | Quit | None |

Rules enforced by the game:

- A move is allowed only between connected rooms, and not through a locked door.
- Moving, collecting, using an item, and undoing each cost one move.
- Mission items must be collected in the order listed in the castle file.
- The Exit cannot be entered before all earlier missions are completed.
- A key opens only the door it is assigned to, and it is consumed when used.
- The game is lost when the moves reach zero before the escape. The score of a win is the number of moves remaining.

## Castle File Format

The castle is described by one record per line. Empty lines and lines starting with `#` are ignored.

| Record | Format | Meaning |
| --- | --- | --- |
| `ROOM` | `ROOM, Name` | Defines a room |
| `CONNECT` | `CONNECT, RoomA, RoomB[, KeyID]` | Connects two rooms; the optional key ID locks the door |
| `ITEM` | `ITEM, ID, Name, Room` | Places an item in a room |
| `MISSION` | `MISSION, TYPE, ID` | Adds a mission, in the order listed |
| `START` | `START, Room` | Starting room |
| `MOVES` | `MOVES, N` | Move budget |
| `EXIT` | `EXIT, Room` | Exit room |

A malformed file produces an `InvalidCastleFileException` with a clear message.

### Included Castle

`data/castle.txt` defines ten rooms, five items, and five missions with a budget of 25 moves. The missions are to collect the Torch (`T1`), the Brass key (`K1`), the Iron key (`K2`), and the Exit seal (`S1`), and then to reach the Exit.

```mermaid
flowchart LR
    Entrance --- Hall
    Hall --- Kitchen
    Hall --- Library
    Hall --- Gallery
    Hall -. "locked: K1" .- Workshop
    Kitchen --- Cellar
    Library --- Study
    Workshop -. "locked: K2" .- Armory
    Gallery -. "locked: S1" .- Exit
```

| Item | ID | Location |
| --- | :-: | --- |
| Torch | T1 | Kitchen |
| Old coin | C1 | Cellar |
| Brass key | K1 | Study |
| Iron key | K2 | Workshop |
| Exit seal | S1 | Armory |

## Data Structures

| Structure | Role |
| --- | --- |
| `SimpleList<Room>` | Stores the rooms |
| `SimpleList<Connection>` | Stores the doors and their lock state; one connection serves both directions |
| `SimpleList<Item>` | Stores the item definitions and the inventory |
| `SimpleList<Action>` | Stores successful actions for undo; insertion at the front gives stack behavior |
| `SimpleQueue<T>` | Provides first-in, first-out behavior |
| `LeaderBoard` records | Stores the escaped players and their scores |

The complexity analysis, the code review, and the test coverage are documented in [docs/DESIGN.md](docs/DESIGN.md).

## Project Structure

```text
escape-the-castle-java/
├── src/
│   ├── Main.java                       Menu and player interaction
│   ├── CastleGame.java                 Loading, rules, undo, and game state
│   ├── Room.java
│   ├── Connection.java
│   ├── Item.java
│   ├── Action.java                     Recorded action used by undo
│   ├── LeaderBoard.java
│   ├── SimpleList.java                 Custom linked list
│   ├── SimpleQueue.java                Custom queue
│   ├── InvalidActionException.java
│   └── InvalidCastleFileException.java
├── data/
│   └── castle.txt
├── docs/
│   ├── DESIGN.md
│   └── ICS202_Escape_the_Castle_Report.docx
└── README.md
```

## Example Run

On the included castle, a run that completes the missions in order, using 20 of the 25 moves, ends as follows:

```text
Congratulations! You escaped the castle.
Score: 5
Rank Name Score
1 Adib 5
```

## Author

**Adib Alqurashi**

[![GitHub](https://img.shields.io/badge/GitHub-adib--alqurashi-181717?style=flat-square&logo=github)](https://github.com/adib-alqurashi)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Adib%20Alqurashi-0A66C2?style=flat-square&logo=linkedin)](https://www.linkedin.com/in/adib-alqurashi-347527444/)
