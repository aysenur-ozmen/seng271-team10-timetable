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

## Final Version Features

- Option 5 moves an assignment after checking scheduling constraints.
- Option 6 removes an assignment and lists it under scheduling problems.
- Option 7 creates and saves a classroom request email draft.
- Option 8 displays the timetable and exports it to `output/timetable-results.txt`.
- The scheduler considers instructor hours, preferred times and rooms, and theory-before-lab order. It also tries to reduce gaps between classes for the same year group.
- Available scheduling warnings are recalculated after generation, moves and removals.

## Demo Inputs

- Load `data` and generate the timetable to see 13 assigned sessions.
- Load `test-data` and generate the timetable to see `TEST101-T`
  reported as `NO ROOM`. Use option 7 to create its classroom request draft.

## Documentation

- [Final Project Report](docs/Final-Project-Report.md)
- [Final SRS](docs/requirements/SRS-Final.md)
- [Final SDD](docs/design/SDD-Final.md)
- [Checkpoint 1 Report](docs/checkpoints/Checkpoint-1-Report.pdf)
- [Checkpoint 2 Report](docs/checkpoints/Checkpoint-2-Report.pdf)
- [Team Agreement](docs/team-agreement.md)

## AI Assistance

ChatGPT assisted with code development, documentation,
explanations and troubleshooting. Both members review,
test and take responsibility for the submitted work.

## Demo Video

[Watch the Team 10 Final Demo](./Team10-Demo.mp4)
