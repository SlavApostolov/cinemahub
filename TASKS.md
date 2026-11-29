# CinemaHub – Roadmap (learn-by-doing)

Team: **Slav** (first half) and **Aram** (second half).
Final deadline: **16.01.2027**. Our target for sending the link: **12.01.2027**.

## How we work
1. Do a task **yourself** (Google, Baeldung, docs, videos are all fine).
2. One branch per task, made from `dev`. Commit and push.
3. Ask for a review ("review task A3"), fix the gaps.
4. Open a Pull Request into `dev`. The **other person reads it** (so both understand all the code), then merge.
5. Tick the box when merged.

## The split

|                 | Slav – Half 1: foundation + catalog | Aram – Half 2: booking + delivery                       |
| --------------- | ----------------------------------- | ------------------------------------------------------- |
| When            | now → **21 Dec**                    | **22 Dec → 10 Jan**                                     |
| Entities        | Genre, Movie, Customer, Review      | Hall, Seat, Screening, Booking                          |
| Relations       | Many-to-Many, Many-to-One           | Many-to-One                                             |
| Custom `@Query` | top-rated movies                    | free seats of a screening                               |
| Cross-cutting   | validation, global error handler    | Swagger/OpenAPI                                         |
| Tests           | unit tests (Movie, Review)          | unit tests (Booking) + **concurrency integration test** |
| Delivery        | setup and configuration (done)      | README, ER diagram, sample data, final check            |
| Rough effort    | ~35 hours                           | ~35 hours                                               |

The effort numbers are estimates. Half 1 has more tasks, Half 2 has the harder ones.

---

## Done already
- [x] **0.1** Project skeleton (Spring Initializr), Java 24
- [x] **0.3** PostgreSQL connection through `DB_PASSWORD`
- [x] **0.4** H2 test profile

---

# HALF 1 – Slav

### Milestone 1 – Data model (by 6 Dec)
- [x] **A1** `Genre` entity + `GenreRepository` + `GenreRepositoryTest` *(in progress)*
  - Why: first table; the pattern every other entity repeats.
  - Done when: both tests pass. The test file lives under `src/test/java`.
- [ ] **A2** `Movie` entity (title, description, durationMin, releaseYear) + repository
  - Why: the centre of the system; screenings and reviews point to it.
- [ ] **A3** Many-to-Many Movie <-> Genre
  - Why: required by the assignment.
  - Learn: `@ManyToMany`, `@JoinTable`, owning side, why `Set`.
  - Done when: a test saves a movie with 2 genres.
- [ ] **A4** `Customer` entity (name, email unique) + repository
  - Why: reviews and (later) bookings belong to a customer.

### Milestone 2 – REST API (by 13 Dec)
- [ ] **A5** Genre CRUD: DTOs (`record`), mapper, service, controller
  - Why: the layer separation is graded; learn it on the smallest entity.
  - Done when: GET all, GET one, POST, PUT, DELETE work from Postman/curl.
- [ ] **A6** `GlobalExceptionHandler` (`@RestControllerAdvice`): 404, 400, 409, 500 with one JSON error format; add `@Valid` rules to Genre
  - Why: required; done early so every later endpoint (and Aram's) reuses it.
- [ ] **A7** Movie CRUD (request carries `genreIds`, response shows genre names) + validation
  - Why: shows how relations look through DTOs.
- [ ] **A8** Customer CRUD + validation (`@NotBlank`, `@Email`)
  - Why: Aram needs customers to create bookings.

### Milestone 3 – Features and tests (by 21 Dec)
- [ ] **A9** `Review` (stars 1–5, text) Many-to-One -> Movie and Customer; add/list reviews of a movie
  - Why: a second Many-to-One and real functionality.
- [ ] **A10** Custom `@Query`: top-rated movies (average stars, min N reviews)
  - Why: required custom query. Learn: JPQL, `AVG`, `GROUP BY`, `HAVING`.
- [ ] **A11** Unit tests (JUnit 5 + Mockito) for Movie and Review services
  - Why: required automated tests; proves your half works.
- [ ] **A12** **Handover** (checklist below)

## Handover checklist (21 Dec)
- [ ] All A tasks merged into `dev`, then `dev` merged into `main`
- [ ] Fresh clone: `./mvnw test` ends in BUILD SUCCESS
- [ ] App starts on PostgreSQL and all your endpoints work
- [ ] README: how to run it and a list of your endpoints
- [ ] 1-hour call: Slav explains the layers, error handling and tests to Aram

---

# HALF 2 – Aram

**Before 22 Dec (anytime):** install JDK 24+ and PostgreSQL, create database `cinemahub`,
clone the repo, run `./mvnw test`, set the `DB_PASSWORD` environment variable.
Review Slav's Pull Requests – that is how you learn the patterns you will reuse.
B1 and B2 depend on nothing, so they can be done early.

### Milestone 4 – Halls and screenings (by 27 Dec)
- [ ] **B1** `Hall` entity (name, rows, seatsPerRow) + repository
- [ ] **B2** `Seat` entity (rowNo, seatNo) Many-to-One -> Hall; unique (hall, row, seat)
- [ ] **B3** Hall CRUD; creating a hall also generates its seats
- [ ] **B4** `Screening` entity (startTime, price) -> Movie and Hall; CRUD with checks that both exist

### Milestone 5 – Booking: the business process (by 3 Jan)
- [ ] **B5** `Booking` (status CONFIRMED/CANCELLED, createdAt) -> Screening, Seat, Customer; the database must refuse two active bookings for one seat
- [ ] **B6** `BookingService.book(...)` with `@Transactional`: reject past screenings, reject a seat from another hall, reject a taken seat (HTTP 409)
- [ ] **B7** Cancel a booking so the seat can be booked again
  - Watch out: a plain unique (screening, seat) constraint also blocks rebooking a cancelled seat.
    Decide how to solve it (delete the row, or a different constraint) and be ready to explain.
- [ ] **B8** Custom `@Query`: free seats of a screening

### Milestone 6 – Quality and delivery (by 10 Jan)
- [ ] **B9** Unit tests for `BookingService`
- [ ] **B10** **Integration test**: several threads book the same seat -> exactly one succeeds
- [ ] **B11** Swagger/OpenAPI (springdoc) for all controllers
- [ ] **B12** README (business logic explained), ER diagram in `docs/`, `data.sql` sample data

---

## Together (11–12 Jan)
- [ ] Fresh clone: tests pass, app runs, Swagger opens
- [ ] `dev` merged into `main`
- [ ] Each explains the **other half** to the other (the teacher may ask either of us)
- [ ] Send the repo link and faculty numbers
- 13–16 Jan: buffer for fixes
