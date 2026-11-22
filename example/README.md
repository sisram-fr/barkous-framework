# Barkous example: a school

A complete application built with Barkous. It enrolls students, keeps the catalog of courses,
records grades and computes the report card of a term.

It shows the two ways to build a module with Barkous, and the three ways modules talk to each
other.

| Module | Kind | Style |
|--------|------|-------|
| `student` | core domain | DDD and CQRS: aggregate, domain service, commands, queries, events |
| `grading` | core domain | same, plus a calculation domain service |
| `course` | supporting context | ready-made CRUD |
| `directory` | read model | a copy of the students in Elasticsearch, fed by events |
| `platform` | technical | shared setup (the `Clock`), no business rule |

## The modules

Each module is a package of `com.sqidram.example`. A module only uses the **public part** of
another one: its root package, and `domain.aggregate`, `domain.valueobject` and `domain.event`.
Spring Modulith and the Barkous rules fail the build otherwise.

```mermaid
flowchart LR
    subgraph student["student"]
        SE["domain.event<br/>StudentEnrolledEvent<br/>StudentRenamedEvent"]
        SA["domain.aggregate<br/>StudentId"]
    end
    subgraph course["course"]
        CC["CourseCatalog"]
        CD["CourseDeletionCheck"]
    end
    subgraph grading["grading"]
        GL["StudentRosterListener"]
        GH["handlers"]
        GC["GradedCourseDeletionCheck"]
    end
    subgraph directory["directory"]
        DL["DirectoryListener"]
    end
    platform["platform<br/>Clock"]

    SE -- "1. event" --> GL
    SE -- "1. event" --> DL
    GH -- "uses the id" --> SA
    GH -- "2. call" --> CC
    GC -. "3. implements" .-> CD
```

The three ways, from the loosest to the tightest:

1. **Event**: `student` publishes `StudentEnrolledEvent` and `StudentRenamedEvent`. It does not
   know that `grading` listens. `grading` keeps its own list of students from these events, so it
   never calls `student`.
2. **Call**: `grading` needs the credits of the courses right now. It calls `CourseCatalog`, the
   public API of `course`.
3. **Reversed port**: `course` must not delete a course that has grades, but it cannot call
   `grading`: that would be a cycle. So `course` declares `CourseDeletionCheck`, and `grading`
   implements it.

`grading` depends on `student` and `course`; nothing depends on `grading`. `directory` only
listens to `student`.

## Inside a module

Every core module has the same layout. The package tells what a class is; a class with a
technical role ends with that role.

```
com.sqidram.example.student
├── domain                              plain Java: no Spring, no JPA
│   ├── aggregate     Student, StudentId                    public
│   ├── valueobject   Email                                 public
│   ├── event         StudentEnrolledEvent, StudentRenamedEvent   public
│   ├── service       StudentEnrollmentService
│   └── repository    StudentRepository                     port of the domain
└── internal                            only this module uses it
    ├── application
    │   ├── command   EnrollStudentCommand + Handler, RenameStudentCommand + Handler
    │   ├── query     GetStudentQuery + Handler, SearchStudentsQuery + Handler...
    │   ├── listener  WelcomeNewStudentsListener
    │   ├── port      StudentReadModel                      port of the read side
    │   ├── request   EnrollStudentRequest, RenameStudentRequest
    │   └── response  StudentView (also the search contract), EnrolledStudent
    ├── persistence
    │   ├── entity      StudentEntity                       the table
    │   ├── repository  StudentJpaRepository                Spring Data
    │   └── adapter     StudentRepositoryAdapter, StudentReadModelAdapter
    └── web
        └── controller  StudentController
```

`student` has no public service: other modules only need its events and its ids.

```
com.sqidram.example.grading
├── domain
│   ├── aggregate     GradeSheet, GradeSheetId
│   ├── valueobject   Grade, Term, CourseId, ReportCard, Mention...
│   ├── event         GradeRecordedEvent
│   ├── service       ReportCardCalculationService
│   └── repository    GradeSheetRepository
└── internal
    ├── application
    │   ├── command   RecordGradeCommand + Handler
    │   ├── query     GetReportCardQuery + Handler
    │   ├── listener  StudentRosterListener                 events of student
    │   ├── port      StudentRoster                         the students grading knows
    │   ├── service   GradedCourseDeletionCheck             implements a port of course
    │   ├── request   RecordGradeRequest
    │   └── response  ReportCardView
    ├── persistence
    │   ├── entity      GradeSheetEntity, RosterStudentEntity
    │   ├── repository  GradeSheetJpaRepository, RosterStudentJpaRepository
    │   └── adapter     GradeSheetRepositoryAdapter, StudentRosterAdapter
    └── web
        └── controller  GradingController
```

The dependencies only point inwards, as in the
[Explicit Architecture](https://herbertograca.com/2017/11/16/explicit-architecture-01-ddd-hexagonal-onion-clean-cqrs-how-i-put-it-all-together/):

```mermaid
flowchart TB
    subgraph infrastructure["Infrastructure ring"]
        C["web.controller<br/>StudentController"]
        A["persistence.adapter<br/>StudentRepositoryAdapter"]
        E["persistence.entity + repository<br/>StudentEntity, StudentJpaRepository"]
    end
    subgraph application["Application ring"]
        H["command / query<br/>EnrollStudentHandler"]
        P["port<br/>StudentReadModel"]
    end
    subgraph domain["Domain ring"]
        S["service<br/>StudentEnrollmentService"]
        AG["aggregate<br/>Student"]
        R["repository<br/>StudentRepository"]
    end

    C -->|"CommandBus / QueryBus"| H
    H --> S
    S --> AG
    S --> R
    H --> R
    A -.->|implements| R
    A -.->|implements| P
    A --> E
```

## Students: aggregate, domain service, events

`Student` checks its own rules (a name of 1 to 100 characters) and records an event for each
change: `StudentEnrolledEvent`, `StudentRenamedEvent`. The rule "one email, one student" is about
**all** the students, so it cannot live in one `Student`: it is the `StudentEnrollmentService`
domain service.

A domain service is plain Java with the jMolecules `@Service` annotation; Barkous declares it as a
Spring bean, so the domain never imports Spring.

```java
@org.jmolecules.ddd.annotation.Service
public class StudentEnrollmentService {
    public Student enroll(String name, Email email, String enrolledBy) throws DomainException {
        if (students.existsByEmail(email)) {
            throw new DomainException("A student is already enrolled with this email", AlertLevel.ERROR);
        }
        return Student.enroll(name, email, enrolledBy, clock);
    }
}
```

The handler only coordinates: it gets the user from the `CurrentUser` port of the kernel, calls
the domain, saves the student and publishes its events. The other modules react **after the
commit**, in another thread:

```mermaid
sequenceDiagram
    actor Admin
    participant C as StudentController
    participant H as EnrollStudentHandler
    participant S as StudentEnrollmentService
    participant R as StudentRepository
    participant DB as Database
    participant L as StudentRosterListener (grading)

    Admin->>C: POST /api/v1/students
    C->>H: EnrollStudentCommand, through the CommandBus
    H->>S: enroll(name, email, current user)
    S->>R: existsByEmail(email)
    S-->>H: new Student + StudentEnrolledEvent
    H->>R: save(student)
    H->>DB: publish: the event is stored with the student
    Note over H,DB: one transaction, then commit
    C-->>Admin: 201 Created
    DB-)L: after the commit, in another thread
    L->>DB: add the student to the roster, mark the event as done
```

## Events between modules

`grading` reacts to the events of `student` with `@ApplicationModuleListener`:

```java
@Component
class StudentRosterListener {
    @DomainEventHandler
    @ApplicationModuleListener
    void on(StudentEnrolledEvent event) {
        roster.put(event.studentId(), event.name());
    }
}
```

`@ApplicationModuleListener` means: after the commit of the publisher, in another thread, in a
transaction of its own. A failing listener does not undo the enrollment.

The **event publication registry** of Spring Modulith (`spring-modulith-events-jpa`) makes it safe:

- each event is stored in the `event_publication` table, in the same transaction as the change;
- it is marked as done once the listener has handled it;
- when the application stops or the listener fails, the event stays in the table and can be sent
  again (`spring.modulith.events.republish-outstanding-events-on-restart=true`, or
  `IncompleteEventPublications`).

In production, create the `event_publication` table with your other tables.

Because the listener runs in another thread, a test that enrolls a student waits for grading to
know it:

```java
await().until(() -> roster.nameOf(studentId).isPresent());
```

## Directory: a read model in a search engine

`directory` keeps its own copy of the students in Elasticsearch, and answers searches from it.
The students stay in PostgreSQL: the search engine only holds a read model.

```mermaid
sequenceDiagram
    participant API as StudentController
    participant DB as PostgreSQL
    participant L as DirectoryListener
    participant ES as Elasticsearch
    participant D as DirectoryController
    API->>DB: save the student and the event (one transaction)
    DB-->>L: StudentEnrolledEvent, after the commit
    L->>ES: put the StudentCardDocument
    D->>ES: ?q=name:startWith:Ad (Searcher of StudentCardView)
```

- The search contract is `StudentCardView`, a `@QueryModel` record with `@Queryable` fields, as in
  every module. `DirectoryReadModelAdapter` creates its searcher with the
  `ElasticsearchSearchFactory`: nothing else changes for the clients.
- The searched texts of `StudentCardDocument` are `Keyword` fields. A `Text` field stops the
  application at startup.
- Elasticsearch is not in the transaction of the student. The event publication registry keeps
  each event until `DirectoryListener` has handled it: when Elasticsearch is down, nothing is lost.
- A rename that arrives before the student is in the directory fails, and the event stays in the
  registry to be sent again.

| Endpoint | Role |
|----------|------|
| `GET /api/v1/directory?q=email:startWith:ada` | any valid token |
| `GET /api/v1/directory/search-fields` | any valid token |

## Grading: a calculation domain service

A teacher records grades in a `GradeSheet`: one sheet per student and term (`2026-T1`), at most 10
grades per course. The report card needs the grade sheet **and** the credits of the courses, which
belong to another module: the calculation fits in neither, so it is the
`ReportCardCalculationService` domain service. It has no dependency and is tested in plain Java.

```mermaid
classDiagram
    direction LR
    class GradeSheet {
        <<aggregate root>>
        GradeSheetId id
        StudentId student
        Term term
        record(CourseId, Grade, Clock)
        gradesByCourse()
    }
    class RecordedGrade {
        <<value object>>
        CourseId course
        Grade grade
    }
    class Grade {
        <<value object>>
        BigDecimal value  0 to 20
    }
    class ReportCardCalculationService {
        <<domain service>>
        calculate(GradeSheet, CourseWeight list) ReportCard
    }
    class ReportCard {
        <<value object>>
        Line list
        BigDecimal average
        Mention mention
        int earnedCredits
    }
    GradeSheet "1" *-- "many" RecordedGrade
    RecordedGrade --> Grade
    ReportCardCalculationService ..> GradeSheet : reads
    ReportCardCalculationService ..> ReportCard : creates
```

The rules of the report card:

- average of a course: the average of its grades;
- average of the term: the course averages weighted by their credits, rounded half up to two
  decimals at the end only;
- mention: `FAILED` below 10, `PASSED` from 10, `FAIRLY_GOOD` 12, `GOOD` 14, `VERY_GOOD` 16;
- credits earned: the credits of the courses with an average of 10 or more.

The query handler gathers the data, then lets the domain compute. The name of the student comes
from the roster of grading; the courses come from `course`, by a direct call:

```mermaid
sequenceDiagram
    actor Reader
    participant H as GetReportCardHandler
    participant SR as StudentRoster (grading)
    participant R as GradeSheetRepository
    participant CC as CourseCatalog (course)
    participant S as ReportCardCalculationService

    Reader->>H: GetReportCardQuery(student, 2026-T1)
    H->>SR: nameOf(studentId)
    H->>R: find(studentId, term)
    H->>CC: findAll(graded course ids)
    H->>S: calculate(sheet, course weights)
    S-->>H: ReportCard
    H-->>Reader: ReportCardView (with names and codes)
```

| Endpoint | Role |
|----------|------|
| `POST /api/v1/students/{id}/terms/2026-T1/grades` with `{"courseId":1,"grade":15.5}` | `TEACHER` |
| `GET /api/v1/students/{id}/terms/2026-T1/report-card` | any valid token |

## Courses: ready-made CRUD and a reversed port

A course is reference data with almost no rules. Writing commands for it would be wasted effort, so
it uses the ready-made CRUD of Barkous:

```java
@Service
public class CourseService extends JpaCrudService<CourseRepository, CourseEntity, Long> { ... }

@RestController
class CourseController extends CrudRestController<CourseEntity, Long, CourseResource> { ... }
```

Use this style only for such data. As soon as real rules appear, move to commands and queries.

Each call to `CourseService` opens and closes its own transaction: `JpaCrudService` does it, no
`@Transactional` is needed. Open-in-view is off, so the controller maps a detached `CourseEntity`
and runs no SQL.

The topics of a course are a lazy relation (`@ElementCollection(fetch = LAZY)` with
`@BatchSize`). `CourseResource` shows them, so `CourseService` asks for them to be loaded while
the transaction is open:

```java
@Override
protected Set<String> fetchedRelations() {
    return Set.of("topics");
}
```

```mermaid
sequenceDiagram
    actor Client
    participant C as CourseController
    participant S as CourseService
    participant DB as Database

    Client->>C: GET /api/v1/courses?q=credits:gte:3
    C->>S: search(...)
    Note over S,DB: read-only transaction
    S->>DB: select the courses of the page
    S->>DB: select the topics of these courses (one query, @BatchSize)
    Note over S,DB: transaction closed
    S-->>C: detached courses, topics loaded
    C-->>Client: JSON with the topics
```

`CourseApiTest` checks that the topics come back on create, read, search and replace, and that
the open-in-view interceptor is not there.

One rule exists: a course with grades must be kept. `course` cannot ask `grading` directly
(`grading` already uses `course`), so it declares a port that the other modules implement:

```java
// In course, public
@ApplicationRing
public interface CourseDeletionCheck {
    Optional<String> reasonToKeep(long courseId);
}

// In grading.internal.application.service
@Service
class GradedCourseDeletionCheck implements CourseDeletionCheck { ... }
```

```mermaid
sequenceDiagram
    actor Admin
    participant C as CourseController
    participant S as CourseService (course)
    participant G as GradedCourseDeletionCheck (grading)

    Admin->>C: DELETE /api/v1/courses/1
    C->>S: deleteIfUnused(1)
    S->>G: reasonToKeep(1)
    G-->>S: "Students have grades in this course"
    S-->>C: DomainException
    C-->>Admin: 400 with the reason
```

`CourseService` receives every `CourseDeletionCheck` bean of the application. A new module that
uses courses adds its own check, without changing `course`.

## What the build checks

`ArchitectureTest` runs the Barkous rules, and one rule per library (JPA only in
`internal.persistence`, Spring Web only in `internal.web.controller`, MapStruct only in
`internal.web.mapper`). `ModularityTest` runs Spring Modulith with the Barkous strategy (see
`spring.modulith.detection-strategy` in `application.yaml`); it also writes the module diagrams to
`build/spring-modulith-docs`.

Each mistake below was made on purpose in this example, and the build failed:

| Mistake | ArchUnit (Barkous rules) | Spring Modulith |
|---------|:------------------------:|:---------------:|
| `course` uses a class of `student.internal` | yes | yes |
| A cycle: `course` uses `grading`, which uses `course` | | yes |
| `grading` uses `StudentRepository` (domain, but not public) | | yes |
| The domain uses Spring | yes | |
| An aggregate in `domain.aggregate` uses the application ring | yes | |
| The domain of `grading` calls `CourseCatalog`, an application service | yes | yes |
| A handler uses JPA | yes | |
| A class calls a controller | yes | |
| A controller calls a secondary adapter | yes | yes |
| `platform` uses a business module | yes | |
| A command with a mutable field | yes | |
| A domain service named `Helper`, outside `domain.service` | yes | |
| A handler outside `application.command` | yes | |
| A query without the `Query` suffix | yes | |
| `@Queryable` on `StudentEntity.name` (the table, not the read model) | yes | |
| An Elasticsearch document named `StudentCardEs` (not `...Document`) | yes | |
| `grading` uses `StudentId` and the events of `student` (allowed) | passes | passes |

Unsafe settings are caught too: the application refuses to start, or a test fails.

| Mistake | Result |
|---------|--------|
| `barkous.security.cors.allowed-origins: "*"` in `application.yaml` | `StudentApiTest` fails: `Invalid CORS setting barkous.security.cors.allowed-origins '*'` |
| `spring.jpa.open-in-view: true` in `application.yaml` | `CourseApiTest` fails: `Expecting empty but was: ["openEntityManagerInViewInterceptor"]` |
| `CourseService.fetchedRelations()` does not list `topics` | `CourseApiTest` fails: reading a course answers 500 (`LazyInitializationException`) |
| `@Queryable(path = "fullName")` on `StudentView.name`, a path the table does not have | `StudentApiTest` fails at startup: `StudentView.name: the path fullName does not exist on StudentEntity` |
| `StudentCardDocument.name` as a `Text` field, searched by `StudentCardView.name` | `DirectoryApiTest` fails at startup: `StudentCardView.name: StudentCardDocument.name must be a Keyword field to be searched` |

## Run it

`compose.yaml` starts PostgreSQL, Elasticsearch and Keycloak: realm `barkous`, users `alice` (`STUDENT_ADMIN`
and `TEACHER`) and `bob` (`STUDENT_READER`), password = user name. These are local test data only.
With the `local` profile, Spring Boot starts them for you (Docker needed):

```sh
./gradlew :example:student:bootRun --args='--spring.profiles.active=local'

TOKEN=$(curl -s -d grant_type=password -d client_id=barkous-cli -d username=alice -d password=alice \
  http://localhost:8180/realms/barkous/protocol/openid-connect/token | jq -r .access_token)

API=http://localhost:8080/api/v1
AUTH="Authorization: Bearer $TOKEN"
JSON="Content-Type: application/json"

# A course (6 credits) and a student
COURSE=$(curl -s -H "$AUTH" -H "$JSON" -d '{"code":"MATH-101","title":"Mathematics","credits":6}' \
  $API/courses | jq -r .id)
STUDENT=$(curl -s -H "$AUTH" -H "$JSON" -d '{"name":"Ada Lovelace","email":"ada@example.org"}' \
  $API/students | jq -r .id)

# Two grades, then the report card of the term
for GRADE in 12 16; do
  curl -H "$AUTH" -H "$JSON" -d "{\"courseId\":$COURSE,\"grade\":$GRADE}" \
    $API/students/$STUDENT/terms/2026-T1/grades
done
curl -H "$AUTH" $API/students/$STUDENT/terms/2026-T1/report-card | jq

# A new name reaches the report card through an event
curl -X PUT -H "$AUTH" -H "$JSON" -d '{"name":"Ada King"}' $API/students/$STUDENT/name
curl -H "$AUTH" $API/students/$STUDENT/terms/2026-T1/report-card | jq .studentName

# The course has grades: deleting it is refused
curl -X DELETE -H "$AUTH" $API/courses/$COURSE | jq

# The directory, searched in Elasticsearch
curl -H "$AUTH" "$API/directory?q=email:startWith:ada" | jq
```

The tests run on H2, with Elasticsearch in Docker (Testcontainers, started once for all the API
tests): `./gradlew :example:student:test`. Docker must run.
