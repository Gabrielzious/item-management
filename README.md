# Item Management API

## Overview

RESTful API for item management built with Spring Boot and Java 21, inspired by scale challenges similar to MercadoLivre. The project demonstrates scalable architecture with focus on performance, asynchronous processing, and software engineering best practices.

## Tech Stack

- **Java 21** - Virtual Threads and modern platform features
- **Spring Boot 3.2.5** - Main framework
- **Spring Data JPA** - Persistence and data abstraction
- **Spring HATEOAS** - RESTful hypermedia support
- **Spring Security** - Authentication and authorization with JWT
- **H2 Database** - In-memory database with file persistence
- **MapStruct** - Efficient mapping between entities and DTOs
- **Lombok** - Boilerplate reduction
- **Springdoc OpenAPI** - Interactive API documentation
- **Micrometer** - Metrics and observability
- **JUnit 5 + Mockito** - Automated testing

## Design Decisions

### Pagination

The `GET /item` endpoint implements mandatory pagination to ensure scalability and consistent performance, regardless of data volume.

**Why pagination is essential:**

1. **Predictable Performance**: Responses are always limited in size, preventing timeouts and excessive memory consumption
2. **Client Experience**: Efficient navigation through large datasets
3. **Network Efficiency**: Reduced data traffic and response latency
4. **Scalability**: System maintains performance even with millions of records

**Implementation:**

- Default page size: 20 items
- Query parameters: `page` (default: 0), `size` (default: 20), `sort` (optional)
- Default sorting: `id` ascending
- Response includes metadata: total elements, total pages, `first` and `last` flags

**Usage example:**
```
GET /item?page=0&size=20&sort=name,desc
```

### Virtual Threads

The system utilizes Virtual Threads (Project Loom) from Java 21 for asynchronous processing of post-creation and post-deletion item operations.

**Why Virtual Threads:**

1. **Superior Throughput**: Capable of managing millions of concurrent threads with minimal overhead
2. **I/O Efficiency**: Ideal for blocking operations such as HTTP calls, notifications, and external integrations
3. **Simplicity**: Eliminates the complexity of traditional thread pools and callbacks
4. **Horizontal Scalability**: System can process thousands of concurrent requests without degradation

**Use cases in the project:**

- **Post-creation processing**: Integration with external systems, cache invalidation, and notification sending
- **Post-deletion processing**: Cleanup of related resources and cache invalidation
- **Batch processing**: Cleanup operations after bulk deletion

**Asynchronous architecture:**

```
HTTP Request → ItemService (synchronous) → ItemProcessingService (@Async) → Virtual Threads
                                                      ↓
                                    ExternalIntegrationService (TESTING - simulates I/O)
                                    NotificationService (TESTING - simulates I/O)
                                    Cache Invalidation
```

**IMPORTANT: External Integration and Notification Services are in TESTING SCOPE**

The `ExternalIntegrationService` and `NotificationService` are **structural components implemented for evaluation purposes only**. They demonstrate the asynchronous processing architecture but do not perform real integrations or notifications:

- **ExternalIntegrationService**: Currently simulates I/O overhead with `Thread.sleep(100ms)` to demonstrate Virtual Thread efficiency. In production, this would implement actual REST or gRPC clients for external systems.

- **NotificationService**: Currently simulates network latency with `Thread.sleep(50ms)` to demonstrate asynchronous notification processing. In production, this would integrate with real notification providers (Email services, SMS gateways, Push notification services, etc.).

These services are designed to show the architectural pattern and should be replaced with actual implementations before production deployment.

## Architecture

### Item Processing Flow

The system is designed to scale horizontally through asynchronous and non-blocking processing.

#### Item Creation

1. **Request received** → Input validation (DTO)
2. **Persistence** → Item saved to database
3. **Immediate response** → Client receives confirmation (HTTP 201)
4. **Asynchronous processing** (Virtual Thread):
   - Integration with external system (simulates 100ms latency)
   - Cache invalidation
   - Notification sending (simulates 50ms latency)

**NOTE: External Integration and Notification Services are in TESTING SCOPE**

The `ExternalIntegrationService` and `NotificationService` are **structural components for evaluation purposes only**. They currently simulate I/O operations with `Thread.sleep()` to demonstrate Virtual Thread efficiency. In production, these would be replaced with actual REST/gRPC clients for external systems and real notification providers (Email, SMS, Push).

**Benefits:**
- Client response time: < 50ms (persistence only)
- Heavy processing does not block the request
- System can process thousands of simultaneous creations

#### Paginated Listing

1. **Request received** → Pagination parameters validated
2. **Optimized query** → Spring Data JPA generates SQL with LIMIT/OFFSET
3. **Efficient mapping** → MapStruct converts entities to DTOs
4. **Structured response** → Pagination metadata included

**Optimizations:**
- Native paginated queries from Spring Data
- Compile-time mapping (MapStruct)
- No unnecessary data loading

#### Item Deletion

1. **Validation** → Verifies item existence
2. **Deletion** → Item removed from database
3. **Immediate response** → Client receives confirmation
4. **Asynchronous processing**:
   - Cache invalidation
   - Cleanup of related resources

### Notification Scalability

The notification system is designed to not impact the performance of main operations:

- **Asynchronous execution**: Notifications processed in separate Virtual Threads
- **Non-blocking**: Notification failures do not affect the main operation
- **Traceability**: MDC (Mapped Diagnostic Context) preserves request context
- **Error handling**: Asynchronous exceptions captured and logged without interrupting the flow

**NOTE: Notification Service is in TESTING SCOPE**

The `NotificationService` is a **structural component for evaluation purposes**. It currently simulates network latency with `Thread.sleep(50ms)` to demonstrate asynchronous processing capabilities. In production, this would be replaced with actual notification providers (Email services, SMS gateways, Push notification services, etc.).

### HATEOAS (Hypermedia as the Engine of Application State)

The API implements HATEOAS to make it truly RESTful, providing discoverable navigation links in all responses.

**Benefits:**
1. **Discoverability**: Clients can navigate the API by following links
2. **Decoupling**: Client code doesn't need hardcoded URLs
3. **Flexibility**: API structure can evolve without breaking clients
4. **Self-documentation**: Links describe available operations

**Implementation:**
- `ItemResourceAssembler`: Converts DTOs to HATEOAS resources with embedded links
- Links included in all item responses:
  - `self`: Link to the item itself
  - `collection`: Link to the items collection
  - `delete`: Link to delete the item (if authorized)
- Pagination links in collection responses:
  - `self`: Current page
  - `first`: First page
  - `last`: Last page
  - `next`: Next page (if available)
  - `prev`: Previous page (if available)

**Example Response:**
```json
{
  "id": 1,
  "name": "Item Name",
  "price": 99.99,
  "availableQuantity": 10,
  "_links": {
    "self": {
      "href": "http://localhost:8080/item/1"
    },
    "collection": {
      "href": "http://localhost:8080/item?page=0&size=20"
    },
    "delete": {
      "href": "http://localhost:8080/item/1"
    }
  }
}
```

### Authentication & Security

The API implements JWT-based authentication using Spring Security.

**IMPORTANT: Authentication is currently in TESTING SCOPE**

The authentication system is implemented for evaluation purposes and includes test users with predefined roles. This is **NOT production-ready** and should be enhanced before deployment.

**Current Implementation (Testing):**
- **JWT Tokens**: Stateless authentication with Bearer tokens
- **Role-based Access Control**: Support for different user roles (ADMIN, CUSTOMER)
- **Protected Endpoints**: Item management operations require authentication
- **Secure Password Storage**: BCrypt password encoding
- **Test Users**: Predefined users are created automatically in the `dev` profile only

**Authentication Flow:**
1. Client sends credentials to `/auth/login`
2. Server validates credentials and generates JWT token
3. Client includes token in `Authorization: Bearer <token>` header
4. Server validates token on each protected request

**Endpoints:**
- `POST /auth/login` - Authenticate and receive JWT token

**Test Users (dev profile only):**
- Username: `admin`, Password: `admin123`, Role: `ROLE_ADMIN`
- Username: `customer`, Password: `customer123`, Role: `ROLE_CUSTOMER`

**Production Considerations:**
- User management should be implemented (registration, password reset, etc.)
- User roles should be managed dynamically, not hardcoded
- The `DataInitializer` that creates test users is **disabled in production** (only runs with `dev` profile)
- Consider implementing OAuth2, OIDC, or a proper user management system for production use

### Exception Handling

The API includes comprehensive exception handling with a global exception handler that covers:

**HTTP Status Code Mapping:**
- `400 Bad Request`: Validation errors, malformed JSON, invalid parameters
- `401 Unauthorized`: Invalid credentials, missing/invalid JWT token
- `403 Forbidden`: Insufficient permissions
- `404 Not Found`: Resource not found
- `409 Conflict`: Data integrity violations (e.g., duplicate IDs)
- `415 Unsupported Media Type`: Invalid content type
- `500 Internal Server Error`: Database errors, unexpected exceptions

**Exception Handlers:**
- `NoSuchResourceFoundException` → 404
- `BadResourceRequestException` → 400
- `MethodArgumentNotValidException` → 400 (with validation details)
- `HttpMessageNotReadableException` → 400 (malformed JSON)
- `MethodArgumentTypeMismatchException` → 400 (invalid parameter types)
- `MissingServletRequestParameterException` → 400
- `DataIntegrityViolationException` → 409
- `DataAccessException` → 500
- `ConstraintViolationException` → 400
- `UsernameNotFoundException` → 401
- `BadCredentialsException` → 401
- `AccessDeniedException` → 403
- `HttpMediaTypeNotSupportedException` → 415

All error responses follow a consistent format:
```json
{
  "status": 400,
  "message": "Validation failed: name must not be blank"
}
```

### Observability

The system includes metrics and structured logging:

- **Micrometer metrics**: Execution time per operation (`@Timed`)
- **Contextual logging**: Request ID and Item ID in all logs
- **Actuator endpoints**: Health checks and metrics exposed via `/actuator`
- **Percentile distribution**: P50, P90, P95, P99 for latency analysis

## API Endpoints

### Authentication

#### POST /auth/login
Authenticates a user and returns a JWT token.

**Request Body:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:** HTTP 200 OK
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

**Note:** Include the token in subsequent requests using the `Authorization: Bearer <token>` header.

### Item Management

#### POST /item
Creates a new item. **Requires authentication.**

**Request Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "id": 1,
  "name": "Item Name",
  "price": 99.99,
  "availableQuantity": 10
}
```

**Response:** HTTP 201 Created
```json
{
  "id": 1,
  "name": "Item Name",
  "price": 99.99,
  "availableQuantity": 10,
  "_links": {
    "self": { "href": "http://localhost:8080/item/1" },
    "collection": { "href": "http://localhost:8080/item?page=0&size=20" },
    "delete": { "href": "http://localhost:8080/item/1" }
  }
}
```

### GET /item
Returns paginated items with HATEOAS links. **Requires authentication.**

**Query Parameters:**
- `page` (optional, default: 0): Page number (zero-based)
- `size` (optional, default: 20): Page size
- `sort` (optional): Sort field (format: `field,direction`)

**Examples:**
```
GET /item
GET /item?page=0&size=10
GET /item?page=1&size=20&sort=name,desc
```

**Response:** HTTP 200 OK
```json
{
  "content": [
    {
      "id": 1,
      "name": "Item Name",
      "price": 99.99,
      "availableQuantity": 10,
      "_links": {
        "self": { "href": "http://localhost:8080/item/1" },
        "collection": { "href": "http://localhost:8080/item?page=0&size=20" },
        "delete": { "href": "http://localhost:8080/item/1" }
      }
    }
  ],
  "page": {
    "size": 20,
    "totalElements": 100,
    "totalPages": 5,
    "number": 0
  },
  "_links": {
    "self": { "href": "http://localhost:8080/item?page=0&size=20" },
    "first": { "href": "http://localhost:8080/item?page=0&size=20" },
    "last": { "href": "http://localhost:8080/item?page=4&size=20" },
    "next": { "href": "http://localhost:8080/item?page=1&size=20" }
  }
}
```

### GET /item/{id}
Returns a specific item by ID with HATEOAS links. **Requires authentication.**

**Response:** HTTP 200 OK
```json
{
  "id": 1,
  "name": "Item Name",
  "price": 99.99,
  "availableQuantity": 10,
  "_links": {
    "self": { "href": "http://localhost:8080/item/1" },
    "collection": { "href": "http://localhost:8080/item?page=0&size=20" },
    "delete": { "href": "http://localhost:8080/item/1" }
  }
}
```

### DELETE /item/{id}
Deletes a specific item by ID. **Requires authentication.**

**Response:** HTTP 200 OK

### DELETE /erase
Deletes all items from the system. **Requires authentication.**

**Response:** HTTP 200 OK

## How to Run

### Prerequisites

- Java 21 or higher
- Maven 3.6 or higher

### Local Execution

#### Option 1: Maven Spring Boot Plugin

```bash
mvn spring-boot:run
```

#### Option 2: Executable JAR

```bash
# Build the project
mvn clean package

# Run the JAR
java -jar target/item-management-api-1.0.0.jar
```

#### Option 3: Development Profile

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile enables:
- H2 Console at `http://localhost:8080/h2-console`
- Detailed logging (SQL, requests, etc.)
- Prometheus metrics at `/actuator/prometheus`

### Configuration

The application uses Spring Boot profiles for different environments:

- **default**: Base configuration
- **dev**: Local development (H2 console, verbose logging)
- **staging**: Staging environment
- **prod**: Production (performance optimizations)

Configuration files in `src/main/resources/`:
- `application.yml` - Base configuration
- `application-dev.yml` - Development configurations
- `application-staging.yml` - Staging configurations
- `application-prod.yml` - Production configurations

### Port and Access

By default, the application starts on port **8080**.

**Main endpoints:**
- API Base: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`
- Actuator Health: `http://localhost:8080/actuator/health`
- H2 Console (dev): `http://localhost:8080/h2-console`

### Running Tests

```bash
# Run all tests
mvn test

# Run tests with detailed report
mvn test -Dtest=ItemControllerSuccessTest
```

Test reports available in `target/surefire-reports/`.

## API Documentation

Interactive documentation is available via Swagger UI:

**URL:** `http://localhost:8080/swagger-ui/index.html`

The documentation includes:
- Description of all endpoints
- Request/response models
- Usage examples
- Interactive testing

## Project Structure

```
src/
├── main/
│   ├── java/com/itemmanagement/api/
│   │   ├── assembler/        # HATEOAS resource assemblers
│   │   ├── config/           # Configurations (Async, Observability, HATEOAS, etc.)
│   │   ├── controller/       # REST control layer
│   │   ├── dto/              # Data Transfer Objects (including HATEOAS Resources)
│   │   ├── exception/        # Exception handling (GlobalExceptionHandler)
│   │   ├── mapper/           # MapStruct mappers
│   │   ├── model/            # JPA entities
│   │   ├── repository/       # Spring Data repositories
│   │   ├── security/         # JWT authentication and security configuration
│   │   ├── service/          # Business logic
│   │   │   ├── integration/  # External integrations
│   │   │   ├── notification/ # Notification services
│   │   │   └── validator/    # Business validations
│   │   └── util/             # Utilities
│   └── resources/
│       └── application*.yml  # Profile-specific configurations
└── test/
    ├── java/com/itemmanagement/api/  # Unit and integration tests
    └── resources/
        └── testcases/        # HTTP test cases
```

## Best Practices Implemented

- **Separation of concerns**: Layered architecture (Controller → Service → Repository)
- **RESTful Design**: HATEOAS implementation for true REST compliance
- **DTOs**: Separation between domain entities and transfer objects (including HATEOAS Resources)
- **Assemblers**: Business logic for link generation separated from controllers
- **Validation**: Input validation at multiple layers (Bean Validation + Validators)
- **Exception handling**: Comprehensive global handler covering all common HTTP error scenarios
- **Security**: JWT-based authentication with role-based access control
- **Contextual logging**: MDC for request traceability
- **Metrics**: Instrumentation with Micrometer for observability
- **Testing**: Unit and integration test coverage
- **Documentation**: API documented with OpenAPI/Swagger

## Technical Notes

### Virtual Threads vs Traditional Thread Pools

Virtual Threads are especially efficient for this project because:

1. **I/O-bound operations**: External integrations and notifications are predominantly blocking
2. **High throughput**: System can process thousands of asynchronous operations simultaneously
3. **Lower overhead**: Virtual threads have minimal creation and context cost compared to platform threads

### Pagination and Performance

The pagination implementation ensures:

- **Optimized queries**: Spring Data JPA generates efficient SQL with LIMIT/OFFSET
- **Controlled memory**: Only one page of data is loaded at a time
- **Consistent experience**: Predictable response time regardless of total volume
- **HATEOAS navigation**: Pagination links (first, last, next, prev) enable client-side navigation

### HATEOAS Implementation

The HATEOAS implementation follows REST principles:

- **Resource Assemblers**: Business logic for link generation is separated from controllers in the `assembler` package
- **Link Generation**: Links are created lazily using Spring HATEOAS `linkTo` and `methodOn` utilities
- **Graceful Degradation**: If link creation fails (e.g., in test contexts), resources are returned without links
- **Pagination Links**: Collection responses include navigation links for efficient pagination
- **Separation of Concerns**: Controllers remain thin, delegating link generation to assemblers

## Production Considerations

### Components in Testing/Evaluation Scope

This project includes several components that are implemented for **evaluation and demonstration purposes only**. These should be enhanced or replaced before production deployment:

#### 1. Authentication System

**Current State:**
- Test users are automatically created in the `dev` profile only
- Roles are hardcoded (ADMIN, CUSTOMER)
- No user registration, password reset, or user management features
- `DataInitializer` creates test users: `admin/admin123` and `customer/customer123`

**Production Requirements:**
- Implement proper user management (registration, password reset, profile management)
- Dynamic role assignment and management
- User activation/deactivation
- Password policies and complexity requirements
- Consider OAuth2, OIDC, or integration with identity providers
- Remove or disable `DataInitializer` in production environments

#### 2. External Integration Service

**Current State:**
- Simulates I/O operations with `Thread.sleep(100ms)`
- No actual external system integration
- Structural component to demonstrate Virtual Thread efficiency

**Production Requirements:**
- Implement actual REST or gRPC clients
- Add retry mechanisms and circuit breakers
- Implement proper error handling and fallback strategies
- Add monitoring and alerting for integration failures
- Consider message queues for reliable integration

#### 3. Notification Service

**Current State:**
- Simulates network latency with `Thread.sleep(50ms)`
- No actual notification delivery (Email, SMS, Push)
- Structural component to demonstrate asynchronous processing

**Production Requirements:**
- Integrate with real notification providers (SendGrid, Twilio, Firebase, etc.)
- Implement notification templates and personalization
- Add delivery tracking and retry mechanisms
- Support for multiple notification channels
- Implement notification preferences and opt-out mechanisms

Author
Developed by Gabriel Henrique Furlan as part of a technical assessment for HackerRank (Mercado Livre team).
