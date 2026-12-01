# Tournament models

`Member` and `Tournament` are JPA entities. PostgreSQL generates their IDs
when they are saved; `tournament_members` stores their registrations.

The member service delegates saving, retrieval, and searches to a JPA
repository. Name searches match part of a name without regard to case;
membership type searches are case-insensitive, and phone number searches
require an exact match. Tournament start date searches use the registrations
in the database schema.

The application entry point is `Qap4Application`. Configure the database as
described below, then start it with:

```sh
mvn spring-boot:run
```

| Method | Route | Purpose |
| --- | --- | --- |
| POST | `/members` | Create a member using a JSON request body |
| GET | `/members` | List members |
| GET | `/members/{id}` | Retrieve a member |
| GET | `/members/search/name?name=Alex` | Search by name |
| GET | `/members/search/type?type=ANNUAL` | Search by membership type |
| GET | `/members/search/phone?phone=555-1234` | Search by phone number |
| GET | `/members/search/tournament-date?date=2026-07-29` | Search by tournament start date |
| POST | `/tournaments` | Create a tournament using a JSON request body |
| GET | `/tournaments` | List tournaments |
| GET | `/tournaments/{id}` | Retrieve a tournament |
| GET | `/tournaments/search/date?date=2026-07-29` | Search by start date |
| GET | `/tournaments/search/location?location=St%20Johns` | Search by location, ignoring case |
| POST | `/tournaments/{tournamentId}/members/{memberId}` | Register a member for a tournament |

Tournament location searches match part of a location. Registration returns
404 if the tournament or member does not exist and 409 if the member is already
registered.

## Running with Docker

Install Docker Desktop and start it. From the project directory, run:

```sh
docker compose up --build
```

Compose builds the API with Java 25 and starts PostgreSQL. The database is
initialized from `schema.sql` on its first start. Once the API starts, visit
`http://localhost:8080/members` or use the Postman endpoints above. Stop the
containers with `Ctrl+C`, then run `docker compose down`.

The database data remains in a Docker volume across restarts. The schema script
runs only when that volume is first created. For the Docker screenshot, run
`docker compose ps` in another terminal while the containers are running.

The Docker database uses passwordless trust authentication for local development
only. Its port is not published to the host. Do not use this configuration for
RDS or production.

## AWS RDS and deployment

- **RDS connection:** TODO - describe the database and how the API connects.
- **Database initialization:** TODO - describe how `schema.sql` was applied.
- **Deployment issues:** TODO - describe any connection or deployment problems
  and how they were handled, or state what is still unfinished.
- **Deployment screenshots:** TODO - add or link screenshots of the steps taken.

Use environment variables for database credentials; do not put passwords in the
README or commit them to the repository.

## Database schema

`src/main/resources/schema.sql` defines a PostgreSQL schema for members,
tournaments, and their many-to-many registrations. Apply it once to an empty
database with:

```sh
psql -d your_database -v ON_ERROR_STOP=1 -f src/main/resources/schema.sql
```

Set `DB_PASSWORD` to your PostgreSQL password before starting the application.
See `application.properties` for the default URL and username; set `DB_URL`
and `DB_USERNAME` to override those defaults,
including when using RDS. Do not commit credentials.

Member and tournament fields other than IDs are nullable; the schema
does not validate membership types, dates, or amounts.
Registrations require existing members and tournaments and cannot be duplicated.
Remove their registrations before deleting a member or tournament.

To run the service and controller tests:

```sh
mvn test
```
