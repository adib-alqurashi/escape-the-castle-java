# Design Documentation

This document summarizes my project report (`ICS202_Escape_the_Castle_Report.docx`).

## 1. Design Overview

The game is implemented as a modular Java console application. `CastleGame` loads rooms, bidirectional connections, locked doors, items, missions, the starting room, the exit room, and the move budget from a text file. `Main` handles the program menu and player interaction. The game supports movement, item collection, door unlocking, mission progression, undo, status views, game endings, and a leaderboard.

## 2. Data Structures and Justification

| Structure | Role | Justification |
| --- | --- | --- |
| `SimpleList<Room>` | Stores rooms and supports lookup | Custom course-level linked list; avoids prohibited Java collections |
| `SimpleList<Connection>` | Stores undirected doors and lock state | One connection represents both directions |
| `SimpleList<Item>` | Stores item definitions and the inventory | Supports arbitrary item IDs and castle sizes |
| `SimpleList<Action>` | Stores successful actions for undo | Front insertion provides stack behavior without `Stack` |
| `LeaderBoard` records | Stores escaped players and scores | Allows duplicate names and sorted display |
| `SimpleQueue<T>` | Provides first-in, first-out support | Supports the optional graph-search hint extension |

## 3. Complexity Analysis

Let R be rooms, C connections, I items, M missions, A actions, and P leaderboard records.

| Operation | Complexity | Explanation |
| --- | --- | --- |
| Castle loading | O(R + C + I + M) | Each file record is parsed once; validation uses custom-list searches |
| Move | O(R + C) | Find the destination and the connection |
| Collect | O(I + M) | Find the item and the mission, then update the state |
| Use item | O(I + R + C) | Find the inventory item, the room, and the door |
| Undo | O(1) + O(I) | Remove the newest action and rebuild the inventory |
| Mission update | O(M) | Check mission IDs in order |
| Item lookup | O(I) | Sequential unique-ID search |
| Leaderboard insert | O(1) | Append a record |
| Leaderboard display | O(P^2) | Simple-list-compatible sorting |

## 4. Code Review

The source was reviewed against the project requirements. The design is separated into model classes, custom data structures, game logic, user interaction, leaderboard handling, and dedicated exceptions. It does not use the prohibited collection classes `ArrayList`, `LinkedList`, `HashMap`, `Stack`, or `TreeMap`. Invalid actions use `InvalidActionException`, and malformed castle files use `InvalidCastleFileException`.

The implementation rejects disconnected movement, locked doors, invalid mission-order collection, missing or incorrect keys, early entry to the Exit, empty undo, invalid menu choices, and malformed configuration records. Undo restores the location, collected items, mission activation, door locks, and consumed keys, while charging the additional move required by the brief.

## 5. Test Coverage

| Test | Expected result |
| --- | --- |
| Successful escape | Reaches the Exit, prints a congratulation message, and adds the score to the leaderboard |
| Disconnected move | Library to Gallery is rejected without a move |
| Locked door | Hall to Workshop is rejected before `K1` is used |
| Mission order | `K1` cannot be collected before `T1` |
| Missing or wrong key | Invalid item use is rejected |
| Early Exit | The Exit cannot be entered before earlier missions are finished |
| Undo unlock | The door relocks and `K1` returns to the inventory |
| Undo collection | `T1` returns to the Kitchen and its mission becomes active |
| Empty undo | Nothing to undo; no move is consumed |
| Out of moves | The game ends with a loss message |
| Invalid input | Bad menu input does not crash the program |
| Malformed file | A clear `InvalidCastleFileException` message |

## 6. Submission Contents

The original submission contained the Java source files, `castle.txt`, `README.txt`, and the report.
