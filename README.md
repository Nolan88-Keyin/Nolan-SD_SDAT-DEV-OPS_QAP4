# Golf Club Membership and Tournament API

`Member` and `Tournament` are JPA entities. PostgreSQL generates their IDs
when they are saved; `tournament_members` stores their registrations.

## API endpoints and how to use them

Use `http://localhost:8080` as the base URL when running locally. Send requests
in Postman; GET requests can also be opened in a browser. Dates use the
`YYYY-MM-DD` format.

### Members

| Method | Route | Purpose | Postman screenshot |
| --- | --- | --- | --- |
| POST | `/members` | Create a member using a JSON request body | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.58.28%E2%80%AFPM.png) |
| GET | `/members` | List members | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.58.48%E2%80%AFPM.png) |
| GET | `/members/{id}` | Retrieve a member | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.58.59%E2%80%AFPM.png) |
| GET | `/members/search/name?name=Alex` | Search by partial name, ignoring case | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.59.17%E2%80%AFPM.png) |
| GET | `/members/search/type?type=ANNUAL` | Search by membership type, ignoring case | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.59.27%E2%80%AFPM.png) |
| GET | `/members/search/phone?phone=555-1234` | Search by exact phone number | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.59.38%E2%80%AFPM.png) |
| GET | `/members/search/tournament-date?date=2026-07-29` | Search members registered for a tournament starting on that date | [View](docs/endpoints/Screenshot%202026-11-29%20at%209.59.51%E2%80%AFPM.png) |

### Tournaments

| Method | Route | Purpose | Postman screenshot |
| --- | --- | --- | --- |
| POST | `/tournaments` | Create a tournament using a JSON request body | [View](docs/endpoints/Screenshot%202026-11-29%20at%2010.00.12%E2%80%AFPM.png) |
| GET | `/tournaments` | List tournaments | [View](docs/endpoints/Screenshot%202026-11-29%20at%2010.00.26%E2%80%AFPM.png) |
| GET | `/tournaments/{id}` | Retrieve a tournament | [View](docs/endpoints/Screenshot%202026-11-29%20at%2010.00.39%E2%80%AFPM.png) |
| GET | `/tournaments/search/date?date=2026-07-29` | Search by start date | [View](docs/endpoints/Screenshot%202026-11-29%20at%2010.00.49%E2%80%AFPM.png) |
| GET | `/tournaments/search/location?location=St%20Johns` | Search by partial location, ignoring case | [View](docs/endpoints/Screenshot%202026-11-29%20at%2010.00.59%E2%80%AFPM.png) |

### Members to tournaments

| Method | Route | Purpose | Postman screenshot |
| --- | --- | --- | --- |
| POST | `/tournaments/{tournamentId}/members/{memberId}` | Register a member for a tournament | [Example 1](docs/endpoints/Screenshot%202026-11-29%20at%209.57.18%E2%80%AFPM.png), [Example 2](docs/endpoints/Screenshot%202026-11-29%20at%2010.02.29%E2%80%AFPM.png) |

Registration returns 404 if the tournament or member does not exist and 409
if the member is already registered.

## How to run the project in Docker

Install Docker Desktop and start it. From the project directory, run:

```sh
docker compose up --build
```

`compose.yaml` builds the API with Java 25 and starts PostgreSQL. The database is
initialized from `schema.sql` on initial runtime. Once the API starts, use the
Postman endpoints above.

The database data remains in a Docker volume across restarts. The schema script
runs only when that volume is first created.

[View Docker Desktop and a successful GET /members request](docs/docker/Screenshot%202026-11-30%20at%209.49.41%E2%80%AFPM.png).

The Docker database uses passwordless trust authentication for local development
only.

## How the API connects to RDS

Assuming RDS has an inbound rule for traffic from your address and you have the
correct SSL certificate, the API can connect to RDS by setting the following
environment variables in your shell:

In the AWS RDS console, select the database and copy its endpoint and port from
the **Connectivity & security** tab. Find the master username on the
**Configuration** tab. If the password is unknown, select **Modify** and set a
new master password; existing applications using the old password will need to
be updated.

Replace the placeholders:

```sh
export DB_URL="jdbc:postgresql://your-rds-endpoint:your-database-port/your_database?sslmode=verify-full&sslrootcert=/path/to/global-bundle.pem"
export DB_USERNAME="your-database-username"
export DB_PASSWORD="your-database-password"
```

Then run the API with:

```sh
mvn spring-boot:run
```

## How I connected to RDS

First, I created an RDS instance with PostgreSQL as the database engine.
I configured the security group to allow inbound traffic from my IP address on
the default PostgreSQL port (5432).

I connected to the RDS PostgreSQL database from my terminal using `psql` and the
database endpoint. Once connected, I ran the local `schema.sql` file to create
the tables in RDS.

I tested the connection first by running the API locally, using Postman to send
requests to the endpoints, and verifying that the data was being stored in RDS.
Once I confirmed the API worked locally, I deployed it to AWS Elastic Beanstalk.

[RDS database status](docs/aws/Screenshot%202026-12-01%20at%204.53.22%E2%80%AFPM.png) |
[RDS endpoint, security groups, and public accessibility](docs/aws/Screenshot%202026-12-01%20at%203.05.17%E2%80%AFPM.png)

## How I deployed the API to AWS Elastic Beanstalk

Using the AWS console, I created a new Elastic Beanstalk application and
environment. For the environment, I selected a web server environment and chose
the Java platform: Corretto 25 running on 64-bit Amazon Linux 2023/4.14.4.

I used the same security group as the RDS instance to allow the API to connect
to the database. I set the environment variables for the database connection
(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) in the Elastic Beanstalk configuration.
I created a Procfile with the following command to run the JAR file:

```text
web: java -jar NolanBQAP4-1.0-SNAPSHOT.jar
```

This declares the web process and runs the JAR file. I then packaged the
Procfile, JAR file, and RDS certificate into a ZIP file and uploaded it to the
Elastic Beanstalk environment.

After the deployment was complete, I tested the API endpoints using Postman to
ensure that they were working correctly and that data was being stored in RDS.

[Elastic Beanstalk environment overview, deployment, and health](docs/aws/Screenshot%202026-12-01%20at%203.01.33%E2%80%AFPM.png)

## RDS and deployment issues

Connecting to RDS was straightforward, as was running my local `schema.sql`
file against the database.

Elastic Beanstalk was the biggest challenge. I had trouble deploying the ZIP
package for a while, and the logs repeatedly reported that the JAR and Procfile
could not be found. I resolved this by zipping the files in the terminal and
deploying the new package successfully. I think that zipping through Finder
placed the files in a nested subdirectory, so Elastic Beanstalk couldn't find
them at the ZIP's root.

After deployment, I used the environment domain in Postman to send two POST
requests and one GET request, but received 502 responses. The access logs
showed that the requests reached the Elastic Beanstalk proxy. An RDS inbound
rule had been added to the wrong security group, and the application logs
also showed a database password authentication failure.

After fixing the configuration, Postman successfully performed API requests.
The access logs showed successful `GET /members` requests with 200 responses:

```text
/var/log/nginx/access.log
143.105.205.88 - - [01/Dec/2026:18:28:56 +0000] "GET /members HTTP/1.1" 200 219 "-" "PostmanRuntime/2.17.1" "-"
143.105.205.88 - - [01/Dec/2026:18:33:07 +0000] "GET /members HTTP/1.1" 200 219 "-" "PostmanRuntime/2.17.1" "-"
143.105.205.88 - - [01/Dec/2026:18:39:22 +0000] "GET /members HTTP/1.1" 200 219 "-" "PostmanRuntime/2.17.1" "-"
```

## Post-assignment reflection

Overall, I am very confident in my use of Docker and in building a Spring Boot
API. I understand how I would build a similar API. Docker is a simple and great
tool for local development, and I feel I understand it well.

The cloud development portion of the assignment was great practice in deploying
an application. RDS was an easy service to use. I only encountered a few issues
that I resolved quickly. Elastic Beanstalk was more challenging. Uploading my
zipped package repeatedly resulted in build errors because the Procfile and JAR
were not found. I felt confident in my knowledge of Elastic Beanstalk going into
this, but encountered small issues like the previous example a few times. I
resolved them through practice.

I apologize for the tardiness of my submission. I lost a five-year relationship
around the middle of the midterm sprint, which has put me in a poor mental
state. I managed my time poorly with this assignment.

I'm confident in my understanding of this assignment's materials and that the
final sprint project will reflect my understanding of the material and better
time management.
