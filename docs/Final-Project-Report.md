# Department Course Timetable Management System

**SENG 271 · Team 10 · Final Project Report**  
Ayşenur Özmen and Irmak Nayır  
Verification covers the source included with this report.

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
| 7 | Create and save a classroom request draft for a selected unassigned session. Include its requested day and time when a time request exists. |
| 8 | Display all four year groups and export the timetable, unassigned sessions and available warnings. |
| 0 | Exit the application. |

The timetable uses Monday to Friday, from 09:00 to 17:00. An assignment must fit the session duration, room capacity and room type. It must respect instructor and room availability, mandatory fixed times and specific rooms, and avoid room, instructor and year-group overlaps. Instructor preferred hours, requested times and rooms, and theory-before-laboratory order influence candidate ranking. A course-specific exception can allow a laboratory to precede theory. The scheduler also considers gaps between classes in each year group.

## 3. Final design

`Main` handles menu input. `DataLoader` reads the selected folder. `Scheduler` constructs the timetable using `ConstraintChecker`. `Timetable` stores assigned sessions, unassigned reasons and warnings. `ReportWriter` displays results and writes files.

![Final UML class diagram](design/final-class-diagram.png)

### Scheduling algorithm

The greedy scheduler handles mandatory fixed-time sessions first. It then orders sessions by decreasing duration, decreasing student count and course code, with theory before the same course’s lab when those priorities tie. For each session, it considers room and time combinations. It rejects candidates that violate hard constraints, then selects the valid candidate with the fewest soft warnings. Among candidates with equal warning counts, it prefers the one that adds the fewest gap hours to that year group on that day. A candidate can reduce gap hours by filling an existing gap. The first candidate wins if both measures tie. The scheduler considers the order of theory and laboratory when evaluating whichever session is placed second. It reports unmet preferences after generation and refreshes them after a manual change. A session remains unassigned with `NO ROOM` if no room meets its capacity and type, or with `CONSTRAINT` if suitable rooms exist but all placements violate constraints.

![Final scheduling flowchart](design/final-scheduling-flowchart.png)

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
| Request a classroom for a session with time requests | Show that session’s requested day and time in the preview and saved draft | Mandatory Tuesday 10:00–12:00 and preferred Thursday 15:00–17:00 were included. Another session’s preferred time was excluded. | Pass |
| Export the test timetable | Save all year groups and the unassigned session | Export contains Years 1–4 and `TEST101-T: NO ROOM` | Pass |

The following additional scenarios were run through the console menus with small input datasets.

| Scenario | Expected result | Observed result | Status |
|---|---|---|---|
| Prefer Tuesday 10:00–12:00 and room A102 | Select the preferred combination when valid | Both preferences met | Pass |
| Prefer Tuesday and A102, with a mandatory Monday time and insufficient A102 capacity | Keep the mandatory time, use another room and report both unmet preferences | Monday 09:00 in A101, with both warnings in menu 4 and the export | Pass |
| Theory fixed at Monday 09:00–11:00 | Put the lab after theory when feasible | Lab placed Monday 11:00–14:00 | Pass |
| Lab fixed at Monday 12:00–15:00 | Put theory before the already scheduled lab when feasible | Theory placed Monday 09:00–11:00 | Pass |
| Lab fixed at Monday 09:00–12:00 | Keep a valid placement and report the unmet order preference | Theory followed the lab and menu 4 showed one SC-01 warning. Removing theory cleared it. | Pass |
| Permit lab before theory for the same course | Accept the order without an SC-01 warning | Lab preceded theory and SC-01 was absent | Pass |
| An early slot leaves a gap before a fixed class | Prefer a slot adjacent to the fixed class | The flexible class was assigned Monday 12:00–14:00 before the fixed 14:00 class | Pass |
| Two fixed sessions leave a three-hour gap | Use the open block for a valid three-hour class | The flexible class filled Monday 11:00–14:00 and no SC-03 warning appeared | Pass |
| Mandatory times create a three-hour gap | Keep both fixed times and report the gap | Menu 4 and the export reported three gap hours for Year 1 on Monday | Pass |
| A manual move creates a gap and a second move closes it | Refresh the SC-03 warning after each valid move | The warning appeared after the first move and cleared after the second | Pass |
| Invalid rows and unavailable instructor or room | Report invalid rows, reject unavailable times and preserve the placement | Loader reported both invalid rows. Moves were rejected with HC-07 and HC-09. | Pass |

Sample outputs: [timetable export](../output/timetable-results.txt) and [classroom request draft](../output/classroom-request-TEST101-T.txt).

## 5. Limitations

- The greedy scheduler does not revisit previous assignments to search for a better overall timetable.
- Gap warnings count free hours between the first and last scheduled class for each year group on a day. Earlier placement decisions can leave gaps in the final timetable.
- Classroom requests are written as drafts. The application does not send email.

## 6. Running and demonstrating

Use Java 21 and launch `Main` from the project root so the relative input and output paths resolve. Load `data` for the standard schedule, then demonstrate a rejected move and a valid move. Load `test-data` and regenerate to demonstrate the room shortage, draft generation and export. See the [README](../README.md) for the build commands.

## 7. Contribution and assistance

The Git history records separate commits for manual moves and removal, and for classroom request drafts and timetable export. The team should use its contribution statement to describe the actual implementation and testing work. ChatGPT assisted with implementation guidance, troubleshooting, report drafting, and the implementation and verification of the scheduling preference changes.
