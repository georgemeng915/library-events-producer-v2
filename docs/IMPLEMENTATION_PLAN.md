# Library Events Producer Implementation Plan

## Overview
Build a REST API application using Spring Boot 4 and Java 17 that publishes library events (ADD/UPDATE) to Kafka topics.

---

## Layer-by-Layer Implementation Plan

### Phase 1: Project Setup & Dependencies ✓
**Status:** Complete
- [x] Java 17 configured in build.gradle
- [x] Spring Boot 4.1.0 configured
- [x] Kafka starter dependency added
- [x] Validation starter dependency added
- [x] Build structure ready

### Phase 2: Model Layer (Entities & DTOs)
**Status:** Pending
**Files to Create:**
1. `Book.java` - Book entity with validation
   - Fields: bookId, bookName, bookAuthor
   - Annotations: @NotNull, @NotBlank, @Positive
   
2. `EventType.java` - Enum for ADD/UPDATE
   - Values: ADD, UPDATE
   
3. `LibraryEvent.java` - Main event entity with validation
   - Fields: libraryEventId, eventType, book
   - Annotations: @NotNull, @Positive for IDs
   
4. `LibraryEventResponse.java` - Response DTO
   - Wraps library event with success message
   
5. `ErrorResponse.java` - Error response DTO
   - Fields: status, statusCode, message, errors (list)

**Duration:** 1 hour
**Dependencies:** None

---

### Phase 3: Exception Handling Layer
**Status:** Pending
**Files to Create:**
1. `GlobalExceptionHandler.java` - @ControllerAdvice for exception handling
   - Handle validation exceptions (MethodArgumentNotValidException)
   - Handle general exceptions
   - Return ErrorResponse with appropriate HTTP status
   
2. `ValidationException.java` - Custom validation exception
   
3. `LibraryEventException.java` - Custom business exception

**Duration:** 45 minutes
**Dependencies:** Model Layer

---

### Phase 4: Configuration Layer
**Status:** Pending
**Files to Create:**
1. `KafkaConfig.java` - Kafka producer configuration
   - Configure topic name (from properties)
   - Configure producer settings (retries, batch size, etc.)
   - Define KafkaTemplate bean
   
2. `ApplicationProperties.java` - Property configuration class
   - Kafka topic name
   - Server port
   - Logging level
   
3. `application.yml` - Configuration file
   - kafka.bootstrap-servers
   - kafka.topic.name
   - server.port
   - logging levels

**Duration:** 1 hour
**Dependencies:** Model Layer

---

### Phase 5: Validation Layer
**Status:** Pending
**Files to Create:**
1. `LibraryEventValidator.java` - Custom validation logic
   - Validate libraryEventId (required for UPDATE, null for ADD)
   - Validate eventType is not null
   - Validate book and book fields
   - Return list of validation errors
   
2. `ValidationUtil.java` - Utility methods for validation
   - Methods for checking required fields
   - Methods for checking field constraints

**Duration:** 45 minutes
**Dependencies:** Model Layer

---

### Phase 6: Service Layer (Business Logic)
**Status:** Pending
**Files to Create:**
1. `LibraryEventService.java` (Interface)
   - publishEvent(LibraryEvent) - for ADD events
   - updateEvent(LibraryEvent) - for UPDATE events
   - publishToKafka(LibraryEvent) - internal method
   
2. `LibraryEventServiceImpl.java` (Implementation)
   - Implement publish and update methods
   - Call Kafka producer
   - Handle Kafka publishing errors
   - Logging
   
3. `KafkaProducerService.java`
   - publishEvent(LibraryEvent) - publish to Kafka topic
   - Handle success and failure callbacks
   - Logging of messages

**Duration:** 1.5 hours
**Dependencies:** Model Layer, Configuration Layer, Exception Layer, Validation Layer

---

### Phase 7: Controller/API Layer
**Status:** Pending
**Files to Create:**
1. `LibraryEventController.java`
   - POST /api/v1/library-events - Create ADD event
     * Validate input
     * Call service.publishEvent()
     * Return 201 with LibraryEventResponse
   
   - PUT /api/v1/library-events/{id} - Update event
     * Validate input
     * Verify path param matches body
     * Call service.updateEvent()
     * Return 200 with LibraryEventResponse
   
   - Proper error handling and logging

**Duration:** 1 hour
**Dependencies:** All previous layers

---

### Phase 8: Logging & Monitoring
**Status:** Pending
**Files to Create:**
1. `LoggingAspect.java` - AOP aspect for logging
   - Log all controller method calls with parameters
   - Log execution time
   - Log responses
   
2. `application.yml` - Update with logging config
   - Set logging levels for packages
   - Enable request/response logging

**Duration:** 45 minutes
**Dependencies:** All previous layers

---

### Phase 9: Unit Tests
**Status:** Pending
**Files to Create:**
1. `LibraryEventServiceImplTest.java`
   - Test publishEvent() success
   - Test publishEvent() validation failure
   - Test updateEvent() success
   - Test updateEvent() not found
   
2. `LibraryEventControllerTest.java`
   - Test POST endpoint with valid data
   - Test POST endpoint with invalid data
   - Test PUT endpoint with valid data
   - Test PUT endpoint with invalid data
   - Test error responses
   
3. `LibraryEventValidatorTest.java`
   - Test validation rules for each field
   - Test ADD vs UPDATE validation
   
4. `KafkaProducerServiceTest.java`
   - Mock KafkaTemplate
   - Test successful publishing
   - Test publishing failure

**Duration:** 3 hours
**Dependencies:** All implementation layers

---

### Phase 10: Integration Tests
**Status:** Pending
**Files to Create:**
1. `LibraryEventControllerIntegrationTest.java`
   - Use @SpringBootTest
   - Test full request flow
   - Mock Kafka topics
   - Verify events published to Kafka
   
2. `TestContainers.java` or setup
   - Optional: Use testcontainers for real Kafka

**Duration:** 1.5 hours
**Dependencies:** All implementation layers

---

### Phase 11: Documentation
**Status:** Pending
**Files to Create:**
1. `docs/README.md` - Project README
   - Build instructions
   - How to run the app
   - Quick start guide
   
2. `docs/API_DOCUMENTATION.md`
   - Detailed endpoint documentation
   - Request/response examples
   - Error codes and meanings
   
3. `docs/CONFIGURATION.md`
   - Kafka configuration options
   - application.yml configuration explained
   - Profile-specific configurations
   
4. `docs/SETUP.md`
   - Development environment setup
   - Dependencies and prerequisites
   - Building and running locally

**Duration:** 1 hour
**Dependencies:** All implementation complete

---

## Total Estimated Duration
**~15 hours** of development work

---

## Key Design Decisions

1. **Package Structure:**
   ```
   com.learnjava/
   ├── model/           (Entity/DTO classes)
   ├── config/          (Spring configurations)
   ├── service/         (Business logic)
   ├── controller/      (REST endpoints)
   ├── exception/       (Custom exceptions, handlers)
   ├── util/            (Validation, logging utils)
   └── LibraryEventsProducerV2Application.java
   ```

2. **Validation Approach:**
   - Bean Validation annotations on model classes
   - Custom validator for complex rules
   - Global exception handler for validation errors

3. **Kafka Publishing:**
   - Asynchronous publishing with callbacks
   - Retry logic in Kafka producer config
   - Logging of all publish attempts

4. **Error Handling:**
   - Global @ControllerAdvice for exception handling
   - Consistent error response format
   - Meaningful error messages

5. **Testing Strategy:**
   - Unit tests with mocks (Mockito)
   - Integration tests with embedded Kafka
   - Controller tests with @WebMvcTest
   - Service tests with mocks

---

## Success Criteria

- [ ] All endpoints respond with correct HTTP status codes
- [ ] Input validation enforced for all fields
- [ ] All valid events published to Kafka
- [ ] All exceptions handled gracefully
- [ ] Error responses include meaningful messages
- [ ] Unit test coverage > 80%
- [ ] Integration tests pass
- [ ] Application starts without errors
- [ ] API documentation complete
- [ ] Configuration documented

---

## Notes

- Will use Lombok for reducing boilerplate (@Data, @Builder, @Slf4j)
- Will use Spring Data Validation (jakarta.validation)
- Will implement AOP for cross-cutting concerns (logging)
- Will follow Spring Boot best practices
- Will use dependency injection for loose coupling
- Error handling uses standard HTTP status codes
