# Seat Locking Service

Backend service for a movie booking platform that provides seat locking with concurrency handling using Redis and PostgreSQL.

## Feature Overview

- Seat locking using Redis with TTL (~60 seconds).
- Seat confirmation and persistence using PostgreSQL.
- Protection against race conditions using:
  - Redis `SETNX` (atomic locking).
  - Database unique constraint on `(showId, seatNumber)`.
- Prevents locking of already booked seats.
- Ability to initialize seats for a show and get a summary (booked vs available).

## Tech Stack

- Java 17
- Spring Boot 3
- PostgreSQL
- Redis
- Docker & Docker Compose
- Maven

## Running with Docker

From the project root:

```bash
mvn clean package -DskipTests
docker compose up --build
```

This will start:

- `postgres` on port `5432`
- `redis` on port `6379`
- `app` (Spring Boot) on port `8080`

## Accessing the Database

PostgreSQL runs inside Docker with:

- **DB name**: `seatdb`
- **User**: `postgres`
- **Password**: `postgres`

From the project root, open a `psql` shell inside the container:

```bash
docker compose exec postgres psql -U postgres -d seatdb
```

Common commands:

- List tables:

  ```sql
  \dt
  ```

- Inspect the `seat` table:

  ```sql
  \d seat
  ```

- See all seats:

  ```sql
  SELECT * FROM seat;
  ```

- Seats for a particular show:

  ```sql
  SELECT * FROM seat WHERE show_id = 1 ORDER BY seat_number;
  ```

- Summary counts (similar to `/summary` API):

  ```sql
  SELECT
    show_id,
    COUNT(*) AS total_seats,
    SUM(CASE WHEN status = 'BOOKED' THEN 1 ELSE 0 END) AS booked_seats,
    SUM(CASE WHEN status = 'BOOKED' THEN 0 ELSE 1 END) AS available_seats
  FROM seat
  WHERE show_id = 1
  GROUP BY show_id;
  ```

Exit `psql` with:

```sql
\q
```

## Core APIs

Base URL: `http://localhost:8080/api/seats`

- **Lock a seat**

  ```http
  POST /api/seats/{showId}/lock?seatNumber={seatNumber}&userId={userId}
  ```

  Example:

  ```bash
  curl -X POST "http://localhost:8080/api/seats/1/lock?seatNumber=S1&userId=U1"
  ```

- **Confirm (book) a seat**

  ```http
  POST /api/seats/{showId}/confirm?seatNumber={seatNumber}
  ```

  Example:

  ```bash
  curl -X POST "http://localhost:8080/api/seats/1/confirm?seatNumber=S1"
  ```

- **Initialize seats for a show**

  Creates `S1`..`S{totalSeats}` as `AVAILABLE` for a given show; replaces any existing seats for that show.

  ```http
  POST /api/seats/{showId}/setup?totalSeats={totalSeats}
  ```

  Example:

  ```bash
  curl -X POST "http://localhost:8080/api/seats/1/setup?totalSeats=10"
  ```

- **Get seat summary for a show**

  Returns total, booked, and available counts.

  ```http
  GET /api/seats/{showId}/summary
  ```

  Example:

  ```bash
  curl "http://localhost:8080/api/seats/1/summary"
  ```

  Example response:

  ```json
  {
    "showId": 1,
    "totalSeats": 10,
    "bookedSeats": 3,
    "availableSeats": 7
  }
  ```

## Concurrency Strategy

- Redis atomic `setIfAbsent` with TTL to acquire locks.
- Lock key format: `seat_lock:{showId}:{seatNumber}`.
- On confirmation:
  - Seat is marked `BOOKED` in PostgreSQL.
  - Redis lock key is deleted.
- Attempts to lock an already booked seat result in an error.

## Tests

- Service tests for:
  - Locking logic (success, already locked, already booked).
  - Confirm logic (success, already booked, auto-create when not found).
  - Seat initialization and summary.
- Exception tests for `SeatException`.

## Postman Collection

For quick manual testing with Postman, a ready-to-use collection is included:

- File: `SeatLockingService.postman_collection.json` (in the project root).

To use it:

1. Open Postman.
2. Click **Import**.
3. Select `SeatLockingService.postman_collection.json` from this repository.
4. Run the requests in order:
   - `Setup seats for show 1 (10 seats)`
   - `Lock seat S1 (show 1, user U1)`
   - `Confirm seat S1 (show 1)`
   - `Summary for show 1`
