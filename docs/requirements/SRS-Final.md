# Software Requirements Specification

**SENG 271 · Department Course Timetable Management System · Team 10**  
Ayşenur Özmen and Irmak Nayır

## 1. Purpose and scope

The department scheduling user loads course, instructor, room and request data into a Java 21 console application. The application generates a weekly timetable, supports manual changes and produces schedule and classroom request outputs. Results are available during the current run and can be exported to local files.

## 2. Functional requirements

| ID | Menu | Required behavior |
|---|---|---|
| FR-01 | 1 | Load a selected data directory, create linked course, instructor and room objects, and report file or row errors. |
| FR-02 | 2 | Create theory and laboratory sessions as needed, schedule them into consecutive hourly blocks, and report assigned and unassigned counts. |
| FR-03 | 3 | Display scheduled sessions for a selected year group from 1 to 4. |
| FR-04 | 4 | List unassigned sessions with reasons and display available warnings. |
| FR-05 | 5 | Allow an assigned session to move to a proposed day, time and room only if hard constraints pass. Report violations and preserve the old placement if rejected. |
| FR-06 | 6 | Remove a selected assigned session and report it as manually unassigned. |
| FR-07 | 7 | Display and save a classroom request draft for the selected unassigned session, including its ID, course, size, room type, duration and requested time when applicable. |
| FR-08 | 8 | Display all four year schedules and export assignments, unassigned reasons and available warnings to a text file. |
| FR-09 | 0 | Exit the application. |

## 3. Scheduling rules

| Rule | Requirement |
|---|---|
| HC-01–03 | Prevent overlaps for the same instructor, room or year group. |
| HC-04 | Use a full consecutive block from Monday to Friday within 09:00–17:00. |
| HC-05–06 | Require enough capacity and the correct room type for theory or laboratory. |
| HC-07, HC-09 | Respect instructor and room unavailable periods. |
| HC-08 and mandatory room requests | Respect mandatory fixed times and required rooms for their target sessions. |
| SC-01 | Prefer theory before the corresponding lab when possible. A course-specific `LAB_BEFORE_THEORY` exception permits the reverse order. |
| SC-02 | Prefer placements inside instructor preferred periods when feasible. |
| Preferred time and room requests | Use preferred `FIXED_TIME` and `SPECIFIC_ROOM` requests when feasible. |
| SC-03 | Among candidates with the same number of other preference warnings, prefer those that reduce or add fewer gaps within the year group’s day. Report remaining gaps by year group and day. |
| Preference warnings | Report unmet preferences after generation and recalculate warnings after manual changes. |

## 4. Data and output formats

| Input | Format and fields |
|---|---|
| `courses.csv` | Header and comma-separated code, title, year group, instructor ID, theory hours, lab hours and student count. |
| `rooms.csv` | Header and comma-separated room ID, room type, capacity and unavailable periods. |
| `instructors.txt` | Pipe-separated instructor ID, name, unavailable periods and preferred periods. |
| `constraints.txt` | Pipe-separated request ID, target ID, request type, value and classification. |

The project root contains the `data` and `test-data` example directories. Outputs include `output/timetable-results.txt` and `output/classroom-request-<session-id>.txt`.

## 5. Acceptance evidence and known gaps

See [Final Project Report](../Final-Project-Report.md) for verified scenarios. The normal dataset assigned 13 sessions. The capacity test left `TEST101-T` unassigned with `NO ROOM`. The classroom request is a saved draft. Earlier specification: [SRS v2](SRS-v2.pdf).
