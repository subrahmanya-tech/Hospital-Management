# Hospital Management System - Spring Boot API

This directory contains the standalone Spring Boot REST API version of the Hospital Management System.

It is separate from the existing Core Java, JDBC, and MySQL console application in the project root.

## Requirements

- Java 25
- Apache Maven 3.9 or newer
- MySQL server with the existing `hospital_db` database

## Technologies

- Spring Boot 4.2.1
- Spring Web MVC
- Spring Data JPA
- MySQL Connector/J
- Jakarta Bean Validation through Spring Boot Validation
- JUnit 5 through Spring Boot Test

## Project Structure

```text
spring-boot/
  pom.xml
  src/
    main/
      java/com/subrahmanya/hospitalmanagement/
        HospitalManagementApplication.java
        controller/
        service/
        repository/
        entity/
        dto/
        exception/
        config/
      resources/
        application.yml
    test/
      java/com/subrahmanya/hospitalmanagement/
  README.md
```

## Database Configuration

Database integration is implemented in a later stage. The initial configuration uses these environment variables:

```powershell
$env:HOSPITAL_DB_URL="jdbc:mysql://localhost:3306/hospital_db"
$env:HOSPITAL_DB_USER="<your-mysql-user>"
$env:HOSPITAL_DB_PASSWORD="<your-mysql-password>"
```

Do not place real credentials in `application.yml` or this README.

The configured JPA behavior is:

- `spring.jpa.hibernate.ddl-auto=validate`
- `spring.jpa.open-in-view=false`

The application will not create or modify database tables.

## Build

From this directory:

```powershell
mvn clean test
```

To create the executable JAR:

```powershell
mvn clean package
```

## Run

Database integration and entities have not been implemented in this stage. The project can currently be compiled and tested without starting a database-backed application context.

After later stages are implemented, run:

```powershell
mvn spring-boot:run
```

The API will listen on `http://localhost:8080`.

## Patient API

| Method | Endpoint | Purpose | Success status |
|---|---|---|---|
| POST | `/api/patients` | Create a patient | `201 Created` |
| GET | `/api/patients` | View all patients | `200 OK` |
| GET | `/api/patients/{id}` | View one patient | `200 OK` |
| PUT | `/api/patients/{id}` | Update a patient | `200 OK` |
| DELETE | `/api/patients/{id}` | Delete a patient if no appointments reference it | `204 No Content` |

Create request:

```json
{
  "name": "Rahul",
  "age": 21,
  "disease": "Fever"
}
```

Create/update response:

```json
{
  "id": 1,
  "name": "Rahul",
  "age": 21,
  "disease": "Fever"
}
```

Patient-not-found responses use HTTP `404`.
Invalid request bodies use HTTP `400`.
Deleting a patient with existing appointments returns HTTP `409`.
Unexpected server failures return HTTP `500` with a safe generic message.

Postman testing:

1. Start MySQL.
2. Set the three `HOSPITAL_DB_*` environment variables.
3. Run `mvn spring-boot:run`.
4. Use `http://localhost:8080/api/patients`.
5. Send the example JSON with `POST`.

## Dependency Purposes

- Spring Web MVC: exposes REST controllers and HTTP endpoints.
- Spring Data JPA: provides repository support and JPA integration.
- MySQL Connector/J: connects to MySQL.
- Spring Boot Validation: validates request DTO fields.
- Spring Boot Test: provides JUnit 5 and Spring testing support.
