# Item Management API

## Overview
This project is a simple RESTful API built with Spring Boot and Java 21.
It provides basic item management operations, focusing on clean architecture,
clear API contracts, validation, and test coverage.

The project is intentionally kept simple to demonstrate good practices such as:
- DTO and entity separation
- Input validation
- Layered architecture
- Automated tests
- API documentation using OpenAPI (Swagger)

## Tech Stack
- Java 21
- Spring Boot 3
- Spring Web (REST)
- Spring Data JPA
- H2 Database (in-memory)
- Jakarta Validation
- MapStruct
- Lombok
- JUnit 5 + Mockito
- Springdoc OpenAPI (Swagger)

## API Endpoints

POST /item  
Creates a new item.

GET /item  
Returns all stored items.

GET /item/{id}  
Returns a single item by its identifier.

DELETE /item/{id}  
Deletes an item by its identifier.

DELETE /erase  
Deletes all stored items.

## API Documentation (Swagger)

This project exposes an OpenAPI documentation using Springdoc.

Swagger UI:
http://localhost:8080/swagger-ui/index.html

OpenAPI specification (JSON):
http://localhost:8080/v3/api-docs

## Running the Application

The application can be started as a standard Spring Boot application.

Using Maven:
mvn spring-boot:run

Using a packaged JAR:
mvn clean package
java -jar target/sample-1.0.0.jar

The application will start on port 8080 by default.
