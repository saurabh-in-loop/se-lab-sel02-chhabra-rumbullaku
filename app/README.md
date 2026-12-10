# App — Lab 4 scaffold

A small Spring Boot application to build your REST API on. It contains one **example resource, `/notes`** — not part of the hotel booking domain. It shows the pattern; you add your own resources next to it in Lab 4.

---

## You need

- **JDK 21 or newer.** Check with `java -version`.
- Nothing else: Maven comes with the project (`mvnw`, the *Maven wrapper*).

## Start the app

In a terminal (also Git Bash on Windows), inside the folder `app`:

```bash
./mvnw spring-boot:run
```

The first start downloads all libraries — this takes a few minutes and needs internet. When you see `Started Application`, it runs.

Open the **API page** in your browser:

**http://localhost:8080/swagger-ui.html**

Try it: open `POST /notes` → *Try it out* → send `{ "text": "Hello" }`. Then `GET /notes/{id}` with the id you got back.

Stop the app with `Ctrl+C`.

## Run the tests

```bash
./mvnw test
```

**One test fails on purpose:** `rejectsNoteWithBlankText`. Finding out why is the first task in Lab 4. Leave it until then — and when you fix it, fix the code, not the test.

---

## How the code is organised

Everything is in `src/main/java/de/haw/hamburg/sel/app/`, in layers. Each layer has one job:

| Package | Example class | Its job |
|---|---|---|
| `controller` | `NoteController` | **HTTP only:** URIs, methods, status codes. Translates between requests and the service. |
| `dto` | `CreateNoteRequest`, `NoteResponse` | **The API contract:** what a client sends and receives. Checks the input format (e.g. "text must not be blank"). |
| `service` | `NoteService` | **The use cases:** coordinates domain and repository. Holds no business rules itself. |
| `domain` | `Note` | **The business rules:** e.g. a note's text may not be longer than 500 characters. |
| `repository` | `NoteRepository` | **Storage:** keeps notes in memory — no database. Data is gone when the app stops. |

A request travels like this:

```
client → NoteController → NoteService → Note (rules) → NoteRepository
       ← NoteResponse   ←
```

**Where do rules belong?** In the domain. The service decides *what happens* in a use case; the domain decides *what is allowed*. If a business rule ends up in the controller or the service, your domain model is just a container for data — exactly the problem you found in the reference app in Lab 2.

## Adding your own resource

For each of your resources, add one class per layer, following the notes example: e.g. `controller/BookingController`, `dto/CreateBookingRequest`, `service/BookingService`, `domain/Booking`, `repository/BookingRepository`. Your domain classes come from your class diagram (Labs 2 and 3).

You may organise your code differently — then write down why, in an ADR in `docs/adr/`.

## Tests

There are two kinds, in `src/test/java/de/haw/hamburg/sel/app/`:

| Test | Kind | What it checks |
|---|---|---|
| `domain/NoteTest` | **Unit test** — plain Java, no Spring, fast | A domain rule on its own |
| `controller/NoteControllerTest` | **API test** — starts the app, sends HTTP requests | Status codes and responses, as a client sees them |

Your test cases from `docs/test/test-cases.md` become tests like these — mostly API tests, plus unit tests for your domain rules.

---

## When something goes wrong

| Problem | Solution |
|---|---|
| `permission denied: ./mvnw` | Run `chmod +x mvnw` once. |
| `release version 21 not supported` or `invalid target release` | Your JDK is older than 21. Install JDK 21 or newer, open a new terminal, check `java -version`. |
| `JAVA_HOME is not set` | Install a JDK (not only a JRE), then open a new terminal. |
| `Port 8080 was already in use` | Another app runs on port 8080 — stop it, or start with `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` and open `localhost:8081`. |
| Windows Command Prompt instead of Git Bash | Use `mvnw.cmd` instead of `./mvnw`. |
| Still stuck | Bring the exact error message to the lab — or write to me before. |
