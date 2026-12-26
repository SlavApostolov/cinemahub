# CinemaHub

REST API for a cinema, built with Spring Boot as a university project by Slav and Aram.

## Requirements
- JDK 24 or newer
- PostgreSQL 15 or newer

Maven does not need to be installed: the project includes the Maven wrapper.

## How to run

1. Create an empty PostgreSQL database:

   ```sql
   CREATE DATABASE cinemahub;
   ```

2. Set the password of your `postgres` user in the `DB_PASSWORD` environment variable.
   Never write the password into a file in the repository.

   PowerShell:

   ```powershell
   $env:DB_PASSWORD = "your-password"
   ```

   Git Bash:

   ```bash
   export DB_PASSWORD="your-password"
   ```

3. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

The API is then available at `http://localhost:8080`. Hibernate creates the tables on first start.

## Tests

```bash
./mvnw test
```

Tests use an in-memory H2 database, so they need neither PostgreSQL nor a password.

## Endpoints

### Genres

| Method | URL | Description |
|---|---|---|
| GET | `/api/genres` | List all genres |
| GET | `/api/genres/{id}` | Get one genre |
| POST | `/api/genres` | Create a genre |
| PUT | `/api/genres/{id}` | Update a genre |
| DELETE | `/api/genres/{id}` | Delete a genre |

Body: `{"name": "Drama"}`

### Movies

| Method | URL | Description |
|---|---|---|
| GET | `/api/movies` | List all movies |
| GET | `/api/movies/{id}` | Get one movie |
| POST | `/api/movies` | Create a movie |
| PUT | `/api/movies/{id}` | Update a movie |
| DELETE | `/api/movies/{id}` | Delete a movie |
| GET | `/api/movies/top-rated?minReviews=1&limit=10` | Movies ordered by average stars |

Body:

```json
{"title": "Heat", "description": "Crime drama", "durationMin": 170, "releaseYear": 1995, "genreIds": [1]}
```

### Customers

| Method | URL | Description |
|---|---|---|
| GET | `/api/customers` | List all customers |
| GET | `/api/customers/{id}` | Get one customer |
| POST | `/api/customers` | Create a customer |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |

Body: `{"name": "Maria", "email": "maria@example.com"}`

### Reviews

| Method | URL | Description |
|---|---|---|
| GET | `/api/movies/{movieId}/reviews` | Reviews of a movie, newest first |
| POST | `/api/movies/{movieId}/reviews` | Add a review |
| DELETE | `/api/reviews/{id}` | Delete a review |

Body: `{"customerId": 1, "stars": 5, "text": "Great"}`

A customer can review a movie only once.

## Errors

All errors use the same format:

```json
{"status": 404, "error": "Not Found", "message": "Genre with id 7 was not found"}
```

| Status | When |
|---|---|
| 400 | Invalid data, parameter or JSON |
| 404 | The record or URL does not exist |
| 409 | Duplicate value, or the record is still used by another record |
| 500 | Unexpected server error |

## Project structure

Code is in `src/main/java/com/cinemahub`:

| Package | Role |
|---|---|
| `controller` | Receives HTTP requests |
| `service` | Business logic and transactions |
| `repository` | Database access |
| `entity` | Database tables |
| `dto` | Request and response bodies |
| `mapper` | Converts between entities and DTOs |
| `exception` | Error handling |
