# Design Documentation

This document summarizes the project report (`ICS202_Escape_the_Castle_Report.pdf`).

## 1. Design Overview

The game is a modular Java console application. `CastleGame` loads rooms, bidirectional connections, locked doors, items, missions, the starting room, the exit room, and the move budget from a text file, and enforces every rule. `Main` handles the program menu and player interaction. `LeaderBoard` keeps the scores of the players who escaped.

## 2. Data Structures and Justification

| Structure | Stores | Why it was chosen |
| --- | --- | --- |
| `SimpleHashMap<V>` | Rooms by name, items by identifier, mission index of each mission item | Every command looks up a room or an item by text; expected O(1) instead of an O(R) or O(I) scan |
| Adjacency lists (`Room` with its `Connection` doors) | The castle graph | The castle is sparse; a door is found in O(d), and one shared door object keeps a single lock state |
| `SimpleStack<T>` | Successful actions, newest on top | Undo is last-in, first-out; push and pop are O(1) |
| `SimpleList<T>` | Inventory, missions, sorted leaderboard records | Unknown sizes, O(1) append with a tail pointer, and forward traversal through a cursor |

## 3. Complexity Analysis

Let R be rooms, C doors, I items, M missions, P leaderboard records, and d the number of doors of one room.

| Operation | Complexity | Explanation |
| --- | --- | --- |
| Castle loading | O(R + C*d + I + M) expected | Each record is parsed once; duplicate-door checks scan one room's doors |
| Move | O(d) expected | Hash lookup of the room, then a scan of the current room's doors |
| Collect | O(1) expected | Hash lookups of the item and its mission index, then an append |
| Use item | O(I + d) | Scan the inventory, find the door, remove the key |
| Undo | O(1) to O(I) | Pop in O(1); undoing a collection removes the item from the inventory |
| Mission update | O(1) | Compare the mission index with the active mission index |
| Item lookup | O(1) expected | Hash table lookup |
| Leaderboard insert | O(P) | Walk to the sorted position and insert |
| Leaderboard display | O(P) | One pass over the sorted list |

## 4. Code Review

Every action is validated before any state changes, so an invalid action never costs a move and is never recorded for undo. Undo costs one move and is not itself recorded. The score is the moves remaining plus 10 points for each collected coin. Malformed castle files and bad input produce clear messages and never crash the program. No class from `java.util` is used.

## 5. Test Coverage

`test/GameTests.java` runs automated checks of the project brief. The report contains its output and console transcripts of a successful escape, each kind of invalid action, undo of a collection that completed a mission, running out of moves, and the coin bonus.
