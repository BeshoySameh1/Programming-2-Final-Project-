# CareFlow merge review

## Merge and conflict resolution

- Integrated the final contributor's patient, user, department, exception, validation, reporting, activity-log, persistence and facade classes into the existing Maven source tree.
- Replaced the placeholder `Patient` and scheduling-only `Doctor` models with the richer serializable person/user models. The two-argument `Patient` and three-argument `Doctor` constructors remain available for the appointment and medical modules.
- Kept the existing appointment state machine and queue strategy/observer implementations. Added the persistence-backed queue constructor and the `getWaiting()` / appointment `getAll()` compatibility accessors required by the facade and report layer.
- Connected application startup to `HospitalDataLoader`, `FileManager`, `HospitalManagementFacade` and account-based login. Role menus now come from the authenticated `User`.
- Migrated merged source and tests to the requested `com.careflow.*` namespace and updated imports and launch scripts.
- Added `Identifiable<ID>`, `GenericRepository<T, ID>` and `FileGenericRepository<T, ID>`. Writes persist a candidate collection before publishing it in memory.
- Added a pharmacy low-stock observer. It fires when a stock adjustment crosses from above to at or below the reorder level, including exact depletion to zero.
- `HospitalManagementFacade.callNext()` removes the patient from the waiting list but does not start a consultation. The doctor starts the visit through `startConsultation()` after the patient answers, preserving the no-response retry path.

## Architecture tree

```text
com.careflow
|-- data       FileManager, HospitalData, HospitalDataLoader, SampleData, Snapshot
|-- exception  HospitalException and domain exception subclasses
|-- facade     HospitalFacade, HospitalManagementFacade
|-- gui        Swing frames, screens, dialogs and reusable components
|-- manager    user account, patient, doctor, appointment, queue, records, pharmacy, billing and reports
|-- model      Entities, enums, value objects, builders and billing decorators
|   `-- state  Appointment lifecycle State implementations
`-- repository GenericRepository and FileGenericRepository

src/test/java/com/careflow
|-- Member1Test
|-- AppointmentManagerTest
|-- AppointmentStateTest
|-- QueueManagerTest
|-- Member3Test
|-- FileGenericRepositoryTest
`-- PharmacyObserverTest
```

## Patterns and discussion notes

| Pattern | Class | File path | Problem solved / talking point |
| --- | --- | --- | --- |
| Factory Method | `UserFactory` | `src/main/java/com/careflow/model/UserFactory.java` | Centralizes role-specific user creation; adding a role updates the factory. |
| Builder | `PrescriptionBuilder`, `InvoiceBuilder` | `src/main/java/com/careflow/model/PrescriptionBuilder.java`, `InvoiceBuilder.java` | Assembles optional line items, then validates at build time. |
| Facade | `HospitalManagementFacade` | `src/main/java/com/careflow/facade/HospitalManagementFacade.java` | Offers one GUI-facing entry point over role checks and managers. |
| Decorator | `DiscountDecorator`, `PercentageDiscountDecorator`, `FixedDiscountDecorator` | `src/main/java/com/careflow/model/DiscountDecorator.java`, `PercentageDiscountDecorator.java`, `FixedDiscountDecorator.java` | Composes invoice reductions without a subclass per discount combination. |
| State | `AppointmentState`, `BookedState`, `CheckedInState`, `InProgressState`, `CompletedState`, `CancelledState`, `NoShowState` | `src/main/java/com/careflow/model/state/` | Keeps legal lifecycle transitions with the current appointment state. |
| Strategy | `QueueStrategy`, `FifoStrategy`, `PriorityStrategy` | `src/main/java/com/careflow/manager/QueueStrategy.java`, `FifoStrategy.java`, `PriorityStrategy.java` | Changes queue ordering independently from queue operations. |
| Observer | `QueueObserver`, `PharmacyLowStockObserver` | `src/main/java/com/careflow/manager/QueueObserver.java`, `PharmacyLowStockObserver.java` | Notifies screens/services when queue or low-stock state changes. |
| Memento support | `Snapshot<T>` | `src/main/java/com/careflow/data/Snapshot.java` | Captures a serializable snapshot for facade rollback. |

## SOLID map

| Principle | File path(s) | Evidence |
| --- | --- | --- |
| Single Responsibility | `src/main/java/com/careflow/manager/PatientValidator.java`, `PatientManager.java`, `src/main/java/com/careflow/data/FileManager.java`, `ReportManager.java` | Validation, entity operations, file I/O and reporting are separated from Swing presentation. |
| Open/Closed | `src/main/java/com/careflow/manager/QueueStrategy.java`, `src/main/java/com/careflow/model/DiscountDecorator.java`, `src/main/java/com/careflow/repository/GenericRepository.java` | New queue rules implement `QueueStrategy`; reductions extend `DiscountDecorator`; repository logic is reusable across identified entities. |
| Liskov Substitution | `src/main/java/com/careflow/model/User.java`, `src/main/java/com/careflow/model/state/AppointmentState.java`, `src/main/java/com/careflow/repository/GenericRepository.java` | Role classes substitute for `User`; appointment states share a transition contract; file repositories satisfy `GenericRepository`. |
| Interface Segregation | `src/main/java/com/careflow/manager/QueueObserver.java`, `PharmacyLowStockObserver.java`, `QueueStrategy.java`, `src/main/java/com/careflow/repository/GenericRepository.java` | Observer, strategy and CRUD contracts expose focused methods. |
| Dependency Inversion | `src/main/java/com/careflow/facade/HospitalManagementFacade.java`, `src/main/java/com/careflow/repository/GenericRepository.java` | GUI workflows use a facade and repository callers can depend on an abstraction. The facade still holds concrete manager implementations. |

## Validation

- Main and test sources compiled on JDK 8, matching the NetBeans project settings.
- JUnit Platform Console 1.11.4 ran 108 tests: 108 passed, 0 failed.
- Coverage includes roles/login, patient and doctor validation, appointment states and shift boundaries, queue strategies and missed calls, persistence backup/recovery/rollback, records and prescriptions, exact stock depletion and low-stock notification, billing/payment edges, generic repository CRUD/reload, empty results, concurrent facade operations and dispense rollback after persistence failure.

## UML alignment

- Add `User`, role subclasses, `UserFactory`, `UserManager`, `Department`, `DoctorManager`, `PatientManager` and `PatientValidator` to the class diagram.
- Show `HospitalManagementFacade` coordinating managers, `FileManager<HospitalData>` persistence and `Snapshot<HospitalData>` rollback.
- Add `GenericRepository<T, ID>`, `FileGenericRepository<T, ID>` and `Identifiable<ID>` to the repository view.
- In appointment sequences, show check-in and queue insertion, call-next removal, no-response retry or no-show, then `startConsultation()` after the patient answers.
- Add a pharmacy sequence that validates the full quantity batch before mutation, updates prescription and invoice state, then emits a low-stock observer callback when the reorder level is crossed.
- Keep the appointment State diagram aligned with the `*State` classes and terminal states.

