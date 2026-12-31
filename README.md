# Kata 3 – Web service client with Java HttpClient and Gson

## 1. Goal

This kata consumes a public **JSON web service** with `java.net.http.HttpClient`. It converts the response into Java objects with **Gson** and writes a **transformed result** to a UTF-8 JSON file, also with Gson.

The service is the **[Random User API](https://randomuser.me/)**, which returns randomly generated user profiles. The client requests 20 users with a fixed `seed`. Because of the seed, the response is always the same, so the generated file can be compared with the expected result.

The main learning goals are:

- Build a `GET` request with `HttpRequest` and read the `HttpResponse`, controlling the method, the timeout, the HTTP status and the body.
- Keep the **deserialization** of the response (external DTOs) separate from the **serialization** of the result (own model).
- Apply **hexagonal architecture (ports and adapters)**. HTTP communication, data transformation and result writing are kept in separate components, so the model and the use case do not depend on `HttpClient` or Gson.
- Report HTTP errors, connection failures or timeouts, and invalid JSON responses **in different ways**.

## 2. Requirements and dependencies

| Item | Version | Purpose |
|---|---|---|
| JDK | 26 or later (`pom.xml` targets Java 26; tested with JDK 27) | Compile and run |
| Maven | 3.x | Build tool |
| `java.net.http.HttpClient` | Included in the JDK | HTTP requests |
| `com.google.code.gson:gson` | 2.14.0 | JSON ⇄ Java objects |
| `org.junit.jupiter:junit-jupiter` | 5.12.2 | Automated tests (`test` scope) |
| `maven-surefire-plugin` | 3.5.4 | Runs the tests |
| `exec-maven-plugin` | 3.5.0 | Runs `Main` from Maven |

The normal run needs an Internet connection because it calls `https://randomuser.me`. The automated tests do **not** need Internet, because they start a local HTTP server.

## 3. How to build and run

```bash
git clone https://github.com/Shadowdark80/kata3.git
cd kata3
mvn clean package      # compiles the project and runs the 11 tests
mvn exec:java          # calls the service and writes users_report.json
```

You can also open the project in **IntelliJ IDEA**, reload Maven and run `software.ulpgc.katas.Main`.

The **URL** and the **output file** are configured in `Main`, outside the transformation. Both can be changed with optional command-line arguments:

```bash
mvn exec:java -Dexec.args="<url> <output-file>"
```

| Argument | Default value |
|---|---|
| `url` | `https://randomuser.me/api/?results=20&seed=kata3&inc=gender,name,email,dob,nat` |
| `output-file` | `users_report.json` |

The **timeout** is a fixed value of 10 seconds (`Main.TIMEOUT`). It is used as both the connect timeout and the request timeout.

When the run succeeds, the console shows:

```
Report written to <absolute path>/users_report.json
```

## 4. Project structure and main classes

```
src/main/java/software/ulpgc/katas
├── Main.java                                   # Composition root: URL, output file and timeout; wires loader, use case and serializer
├── architecture                                # Business rules: plain Java only, knows nothing about infrastructure
│   ├── dtos/RandomUserResponse.java            # External contract: {"results": [...]}
│   ├── dtos/UserDto.java                       # External user fields (gender, name, email, dob, nat) + isValid() / toUser()
│   ├── model/User.java                         # Output user (fullName, email, gender, age, nationality)
│   ├── model/UserReport.java                   # Output report: counters, average age, groupings and users
│   ├── ports/in/UserLoader.java                # Input port: provides the user records to the domain
│   ├── ports/out/ReportJsonSerializer.java     # Output port: writes the report
│   └── domain/GenerateUserReportUseCase.java   # Transformation: select fields, discard incomplete records, summarise
└── infrastructure/adapters                     # Connection with the outside world, uses architecture
    ├── HttpUserLoader.java                     # HttpClient GET with timeouts; checks the status before parsing (implements UserLoader)
    ├── GsonUserDeserializer.java               # Response body → RandomUserResponse DTOs (Gson)
    ├── GsonUserSerializer.java                 # UserReport → pretty-printed UTF-8 JSON (Gson, implements ReportJsonSerializer)
    └── ErrorReporter.java                      # try/catch of the run: prints a different message for each kind of error

src/test/java/software/ulpgc/katas
├── architecture/domain/GenerateUserReportUseCaseTest.java
└── infrastructure/adapters
    ├── HttpUserLoaderTest.java
    ├── JsonTransformationTest.java
    └── TestData.java                           # Known Random User response and expected report
```

**Dependency rule:** `infrastructure` depends on `architecture`, never the other way round. The `architecture` package only imports standard Java classes. The `HttpClient` code lives only in `HttpUserLoader`, and the use case receives plain Java objects.

**Flow:** `HttpUserLoader` (GET + status check) → `GsonUserDeserializer` (JSON → DTOs) → `GenerateUserReportUseCase` (DTOs → `UserReport`) → `GsonUserSerializer` (report → file).

**Transformation** (`GenerateUserReportUseCase`):

- **Selects** the name, email, gender, age and nationality of each user, joining the first and last name into `fullName`.
- **Discards** null or incomplete records (missing gender, email, nationality, first name, last name or age).
- **Summarises** the valid users: number received, valid and discarded, average age (rounded to 2 decimals), and count by gender and by nationality (sorted alphabetically).

**Error handling.** Only standard Java exceptions are used; there are no custom exception classes. `ErrorReporter` catches each exception and shows a different message, which keeps `Main` clean:

| Situation | Exception | Console message |
|---|---|---|
| Status code is not 2xx (checked **before** deserializing) | `IllegalStateException` | `HTTP error: ...` |
| Connection refused, unknown host or timeout | `UncheckedIOException` | `Connection failure or timeout: ...` |
| Body is not valid JSON or has no `results` array | `IllegalArgumentException` (wraps Gson's `JsonParseException`) | `Invalid JSON response: ...` |
| The output file cannot be written | `IOException` | `Could not write the output file: ...` |

## 5. Service URL and contract

- **Service:** Random User API
- **Request:** `GET https://randomuser.me/api/?results=20&seed=kata3&inc=gender,name,email,dob,nat`
  - `results=20`: number of users.
  - `seed=kata3`: always returns the same users, so the result can be repeated.
  - `inc=...`: includes only the fields that the client uses.
- **Success:** `200 OK` with the body `{"results": [...], "info": {...}}`.
- **Errors:** an unknown path returns `404 Not Found`. `format=csv` returns `200` with a body that is not JSON.
- **Execution command:** `mvn exec:java` (default URL) or `mvn exec:java -Dexec.args="<url> <output-file>"`.

Fields consumed by the client (`UserDto`):

| JSON field | Type | Used for |
|---|---|---|
| `gender` | string | `gender`, count by gender |
| `name.first`, `name.last` | string | `fullName` |
| `email` | string | `email` |
| `dob.age` | integer | `age`, average age |
| `nat` | string | `nationality`, count by nationality |

### Example input

Real response of `GET https://randomuser.me/api/?results=3&seed=kata3&inc=gender,name,email,dob,nat`:

```json
{
  "results": [
    {"gender": "male", "name": {"title": "Mr", "first": "Ernesto", "last": "Figueroa"},
     "email": "ernesto.figueroa@example.com", "dob": {"date": "1945-10-10T05:24:07.484Z", "age": 81}, "nat": "MX"},
    {"gender": "male", "name": {"title": "Mr", "first": "Vlade", "last": "Glavaš"},
     "email": "vlade.glavas@example.com", "dob": {"date": "1948-10-01T00:24:31.457Z", "age": 78}, "nat": "RS"},
    {"gender": "female", "name": {"title": "Mrs", "first": "Josephine", "last": "Ray"},
     "email": "josephine.ray@example.com", "dob": {"date": "1959-07-15T19:42:14.275Z", "age": 67}, "nat": "US"}
  ],
  "info": {"seed": "kata3", "results": 3, "page": 1, "version": "1.4"}
}
```

### Generated output for that input

```json
{
  "totalReceived": 3,
  "validUsers": 3,
  "discardedUsers": 0,
  "averageAge": 75.33,
  "countByGender": {"female": 1, "male": 2},
  "countByNationality": {"MX": 1, "RS": 1, "US": 1},
  "users": [
    {"fullName": "Ernesto Figueroa", "email": "ernesto.figueroa@example.com", "gender": "male", "age": 81, "nationality": "MX"},
    {"fullName": "Vlade Glavaš", "email": "vlade.glavas@example.com", "gender": "male", "age": 78, "nationality": "RS"},
    {"fullName": "Josephine Ray", "email": "josephine.ray@example.com", "gender": "female", "age": 67, "nationality": "US"}
  ]
}
```

The real file is pretty-printed, with one field per line.

## 6. Reproducing the checks

These are the real outputs of the commands on the final version (`master`), run on 2026-12-08.

> On Windows PowerShell, keep the arguments between quotes as shown, because `&` is a special character.

### Automated tests

```bash
mvn clean package      # or: mvn test
```

### Normal run with a known response

```bash
mvn exec:java -Dexec.args="https://randomuser.me/api/?results=3&seed=kata3&inc=gender,name,email,dob,nat users_report.json"
# Report written to <absolute path>/users_report.json
```

Compare `users_report.json` with the expected output in [section 5](#generated-output-for-that-input).

With the default URL (`mvn exec:java`, 20 users), the summary at the start of the file is:

```json
"totalReceived": 20, "validUsers": 20, "discardedUsers": 0, "averageAge": 59.1,
"countByGender": {"female": 10, "male": 10},
"countByNationality": {"AU": 1, "BR": 1, "CH": 3, "DE": 1, "FI": 1, "FR": 1, "GB": 2, "IE": 1,
                       "IN": 1, "IR": 2, "MX": 2, "NO": 1, "NZ": 1, "RS": 1, "US": 1}
```

### HTTP error (wrong path)

```bash
mvn exec:java -Dexec.args="https://randomuser.me/apii/"
# HTTP error: HTTP 404 received from https://randomuser.me/apii/
```

### Invalid JSON response (the service answers 200 with CSV)

```bash
mvn exec:java -Dexec.args="https://randomuser.me/api/?results=2&format=csv"
# Invalid JSON response: The response is not valid Random User JSON: java.lang.IllegalStateException:
# Expected BEGIN_OBJECT but was STRING at line 1 column 1 path $
```

### Connection failure (no server on that port)

```bash
mvn exec:java -Dexec.args="http://localhost:9/api/"
# Connection failure or timeout: Could not get a response from http://localhost:9/api/
# (java.net.ConnectException: Connection refused)
```

### Timeout (non-routable address, the 10-second timeout expires)

```bash
mvn exec:java -Dexec.args="http://10.255.255.1/api/"
# Connection failure or timeout: Could not get a response from http://10.255.255.1/api/
# (java.net.http.HttpConnectTimeoutException: HTTP connect timed out)
```

The automated tests also reproduce the same cases with **controlled data** and without Internet (see [section 9](#9-verification)).

## 7. Explanatory video

Video: **https://www.youtube.com/watch?v=yGgYAyaAsGg**

## 8. Kata repetitions

The kata was repeated in three branches, `develop1`, `develop2` and `develop3`, with one commit per record, interface or class, so the process can be followed in the history. Each branch started with a first approach that read NBA players from a local CSV file. After the requirements were reviewed, each branch was rebuilt as the HttpClient + Random User API client documented here, with the same service, flow, transformation and Gson output in all of them.

| Repetition | Branch | How it was built / small variation |
|---|---|---|
| 1 | `develop1` | First HTTP version. The adapters were first placed directly in `infrastructure` and later moved to `infrastructure.adapters`. This branch also includes a later simplification commit for `Main`, `ErrorReporter` and `HttpUserLoader`. |
| 2 | `develop2` | Rebuilt with the adapters in `infrastructure.adapters` from the start. Same classes and behaviour as `develop1`. |
| 3 | `develop3` | Rebuilt again with the same structure as `develop2`. |
| Final | `master` | Final, evaluable version: merge of `develop3`. |

No functional variation was introduced between the repetitions: they all use the same filter, fields and summary.

## 9. Verification

**Automated tests** (`mvn test`). All **11 tests pass** on `master`:

```
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.katas.architecture.domain.GenerateUserReportUseCaseTest
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.katas.infrastructure.adapters.HttpUserLoaderTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.katas.infrastructure.adapters.JsonTransformationTest
```

- `GenerateUserReportUseCaseTest` (4 tests) checks the transformation **without HTTP**. It covers a known input compared with the complete expected `UserReport`, discarded incomplete and null records, empty input, and null input.
- `JsonTransformationTest` (1 test) deserializes a known Random User response, transforms it, serializes it and compares the generated JSON with the expected JSON.
- `HttpUserLoaderTest` (6 tests) starts a local `com.sun.net.httpserver.HttpServer` on a random free port. It checks a `200` response with valid data, a `500` and a `404` reported as HTTP errors, malformed JSON reported as invalid JSON, a slow server reported as a **timeout**, and a closed port reported as a **connection failure**.

**Manual verification:** the client was run against the real service with the commands in section 6. The generated `users_report.json` matched the expected output, and each error case printed its own message.
