# Credit Card Application Management

A Java Spring Boot REST API for managing credit card applications, from initial submission through verification and approval. The project demonstrates database persistence, transaction management, pagination, request validation, API logging, and third-party API integration.

## Technology Stack

- Java 21
- Spring Boot 4.2.1
- Spring MVC, Spring Data JPA and Hibernate
- Microsoft SQL Server
- Maven Wrapper
- Postman
- World Bank Country API

## Prerequisites

- JDK 21
- Microsoft SQL Server with TCP/IP enabled on port 1433
- SQL Server Management Studio (SSMS) or another SQL client
- Postman
- Internet access for Maven dependencies and the World Bank API

Maven is provided through the Maven Wrapper; a separate Maven installation is not required.

## Getting Started

### 1. Clone the repository

```powershell
git clone https://github.com/karychengky/credit-card-application-management.git
cd credit-card-application-management
```

### 2. Set up SQL Server

1. Ensure SQL Server is running, TCP/IP is enabled, and SQL Server and Windows Authentication mode (Mixed Mode) is enabled.
2. Connect to SQL Server using an administrator account in SSMS.
3. Open and execute [database/setup.sql](database/setup.sql). This creates the `TESTDB` database and the `dbo.credit_card_applications` table if they do not exist. An empty table is populated with 25 fictional applications for pagination testing.
4. Under **Security > Logins**, create a SQL Server authentication login with your preferred username and a strong, unique password. Configure these credentials using the `project_user` and `project_password` environment variables.
5. In the login's **User Mapping** page, map it to `TESTDB` and grant the `db_datareader` and `db_datawriter` database roles. If the login already exists, verify its mapping and permissions instead.

The application uses the following local database configuration:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=TESTDB;encrypt=true;trustServerCertificate=true
spring.datasource.username=${project_user}
spring.datasource.password=${project_password}
spring.jpa.hibernate.ddl-auto=none
```

Adjust the host or port if your SQL Server instance uses a different address. Trusting the server certificate is intended for local development only; use a trusted certificate in production.

### 3. Configure the database password

In PowerShell, set the environment variable for the current terminal session:

```powershell
$env:project_user = Read-Host "Enter SQL Server username"
$env:project_password = Read-Host "Enter SQL Server password"
```

Use the same password configured for the SQL Server login. Do not commit passwords to Git.

If running the application through IntelliJ IDEA, set `project_user` and `project_password` in the run configuration's environment variables.

### 4. Build and run

From the directory containing `pom.xml`, execute:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

On Linux or macOS, use `./mvnw` instead of `.\mvnw.cmd` after setting the same environment variable.

The application runs at:

```text
http://localhost:8080
```

Verify startup and application health by sending a GET request to:

```text
http://localhost:8080/actuator/health
```

Expected HTTP status: `200 OK`, with overall health status `UP`.

## Application Workflow

New applications begin with the status `PENDING_VERIFICATION`.

```mermaid
flowchart TD
    A[PENDING_VERIFICATION] --> B[PENDING_APPROVAL]
    B --> C[APPROVED]
    B --> D[REJECTED]
```

- Available card types: `STANDARD`, `GOLD`, and `PLATINUM`.
- Approved and rejected applications are terminal states.
- Invalid status transitions return HTTP `409 Conflict`.
- Repeating the current status is permitted without changing the application.
- Application creation and update timestamps are stored in Malaysia local time (UTC+8).

## REST API Endpoints

| Method | Endpoint | Description | Success status |
| --- | --- | --- | --- |
| GET | `/actuator/health` | Application health | 200 |
| POST | `/api/applications` | Create an application | 201 |
| GET | `/api/applications/{id}` | Retrieve an application | 200 |
| GET | `/api/applications?page=0` | Retrieve paginated applications | 200 |
| PUT | `/api/applications/{id}/status` | Update application status | 200 |
| GET | `/api/applications/{id}/country` | Retrieve country information using the external API | 200 |

### Create an application

`POST /api/applications`

Content-Type: `application/json`

```json
{
  "applicantName": "Test Applicant",
  "countryCode": "MY",
  "cardType": "GOLD"
}
```

The response includes the generated application ID, status, `creationTimestamp`, and `updateTimestamp`. Use the returned ID for subsequent requests.

### Update application status

`PUT /api/applications/{id}/status`

Content-Type: `application/json`

```json
{
  "status": "PENDING_APPROVAL"
}
```

After verification, the status can be updated to `APPROVED` or `REJECTED`.

### Retrieve paginated applications

`GET /api/applications?page=0`

Page numbering starts at zero. Each page contains up to 10 records, sorted by application ID in ascending order. Responses include the page content, total number of records, total pages, and navigation indicators.

### Retrieve country information

`GET /api/applications/{id}/country`

The application retrieves the stored country code and calls the World Bank API to obtain country details, including the country name, capital city, and region.

The external request uses connection and read timeouts. External API failures are handled with an HTTP `502 Bad Gateway` response.

## Postman Testing

1. Import the JSON collection in the [postman](postman/) directory.
2. Confirm that the collection variable `baseUrl` is set to `http://localhost:8080`.
3. Run the requests in collection order. The **Create Application** request automatically stores the generated ID in the `applicationId` collection variable.
4. Verify the response status, response body, and Postman test results.

The collection includes:

| Test case | Expected status |
| --- | --- |
| Health Check | 200 |
| Create Application | 201 |
| Get Application | 200 |
| Update Status | 200 |
| Approve Application | 200 |
| Pagination | 200 |
| Country Information | 200 |
| Invalid Application | 400 |
| Application Not Found | 404 |
| Invalid Status Transition | 409 |
| Invalid Pagination | 400 |

The suggested test order creates a new application for each collection run. The country information test requires internet access to the World Bank API.

## Project Structure

```text
credit-card-application-management/
├── database/
│   └── setup.sql
├── postman/
│   └── credit-card-application-management.postman_collection.json
├── src/
│   ├── main/
│   │   ├── java/com/project/cardapplication/
│   │   │   ├── client/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── filter/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── CardApplicationManagementApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

The controller layer handles HTTP requests, the service layer manages business logic and transactions, and the repository layer manages database access. DTOs separate API data from persistence entities. The client layer handles the external API integration.

## Transaction Management

The service layer uses Spring's `@Transactional` annotation for application creation and status updates, and `@Transactional(readOnly = true)` for retrieval and pagination.

## Logging and Error Handling

Application logs are generated at `logs/application.log` when the application runs.

Each API request and response is logged with request metadata, including the request ID, HTTP method, request path, response status, and processing duration. The response also includes an `X-Request-ID` header for correlation.

Request and response bodies are not logged to avoid exposing applicant information. Generated log files should not be committed to Git.

A global exception handler provides structured error responses for invalid input, missing applications, invalid status transitions, and unexpected errors.

## Running Tests

With SQL Server running and the `project_password` environment variable configured, run:

```powershell
.\mvnw.cmd test
```

The project includes a Spring Boot application context test. Use the Postman collection to exercise the REST API and its validation scenarios.

## Notes

This is a demonstration project for local development and assessment purposes. Sample applicants are fictional. It does not implement production-level authentication, authorization, or credit eligibility decisioning.
