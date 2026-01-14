# Item Management API

## Overview

RESTful API for item management built with Spring Boot and Java 21, inspired by scale challenges similar to MercadoLivre. The project demonstrates scalable architecture with focus on performance, asynchronous processing, and software engineering best practices.

## Tech Stack

- **Java 21** - Virtual Threads and modern platform features
- **Spring Boot 3.2.5** - Main framework
- **Spring Data JPA** - Persistence and data abstraction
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
                                    ExternalIntegrationService
                                    NotificationService
                                    Cache Invalidation
```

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

### Observability

The system includes metrics and structured logging:

- **Micrometer metrics**: Execution time per operation (`@Timed`)
- **Contextual logging**: Request ID and Item ID in all logs
- **Actuator endpoints**: Health checks and metrics exposed via `/actuator`
- **Percentile distribution**: P50, P90, P95, P99 for latency analysis

## API Endpoints

### POST /item
Creates a new item.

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

### GET /item
Returns paginated items.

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

**Response:**
```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5,
  "first": true,
  "last": false
}
```

### GET /item/{id}
Returns a specific item by ID.

**Response:** HTTP 200 OK with body containing the item

### DELETE /item/{id}
Deletes a specific item by ID.

**Response:** HTTP 200 OK

### DELETE /erase
Deletes all items from the system.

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
java -jar target/sample-1.0.0.jar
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
│   ├── java/com/hackerrank/sample/
│   │   ├── config/          # Configurations (Async, Observability, etc.)
│   │   ├── controller/       # REST control layer
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── exception/        # Exception handling
│   │   ├── mapper/           # MapStruct mappers
│   │   ├── model/            # JPA entities
│   │   ├── repository/       # Spring Data repositories
│   │   ├── service/          # Business logic
│   │   │   ├── integration/  # External integrations
│   │   │   ├── notification/ # Notification services
│   │   │   └── validator/    # Business validations
│   │   └── util/             # Utilities
│   └── resources/
│       └── application*.yml  # Profile-specific configurations
└── test/
    ├── java/                 # Unit and integration tests
    └── resources/
        └── testcases/        # HTTP test cases
```

## Best Practices Implemented

- **Separation of concerns**: Layered architecture (Controller → Service → Repository)
- **DTOs**: Separation between domain entities and transfer objects
- **Validation**: Input validation at multiple layers (Bean Validation + Validators)
- **Exception handling**: Global handler with structured responses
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

## License

This project was developed as part of a technical challenge.
