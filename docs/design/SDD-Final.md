# Software Design Document

**SENG 271 · Department Course Timetable Management System · Team 10**  
Ayşenur Özmen and Irmak Nayır

## 1. Architecture

The Java 21 application runs as a console program. `Main` routes each menu choice to input loading, scheduling, timetable modification or reporting. The application keeps the current timetable in memory. `ReportWriter` writes human-readable text files under `output`.

| Class | Responsibility |
|---|---|
| `Main` | Reads menu choices, validates user selections and invokes application operations. |
| `DataLoader` | Parses the four input files, validates rows and constructs linked model objects. |
| `Course`, `Instructor`, `Room` | Hold course data and resource properties, availability and preferences. |
| `Session`, `TimeSlot` | Represent a theory or lab session and its day, start and duration. |
| `SpecialRequest` | Holds the target, type, value and classification of an input request. |
| `Scheduler` | Orders sessions, evaluates candidate room/time combinations and assigns the best valid candidate. |
| `ConstraintChecker` | Checks hard violations, evaluates scheduling preferences and supplies warning messages. |
| `Timetable` | Tracks assigned and unassigned sessions, validates manual moves and updates warnings after generation and manual changes. |
| `ReportWriter` | Displays schedules and problems, writes draft requests and exports timetable results. |
| `ConstraintTest` | Exercises representative conflict and valid-placement cases. |

![Final UML class diagram](final-class-diagram.png)

## 2. Automatic scheduling

The scheduler creates theory and lab sessions from the course durations. Sessions with mandatory fixed times take priority. The scheduler then orders sessions by decreasing duration, decreasing student count and course code, with theory before the same course’s lab when those priorities tie. For each session, the scheduler considers suitable room and time combinations, discards hard-constraint violations and compares soft warning counts. The count includes unmet instructor hours, preferred time and room requests, and an unmet theory-before-lab preference unless an exception allows the reverse order. The order is checked when the corresponding session is already assigned. For equal warning counts, the scheduler uses the change in daily gap hours for the session’s year group. Gap hours are the span between the first and last class minus teaching hours. A placement inside a gap can reduce that total. A final tie goes to the first valid candidate. If no room meets type and capacity it records `NO ROOM`. If suitable rooms exist but no placement passes the checks, it records `CONSTRAINT`.

![Final scheduling flowchart](final-scheduling-flowchart.png)

## 3. Manual changes and output

- **Move:** `Main` builds the proposed `TimeSlot` with the original duration. `Timetable.move` checks the proposal while excluding the old placement of that same session. It updates the room and slot only after validation and recomputes preference and daily gap warnings.
- **Remove:** `Timetable.remove` clears the selected session's room and slot and stores the reason `Assignment removed manually.`.
- **Classroom request:** `Main` selects an unassigned session. `ReportWriter.createEmail` formats the session details and any mandatory or preferred fixed-time requests. The same text is displayed in the console and written to a local file by `saveEmail`.
- **Export:** `ReportWriter.exportResults` writes four year-group sections, unassigned reasons and available warnings to `output/timetable-results.txt`.

## 4. Verification and limitations

See [Final Project Report](../Final-Project-Report.md) for the test matrix and output examples. The greedy scheduler does not backtrack to reconsider prior placements. Earlier design: [SDD v2](SDD-v2.pdf).
