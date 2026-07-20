# Product Requirements Document (PRD)
## Library Events Producer API

**Version:** 1.0  
**Status:** Draft  
**Last Updated:** 2026-07-20  

---

## 1. Executive Summary

The Library Events Producer API is a REST-based microservice that enables the publication of library events (book additions and updates) to a Kafka message broker. This service acts as an event producer, allowing external systems to asynchronously process library-related events. The API will support POST and PUT operations for creating and updating library events with detailed book information.

---

## 2. Product Overview

### Purpose
To provide a scalable, event-driven mechanism for publishing library catalog changes (additions and updates) to downstream systems via Kafka topics, enabling real-time synchronization across multiple services.

### Target Users
- Internal services that need to consume library events
- External systems integrating with the library catalog
- Administrative tools managing library inventory

### Key Benefits
- Asynchronous event processing
- Decoupled architecture supporting multiple consumers
- Real-time synchronization of library data
- Scalable event-driven architecture

---

## 3. Functional Requirements

### 3.1 Publish Library Event (POST)
**Requirement ID:** FR-001

**Description:** Create and publish a new library event to the Kafka topic.

**Acceptance Criteria:**
- Accept POST request with library event data
- Validate all required fields before processing
- Publish valid events to Kafka topic
- Return HTTP 201 (Created) on successful publication
- Return appropriate error codes (400, 500) with error messages

**Event Type:** ADD (when creating a new library event)

### 3.2 Update Library Event (PUT)
**Requirement ID:** FR-002

**Description:** Update an existing library event and publish the change to Kafka.

**Acceptance Criteria:**
- Accept PUT request with library event ID and updated data
- Validate that library event exists
- Validate all required fields before processing
- Publish updated event to Kafka topic
- Return HTTP 200 (OK) on successful update
- Return HTTP 404 if library event not found
- Return appropriate error codes with error messages

**Event Type:** UPDATE (when modifying an existing library event)

### 3.3 Input Validation
**Requirement ID:** FR-003

**Description:** Validate all incoming requests before processing.

**Acceptance Criteria:**
- Validate libraryEventId is non-null and positive (for updates)
- Validate eventType is either ADD or UPDATE
- Validate bookId is non-null and positive
- Validate bookName is non-null and non-empty (max 255 characters)
- Validate bookAuthor is non-null and non-empty (max 255 characters)
- Return HTTP 400 with descriptive validation error messages

### 3.4 Kafka Message Publishing
**Requirement ID:** FR-004

**Description:** Reliably publish events to Kafka topic.

**Acceptance Criteria:**
- Successfully publish event to configured Kafka topic
- Include all event data in message payload
- Handle Kafka publishing failures gracefully
- Retry mechanism for transient failures (configurable)
- Log all published events

### 3.5 Error Handling and Logging
**Requirement ID:** FR-005

**Description:** Provide comprehensive error handling and logging.

**Acceptance Criteria:**
- Log all API requests and responses
- Log Kafka publishing attempts and results
- Provide meaningful error messages to clients
- Handle unexpected errors gracefully
- Log stack traces for debugging

---

## 4. Data Models

### 4.1 Library Event Entity

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| libraryEventId | Long | Yes* | Positive, Unique | Unique identifier for the library event (*required for updates) |
| eventType | Enum | Yes | ADD, UPDATE | Type of event being published |
| book | Object | Yes | Valid Book object | Book details associated with the event |

### 4.2 Book Entity

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| bookId | Long | Yes | Positive, Unique | Unique identifier for the book |
| bookName | String | Yes | 1-255 characters | Name/title of the book |
| bookAuthor | String | Yes | 1-255 characters | Author of the book |

### 4.3 Event Types

- **ADD:** Represents the addition of a new book to the library catalog
- **UPDATE:** Represents an update to an existing book's information

### 4.4 API Request/Response Examples

**POST Request (Add Event):**
```json
{
  "libraryEventId": null,
  "eventType": "ADD",
  "book": {
    "bookId": 1,
    "bookName": "Spring in Action",
    "bookAuthor": "Craig Walls"
  }
}
```

**PUT Request (Update Event):**
```json
{
  "libraryEventId": 1,
  "eventType": "UPDATE",
  "book": {
    "bookId": 1,
    "bookName": "Spring in Action 6th Edition",
    "bookAuthor": "Craig Walls"
  }
}
```

**Success Response (201/200):**
```json
{
  "libraryEventId": 1,
  "eventType": "ADD",
  "book": {
    "bookId": 1,
    "bookName": "Spring in Action",
    "bookAuthor": "Craig Walls"
  },
  "message": "Event published successfully"
}
```

**Error Response (400/500):**
```json
{
  "status": "error",
  "statusCode": 400,
  "message": "Validation failed",
  "errors": [
    "bookName cannot be empty",
    "bookAuthor cannot be empty"
  ]
}
```

---

## 5. API Endpoints

### 5.1 POST /api/v1/library-events
**Description:** Publish a new library event (ADD)

**Method:** POST

**Request Body:**
```
{
  "libraryEventId": null,
  "eventType": "ADD",
  "book": { ... }
}
```

**Response Codes:**
- **201 Created:** Event successfully published
- **400 Bad Request:** Validation error
- **500 Internal Server Error:** Server error during processing

**Response Body:** Library event object with assigned libraryEventId

### 5.2 PUT /api/v1/library-events/{id}
**Description:** Update an existing library event (UPDATE)

**Method:** PUT

**Path Parameter:**
- `id`: Library event ID (Long)

**Request Body:**
```
{
  "libraryEventId": {id},
  "eventType": "UPDATE",
  "book": { ... }
}
```

**Response Codes:**
- **200 OK:** Event successfully updated
- **400 Bad Request:** Validation error
- **404 Not Found:** Library event not found
- **500 Internal Server Error:** Server error during processing

**Response Body:** Updated library event object

---

## 6. Technical Requirements

### 6.1 Technology Stack
- **Language:** Java 17
- **Framework:** Spring Boot 4
- **Message Broker:** Apache Kafka
- **Build Tool:** Maven or Gradle
- **Testing Framework:** JUnit 5, Mockito

### 6.2 Non-Functional Requirements

| Requirement | Description | Target |
|-------------|-------------|--------|
| Performance | API response time for event publishing | < 500ms (p99) |
| Throughput | Concurrent requests handled | Minimum 1000 req/sec |
| Reliability | Kafka message delivery guarantee | At-least-once delivery |
| Availability | Service uptime | 99.5% |
| Logging | Comprehensive request/response logging | All requests logged |
| Error Handling | Graceful error handling | All exceptions caught |

### 6.3 Configuration Requirements

**Kafka Configuration:**
- Topic name (configurable via application.properties)
- Bootstrap servers (configurable)
- Producer configuration (retries, batch size, compression)

**Application Configuration:**
- Server port (default: 8080)
- Logging level (configurable)
- Validation constraints (max string lengths, etc.)

### 6.4 Dependencies
```
- spring-boot-starter-web
- spring-kafka
- spring-boot-starter-validation
- lombok (optional)
- spring-boot-starter-logging
```

---

## 7. Architecture & Design

### 7.1 High-Level Architecture
```
Client → REST API → Validation → Kafka Producer → Kafka Topic
                                      ↓
                                    Logs
```

### 7.2 Component Responsibilities
- **Controller:** Handle HTTP requests and responses
- **Service:** Business logic and event processing
- **Producer:** Kafka message publishing
- **Validation:** Input validation and error handling
- **Logging:** Comprehensive audit trail

---

## 8. Acceptance Criteria

### 8.1 Functional Acceptance
- [ ] POST endpoint creates and publishes ADD events to Kafka
- [ ] PUT endpoint updates and publishes UPDATE events to Kafka
- [ ] All validation rules are enforced
- [ ] Appropriate HTTP status codes are returned
- [ ] Kafka messages contain all required fields
- [ ] Error messages are descriptive and actionable

### 8.2 Quality Acceptance
- [ ] Unit test coverage > 80%
- [ ] Integration tests for Kafka publishing
- [ ] All edge cases handled
- [ ] Code follows Spring Boot best practices
- [ ] No critical security vulnerabilities
- [ ] Performance benchmarks met

### 8.3 Documentation
- [ ] API documentation (Swagger/OpenAPI)
- [ ] README with setup instructions
- [ ] Configuration documentation
- [ ] Error code documentation

---

## 9. Out of Scope

- Consumer implementation for Kafka topics
- Database persistence (events only published, not stored)
- Authentication/Authorization mechanisms
- Admin endpoints for event modification/deletion
- Event retry logic from Kafka
- Disaster recovery procedures
- Load balancing configuration

---

## 10. Success Metrics

- Successful publication of 100% of valid events
- API response time consistently under 500ms
- Zero message loss in Kafka publishing
- System availability maintained at 99.5%+
- All events properly logged with audit trail

---

## 11. Timeline & Milestones

| Phase | Description | Duration |
|-------|-------------|----------|
| Phase 1 | Core API endpoints and validation | 2 weeks |
| Phase 2 | Kafka integration | 1 week |
| Phase 3 | Testing and documentation | 1 week |
| Phase 4 | Deployment and monitoring | 1 week |

---

## 12. Assumptions

1. Kafka cluster is already deployed and accessible
2. Java 17 is available in the deployment environment
3. Spring Boot 4 compatibility with Java 17 is ensured
4. Network connectivity to Kafka broker is reliable
5. Book IDs are globally unique across the system
6. Library Event IDs are generated by the service

---

## 13. Risks & Mitigation

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|-----------|
| Kafka broker unavailability | Medium | High | Implement retry logic with circuit breaker |
| Data validation gaps | Low | Medium | Comprehensive unit test coverage |
| Performance degradation | Medium | Medium | Load testing and optimization |
| Concurrent event conflicts | Low | Low | Use optimistic locking on event updates |

---

## 14. Notes

- Future versions may include event persistence, querying, and admin APIs
- Consider implementing distributed tracing for event propagation
- Plan for horizontal scaling and load distribution
