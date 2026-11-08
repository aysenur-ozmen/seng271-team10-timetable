# Department Course Timetable Management System

SENG 271 term project — Team 10.

## Team

| Member | GitHub |
|---|---|
| Ayşenur Özmen | https://github.com/aysenur-ozmen |
| Irmak Nayır | https://github.com/Irmak-Nayir |

## Requirements

- JDK 21

## Compile and Run

Open a terminal in the repository root and run:

```bash
javac -d out src/*.java
java -cp out Main
```

Alternatively, open the project in IntelliJ IDEA, select JDK 21
and run Main.java.

## Current Status

Code v1 is the initial Java project skeleton for Checkpoint 1.

Included:
- 12 classes following the SDD v2 structure
- Console menu with invalid input handling and normal exit
- Domain model relationships
- Time slot overlap checks
- Room and instructor availability checks

Not implemented yet:
- CSV and TXT input processing
- Automatic scheduling and full constraint checking
- Manual assignment moves
- Result export and classroom request drafts
- Full warning recalculation

Menu options may display "Not implemented yet."
Enter 0 to exit.

## Documentation

- SRS v1: docs/requirements/SRS-v1.pdf
- SRS v2: docs/requirements/SRS-v2.pdf
- SDD v1: docs/design/SDD-v1.pdf
- SDD v2: docs/design/SDD-v2.pdf
- Class diagram source: docs/design/class-diagram-v2.dot
- Flowchart source: docs/design/scheduling-flowchart-v2.dot
- Checkpoint report: docs/checkpoints/Checkpoint-1-Report.pdf
- Team agreement: docs/team-agreement.md

## Validation

The Java skeleton was compiled using Java 21.
Menu selection, invalid input and normal exit were checked.
Full scheduling functionality has not been tested.

## AI Assistance

ChatGPT assisted with document drafts, class skeletons,
explanations and troubleshooting. Both members are responsible
for reviewing, understanding and explaining the submitted work.