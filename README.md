# CourseSchedulerFX

A JavaFX desktop UI for the Smart Course Scheduler DSA project.

## Requirements

- JDK 21
- Maven 3.9+

## Run locally

```bash
mvn clean javafx:run
```

## Build package

```bash
mvn clean package javafx:jlink
```

## Notes

- Import the project as a Maven project in IntelliJ IDEA or VS Code.
- JavaFX is resolved by Maven, so you do not need to download a separate JavaFX SDK for normal Maven runs.
- Sample data is loaded automatically at startup.
- Course schedule input format: `MON 9-11, WED 9-10`
