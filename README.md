# Queue Order Processor

## Overview
Queue Order Processor is a backend service designed to provide product detail data for an e-commerce product detail page. The project simulates a real-world marketplace scenario, focusing on clean architecture, clear API contracts and asynchronous processing patterns.

## Tech Stack
- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database (in-memory, for development)
- RabbitMQ (asynchronous processing)
- Micrometer + Prometheus (metrics)
- OpenTelemetry (distributed tracing)

## API Contract
### GET /items/{id}
Returns detailed information about a product, including the data required to render a product detail page.

## Running the application
At this stage, the application can be started as a standard Spring Boot application. More detailed setup instructions will be added as the project evolves.

## Future Improvements
- Persist data using a relational database
- Introduce message-driven workflows using RabbitMQ
- Add caching for frequently accessed items
- Improve observability dashboards