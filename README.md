# Department Course Timetable Management System

SENG 271 Term Project — Team 10

## Team Members

| Member | GitHub |
|---|---|
| Ayşenur Özmen | @aysenur-ozmen |
| Irmak Nayır | @Irmak-Nayir |

## Requirements

- JDK 21
- IntelliJ IDEA or a terminal

## Compile and Run

Run these commands from the project root:

```bash
javac -d out src/*.java
java -cp out Main
```

## How to Use

1. Select option 1 to load input data.
2. Enter `data` for the normal dataset.
3. Select option 2 to generate the timetable.
4. Select option 3 and enter a year between 1 and 4.
5. Select option 4 to view scheduling problems.
6. Select option 0 to exit.

## Input Files

- courses.csv
- instructors.txt
- rooms.csv
- constraints.txt

The application supports CSV and TXT input formats.

## Development Progress

- Code v1: Java skeleton and console menu.
- Code v2: Input processing and object creation.
- Code v3: Automatic scheduling and constraint checks.
- Code v4: Year timetable display and unassigned session reports.

## Test Results

Normal dataset (`data`):
- 8 courses
- 13 assigned sessions
- 0 unassigned sessions

Capacity test dataset (`test-data`):
- 9 courses
- 13 assigned sessions
- 1 unassigned session
- TEST101-T: NO ROOM

## Planned Improvements

- Advanced soft constraint handling
- Manual assignment modification
- Full warning recalculation
- Result export
- Classroom request drafts

## Documentation

- SRS: docs/requirements/SRS-v2.pdf
- SDD: docs/design/SDD-v2.pdf
- Checkpoint 1: docs/checkpoints/Checkpoint-1-Report.pdf
- Team agreement: docs/team-agreement.md

## AI Assistance

ChatGPT assisted with code development, documentation,
explanations and troubleshooting. Both members review,
test and take responsibility for the submitted work.