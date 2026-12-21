# Smart Hospital Management System (CareFlow)

CareFlow is a Java Swing hospital management project. The repository now combines the user, patient, doctor, persistence and facade layer with the appointment, queue, medical record, pharmacy and billing modules.

## Requirements

- JDK 8 or newer
- Apache NetBeans, or Maven 3.8 or newer

## Build and run

```sh
mvn test
mvn package
java -cp target/classes com.careflow.Main
```

On Windows, run `run.bat`. On macOS or Linux, run `./run.sh`.
To build and run on Windows without Maven, use `run-no-maven.bat`. To open the Ant project in NetBeans, open this repository folder.

## Current scope

Startup loads and recovers `data/hospital.dat`, role accounts authenticate through the user manager, and role navigation comes from each account. Business workflows are exposed through `HospitalManagementFacade`, which applies role checks and rolls back failed writes. The manager layer covers patient and doctor administration, appointment scheduling and states, queueing, clinical records, prescriptions, inventory, billing, reports and persistence.

The Swing screens retain several prototype actions and are not all wired to live facade operations yet. The backend and persistence paths are covered by the automated tests; UI completeness is not implied by those tests.

## Demo accounts

| Role | Username | Password |
| --- | --- | --- |
| Administrator | `admin` | `admin123` |
| Receptionist | `reception` | `reception123` |
| Doctor | `dr.ahmed` | `doctor123` |
| Pharmacist | `pharmacist` | `pharma123` |
| Accountant | `accountant` | `account123` |

## Repository layout

- `src/main/java/com/careflow/gui/` - Swing frames, screens, dialogs, components, and theme.
- `src/main/java/com/careflow/model/` - hospital entities, queue entries, prescriptions, invoices, and billing types.
- `src/main/java/com/careflow/model/state/` - appointment lifecycle states.
- `src/main/java/com/careflow/manager/` - appointment, queue, medical record, pharmacy, and billing workflows.
- `src/main/java/com/careflow/repository/` - type-safe generic repository contracts and atomic file repository base.
- `src/main/java/com/careflow/data/` - hospital snapshot, file store, sample data and recovery.
- `src/main/java/com/careflow/facade/` - role-checked transactional application facade.
- `src/main/java/com/careflow/exception/` - domain exceptions.
- `src/test/java/com/careflow/` - automated tests.
- `docs/uml/` - editable UML sources, rendered diagrams, and design notes.
- `docs/report/` - course project brief and report materials.
- `data/` - local runtime files; never add real patient data.

## Data and privacy

Use synthetic data for development and screenshots. Do not commit patient information, credentials, or private configuration.

See [Test-Validation.md](docs/report/Test-Validation.md) for the latest automated coverage and test run summary.
