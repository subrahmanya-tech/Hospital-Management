# Hospital Management System

A Java-based Hospital Management System that demonstrates Core Java, JDBC, MySQL, object-oriented programming, and a separate Spring Boot REST API implementation.

The project contains two connected versions:

1. A console application using Core Java and JDBC.
2. A standalone Spring Boot REST API using Spring Web MVC, Spring Data JPA, and MySQL.

The console application remains independent. The Spring Boot application is located in the `spring-boot/` directory and does not replace or restructure the original application.

## Key Features

### Core Java and JDBC Console Application

The console application currently provides:

- Admin login
- Patient add, view, search, update, and delete operations
- Doctor add, view, search, update, and delete operations
- Appointment booking, viewing, searching, and deletion
- JDBC database connectivity
- MySQL persistence
- Prepared SQL operations
- DAO-based database access
- Environment-variable-based database configuration

### Spring Boot REST API

The Spring Boot application currently implements:

- JPA entities for Patient, Doctor, and Appointment
- Spring Data JPA repositories
- Patient create, read, update, and delete REST endpoints
- Bean validation for patient request data
- Global REST exception handling
- DTO-based Patient API responses
- Lazy patient and doctor relationships for appointments
- Hibernate schema validation using `ddl-auto=validate`
- Read-only and isolated JUnit tests

Doctor REST endpoints and Appointment REST endpoints are planned but have not been implemented yet. Authentication, Spring Security, JWT, Docker, deployment, and frontend features are also planned and are not part of the current implementation.

## Technology Stack

### Console Application

- Java
- Core Java and OOP concepts
- JDBC
- MySQL
- MySQL Connector/J
- DAO design pattern
- Collections and exception handling

### Spring Boot Application

- Java 25
- Spring Boot 4.2.1
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Jakarta Bean Validation
- MySQL Connector/J
- Maven
- JUnit 5
- Mockito

## Project Structure

```text
HospitalManagementSystem/
|
|-- Main.java
|-- database/
|   |-- DBConnection.java
|   `-- dao/
|       |-- PatientDAO.java
|       |-- DoctorDAO.java
|       `-- AppointmentDAO.java
|-- model/
|   |-- Patient.java
|   |-- Doctor.java
|   `-- Appointment.java
|-- service/
|   `-- AdminService.java
|-- lib/
|   `-- mysql-connector-j-9.6.0.jar
|-- spring-boot/
|   |-- pom.xml
|   |-- README.md
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/com/subrahmanya/hospitalmanagement/
|   |   |   `-- resources/application.yml
|   |   `-- test/
|   `-- target/                  # Generated build output, ignored by Git
|-- README.md
`-- .gitignore
```

## Console Application

The original application uses a console menu and connects to MySQL through JDBC.

The request flow is:

```text
Main.java
  -> PatientDAO / DoctorDAO / AppointmentDAO
  -> DBConnection
  -> MySQL Database
```

The console application uses:

- `PreparedStatement` for database operations
- `PatientDAO`, `DoctorDAO`, and `AppointmentDAO` for data access
- Model classes for patient, doctor, and appointment data
- `AdminService` for the existing console login

The existing console admin credentials are not considered secure for production use. Spring Security and password hashing will require separate implementation.

## Spring Boot Architecture

The Spring Boot application uses this architecture:

```text
HTTP Request
  -> Controller
  -> Service
  -> Repository
  -> JPA Entity
  -> MySQL
```

### Package Responsibilities

- `controller`: receives HTTP requests and returns HTTP responses
- `dto`: defines public request and response JSON shapes
- `service`: contains business logic and transactions
- `repository`: communicates with MySQL through Spring Data JPA
- `entity`: maps Java classes to existing database tables
- `exception`: provides global and safe REST error responses
- `config`: reserved for application configuration

Dependency injection provides repository implementations to services and service implementations to controllers.

## MySQL Database

The existing database name is:

```text
hospital_db
```

The Spring application currently maps these existing tables:

### patients

```text
id             INT AUTO_INCREMENT PRIMARY KEY
NAME           VARCHAR(100) NOT NULL
age            INT NULL
DISEASE        VARCHAR(100) NOT NULL
```

### doctors

```text
id             INT AUTO_INCREMENT PRIMARY KEY
NAME           VARCHAR(100) NOT NULL
SPECIALIZATION VARCHAR(100) NOT NULL
```

### appointments

```text
id               INT AUTO_INCREMENT PRIMARY KEY
PATIENT_ID       INT NOT NULL
DOCTOR_ID        INT NOT NULL
appointment_date DATE NULL
```

The appointment table references `patients(id)` and `doctors(id)` through foreign keys.

The Spring configuration uses:

```yaml
spring.jpa.hibernate.ddl-auto: validate
spring.jpa.open-in-view: false
```

Hibernate validation does not create or modify database tables.

## Database Environment Variables

Configure database values in the local PowerShell session. Do not commit real credentials.

```powershell
$env:HOSPITAL_DB_URL="jdbc:mysql://localhost:3306/hospital_db"
$env:HOSPITAL_DB_USER="<your-mysql-user>"
$env:HOSPITAL_DB_PASSWORD="<your-mysql-password>"
```

Environment variables used by the applications:

- `HOSPITAL_DB_URL`
- `HOSPITAL_DB_USER`
- `HOSPITAL_DB_PASSWORD`

The Spring configuration in `spring-boot/src/main/resources/application.yml` reads these variables and does not contain real credential values.

## Running the Console Application

Use the MySQL and JDBC environment required by the console application.

Compile from the project root:

```powershell
javac -d out "-cp" ".;lib/*" Main.java database\DBConnection.java database\dao\PatientDAO.java database\dao\DoctorDAO.java database\dao\AppointmentDAO.java model\Patient.java model\Doctor.java model\Appointment.java service\AdminService.java
```

Run using the compiled output:

```powershell
java -cp "out;lib/*" Main
```

## Running the Spring Boot Application

Requirements:

- Java 25
- Maven 3.9 or newer
- MySQL `hospital_db`
- Local `HOSPITAL_DB_*` environment variables

Build and test:

```powershell
cd spring-boot
mvn clean test
```

Start the application:

```powershell
cd spring-boot
mvn spring-boot:run
```

The local API is available at:

```text
http://localhost:8080
```

See [spring-boot/README.md](spring-boot/README.md) for detailed Spring Boot setup and API documentation.

## Patient REST API

The implemented Patient API is:

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/patients` | Create a patient | `201 Created` |
| `GET` | `/api/patients` | Retrieve all patients | `200 OK` |
| `GET` | `/api/patients/{id}` | Retrieve a patient | `200 OK` |
| `PUT` | `/api/patients/{id}` | Update a patient | `200 OK` |
| `DELETE` | `/api/patients/{id}` | Delete a patient | `204 No Content` |

Create request:

```json
{
  "name": "Rahul",
  "age": 21,
  "disease": "Fever"
}
```

Create or update response:

```json
{
  "id": 1,
  "name": "Rahul",
  "age": 21,
  "disease": "Fever"
}
```

Validation and error behavior:

- Missing or blank names return `400 Bad Request`
- Missing or blank diseases return `400 Bad Request`
- Negative or zero ages return `400 Bad Request`
- Missing patients return `404 Not Found`
- Deletion of a patient referenced by appointments returns `409 Conflict`
- Unexpected server failures return `500 Internal Server Error`

## Testing

The Spring Boot tests use JUnit 5 and Mockito. They do not insert test records into `hospital_db`.

Run all tests:

```powershell
cd spring-boot
mvn clean test
```

The test suites cover:

- JPA entity and repository structure
- Patient creation
- Patient retrieval
- Patient update
- Patient deletion
- Missing patients
- Appointment-based patient deletion conflicts
- Basic request validation

Live application testing should use the real database only for read operations until dedicated test data and test database configuration are provided.

## API Testing with Postman

1. Start MySQL.
2. Set `HOSPITAL_DB_URL`, `HOSPITAL_DB_USER`, and `HOSPITAL_DB_PASSWORD`.
3. Run `mvn spring-boot:run`.
4. Open `http://localhost:8080/api/patients`.
5. Use `GET`, `POST`, `PUT`, and `DELETE` requests as appropriate.
6. Use the JSON examples above in the Postman request body.

Do not use write requests against production or important existing database records.

## Future Enhancements

Planned improvements include:

- Doctor REST API
- Appointment REST API
- Appointment search and conflict rules
- Appointment JOIN/DTO responses
- Spring Security authentication
- BCrypt password hashing
- Role-based authorization
- Dedicated test database
- Postman collection
- Docker support
- CI/CD pipeline
- Swagger/OpenAPI documentation

These features are not implemented as part of the current Patient API stage.

## Author

SUBRAHMANYA
