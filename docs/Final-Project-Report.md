# Department Course Timetable Management System

**SENG 271 · Team 10 · Final Project Report**  
Ayşenur Özmen and Irmak Nayır  
Verified source snapshot: `44daf0dc2066ee2a5a5fbf50df7690276633b2ee`

## 1. Purpose and scope

The Java console application generates a weekly course timetable from department data. It assigns theory and laboratory sessions to rooms and times, reports unassigned sessions, supports manual changes, and exports timetable results. It also creates a classroom request draft for an unassigned session.

## 2. Final software requirements

| Menu | Implemented behavior |
|---|---|
| 1 | Read course and room CSV files, instructor and constraint TXT files, and report input errors or warnings. |
| 2 | Generate a timetable and report assigned and unassigned counts. |
| 3–4 | Display a timetable by year group and list scheduling problems. |
| 5 | Validate a proposed move, preserve the original assignment on rejection, and display the updated year timetable on success. |
| 6 | Remove an assignment and record the session as manually unassigned. |
| 7 | Create and save a classroom request text draft for a selected unassigned session. |
| 8 | Display all four year groups and export the timetable, unassigned sessions and available warnings. |
| 0 | Exit the application. |

The timetable uses Monday to Friday, from 09:00 to 17:00. An assignment must fit the session duration, room capacity and room type. It must respect instructor and room availability, mandatory fixed times and specific rooms, and avoid room, instructor and year-group overlaps. Instructor preferred hours influence candidate ranking.

## 3. Final design

`Main` handles menu input. `DataLoader` reads the selected folder. `Scheduler` constructs the timetable using `ConstraintChecker`. `Timetable` stores assigned sessions, unassigned reasons and warnings. `ReportWriter` displays results and writes files.

```mermaid
classDiagram
direction TB
Main --> DataLoader
Main --> Scheduler
Main --> Timetable
Main --> ReportWriter
Scheduler --> ConstraintChecker
Scheduler ..> Timetable : creates
Timetable --> ConstraintChecker : validates moves
Timetable --> Session : tracks
ConstraintChecker --> SpecialRequest : checks
ReportWriter ..> Timetable : reads
Session --> Course
Course --> Instructor
Session --> "0..1" Room
Session --> "0..1" TimeSlot
```

### Scheduling algorithm

The greedy scheduler handles mandatory fixed-time sessions first. It then orders sessions by decreasing duration, decreasing student count and session ID. For each session, it considers room and time combinations. It rejects candidates that violate hard constraints, then selects the valid candidate with the fewest soft warnings. The first candidate wins a tie. A session remains unassigned with `NO ROOM` if no room meets its capacity and type, or with `CONSTRAINT` if suitable rooms exist but all placements violate constraints.

```mermaid
flowchart TD
    A(["Start"]) --> B["Create and sort sessions"]
    B --> C{"More sessions?"}
    C -->|Yes| D["Select next session"]
    D --> E{"More candidates?"}
    E -->|Yes| F{"Passes hard checks?"}
    F -->|No| E
    F -->|Yes| G["Compare soft warning count"]
    G --> E
    E -->|No| H{"Valid candidate found?"}
    H -->|Yes| I["Assign best candidate"]
    H -->|No| J["Record unassigned reason"]
    I --> C
    J --> C
    C -->|No| K(["Return timetable"])
```

For a manual move, the application checks the proposed full time block against the current timetable while ignoring the session's own old allocation. An invalid move preserves the original room and time. A valid move updates the assignment and recalculates the implemented soft warnings.

## 4. Verification and results

Compiled with Java 21. All seven cases in `ConstraintTest` passed, covering a valid assignment, instructor overlap, room overlap, year-group overlap, capacity, room type and an alternative time.

| Manual scenario | Expected result | Observed result | Status |
|---|---|---|---|
| Generate with `data` | Assign all sessions | 13 assigned, 0 unassigned | Pass |
| Move `SENG101-T` to Wednesday 09:00 in A101 | Reject conflict and preserve original assignment | Room and year-group conflicts reported, original retained | Pass |
| Move `SENG101-T` to Tuesday 09:00 in A102 | Accept valid move | A102 displayed in the Year 1 timetable | Pass |
| Remove `SENG101-T` using option 6 | Report manual removal under option 4 | `Assignment removed manually.` displayed | Pass |
| Generate with `test-data` | Report the session without a suitable room | 13 assigned, 1 unassigned, `TEST101-T: NO ROOM` | Pass |
| Request a classroom for `TEST101-T` | Display and save a draft | Draft written to `output/classroom-request-TEST101-T.txt` | Pass |
| Export the test timetable | Save all year groups and the unassigned session | Export contains Years 1–4 and `TEST101-T: NO ROOM` | Pass |

Sample outputs: [timetable export](../output/timetable-results.txt) and [classroom request draft](../output/classroom-request-TEST101-T.txt).

## 5. Limitations

- The greedy scheduler does not revisit previous assignments to search for a better overall timetable.
- Soft checks cover instructor preferred hours. Preferred fixed-time and room requests and lab-before-theory scheduling are not fully implemented. Warning recalculation currently runs after manual changes.
- Classroom requests are written as drafts. The application does not send email.

## 6. Running and demonstrating

Use Java 21 and launch `Main` from the project root so the relative input and output paths resolve. Load `data` for the standard schedule, then demonstrate a rejected move and a valid move. Load `test-data` and regenerate to demonstrate the room shortage, draft generation and export. See the [README](../README.md) for the build commands.

## 7. Contribution and assistance

The Git history records separate commits for manual moves and removal, and for classroom request drafts and timetable export. The team should use its contribution statement to describe the actual implementation and testing work. ChatGPT assisted with implementation guidance, troubleshooting and drafting this report.
