# Smart Hospital Management System (CareFlow)

Java Swing hospital management project. The repository combines the GUI and UML materials with the Member 3 medical records, pharmacy, and billing code.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer

## Build and run

```sh
mvn test
mvn package
java -cp target/classes hospital.Main
```

On Windows, run `run.bat`. On macOS or Linux, run `./run.sh`.

## Current scope

The Swing screens are a standalone UI prototype and are not yet connected to the managers or file persistence. Appointment booking, appointment states, and the observed, strategy-based queue are implemented alongside the Member 3 medical record, pharmacy, and billing managers. Patient and some exception types are still minimal shared classes; broader workflows and application wiring remain future work. The test suite covers the appointment, queue, and Member 3 modules.

## Repository layout

- `src/main/java/hospital/gui/` - Swing frames, screens, dialogs, components, and theme.
- `src/main/java/hospital/model/` - hospital entities, queue entries, prescriptions, invoices, and billing types.
- `src/main/java/hospital/model/state/` - appointment lifecycle states.
- `src/main/java/hospital/manager/` - appointment, queue, medical record, pharmacy, and billing workflows.
- `src/main/java/hospital/exception/` - domain exceptions.
- `src/test/java/hospital/` - automated tests.
- `docs/uml/` - editable UML sources, rendered diagrams, and design notes.
- `docs/report/` - course project brief and report materials.
- `data/` - local runtime files; never add real patient data.

## Data and privacy

Use synthetic data for development and screenshots. Do not commit patient information, credentials, or private configuration.
