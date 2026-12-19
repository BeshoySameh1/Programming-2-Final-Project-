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

The Swing screens are a standalone UI prototype and are not yet connected to the managers or file persistence. The medical record, pharmacy, and billing managers are included with the Member 3 tests. Patient, Doctor, Appointment, and exception classes provide the minimal types required by that module; broader workflows and application wiring remain future work. The test suite exercises the Member 3 module.

## Repository layout

- `src/main/java/hospital/gui/` - Swing frames, screens, dialogs, components, and theme.
- `src/main/java/hospital/model/` - hospital entities, prescriptions, invoices, and billing types.
- `src/main/java/hospital/manager/` - medical record, pharmacy, and billing workflows.
- `src/main/java/hospital/exception/` - domain exceptions.
- `src/test/java/hospital/` - automated tests.
- `docs/uml/` - editable UML sources, rendered diagrams, and design notes.
- `docs/report/` - course project brief and report materials.
- `data/` - local runtime files; never add real patient data.

## Data and privacy

Use synthetic data for development and screenshots. Do not commit patient information, credentials, or private configuration.
