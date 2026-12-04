# Smart Hospital Management System

Java team project for a role-based hospital management application with a graphical interface, file-based persistence, and separate hospital workflows. See the course brief in the team's shared materials for the full requirements.

## Project status

This repository currently contains the project layout and contribution notes. Implementation, build configuration, and the choice of GUI toolkit and test framework are still to be agreed by the team. Do not treat the package folders as completed features.

## Repository layout

- `src/main/java/com/smarthospital/` - application layers and hospital modules.
- `src/main/resources/` - non-secret configuration and UI assets.
- `src/test/java/com/smarthospital/` - tests organized alongside the application packages.
- `src/test/resources/` - synthetic fixtures used by tests.
- `data/` - local runtime data and backups; never add real patient data.
- `docs/uml/` - use-case, class, sequence, activity, and state diagrams.
- `docs/report/` - project report and supporting material.
- `docs/screenshots/` - screenshots for the report and presentation.

## Package boundaries

- `domain` holds hospital concepts and rules that do not depend on the GUI or file format.
- `service` coordinates application workflows and enforces business rules.
- `repository` defines data-access contracts; `persistence/file` implements file storage.
- `ui` contains screens and reusable presentation components. Screens should call services instead of implementing business rules.
- `security`, `validation`, `notification`, and `config` hold supporting responsibilities.
- `app` is the composition/startup point that wires dependencies and opens the application.

Keep dependencies moving inward: UI may call services, services may use domain and repository abstractions, and file persistence should implement those abstractions. Keep UML diagrams current as design decisions change.

## Getting started as a team

1. Agree on Java version, Swing or JavaFX, build tool (Maven or Gradle), test framework, persistence format, and package/API conventions before implementation.
2. Add the chosen build configuration and document the exact build, test, and run commands here. There are no run commands yet because this scaffold has no build file or application code.
3. Split work by module, agree on shared interfaces and domain types first, and record owners in the team's planning notes.
4. Work on short-lived feature branches. Keep commits focused, pull/rebase from the shared branch regularly, and review teammates' changes before merging.
5. Add tests for normal, invalid, and boundary cases. Use synthetic test data and keep runtime data out of source packages.
6. Update UML and the report when architecture or important workflows change. Each member should be able to explain the whole system, not just their own module.

## Data and privacy

Runtime files belong under `data/`, not under `src/`. Use generated sample data for development and screenshots. Do not commit real patient information, credentials, or private configuration.

## Deliverables checklist

- [ ] Java application with role-based GUI and required hospital modules
- [ ] Reliable file-based persistence and clear error feedback
- [ ] Tests for normal operations, invalid operations, and boundaries
- [ ] UML diagrams aligned with the implementation
- [ ] Report covering architecture, OOP/SOLID, patterns, errors, tests, challenges, screenshots, and team contributions
- [ ] Exact setup, build, test, and run instructions added above
