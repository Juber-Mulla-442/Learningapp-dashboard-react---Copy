# Learning App - Fix Plan

## 1. Objective
This document outlines a comprehensive improvement plan for the Learning App project to enhance security, reliability, maintainability, performance, and deployment processes. The primary objective is to address identified issues while maintaining 100% backward compatibility - no existing functionality, APIs, database schemas, or user experiences will be changed.

The plan focuses on:
- Strengthening security measures without breaking existing authentication flows
- Improving data integrity and resolving inconsistencies
- Enhancing code quality and reducing duplication
- Better separation of concerns in architecture
- Improving frontend user experience and accessibility
- Establishing better operational practices
- Implementing comprehensive testing

## 2. Current Issues

### 2.1 Security
**2.1.1 Hardcoded JWT Secret**
- Problem: JWT secret key is hardcoded in `application.yml` 
- Risk: Compromised secret leads to authentication bypass and token forgery
- Recommended Solution: Move JWT secret to environment variable with strong default
- Files: `backend/src/main/resources/application.yml`
- Functional Impact: Must maintain existing JWT token validation for all existing clients

**2.1.2 Database Credentials Exposed**
- Problem: Database username/password in `application.yml`
- Risk: Database credential exposure leads to data breaches
- Recommended Solution: Use environment variables for database configuration
- Files: `backend/src/main/resources/application.yml`
- Functional Impact: Database connections must work exactly as before

**2.1.3 Admin Bootstrap Configuration**
- Problem: Admin account creation uses hardcoded environment variables with poor validation
- Risk: Admin bootstrap failures or insecure admin account creation
- Recommended Solution: Implement secure admin bootstrap with proper validation and environment variable handling
- Files: `backend/src/main/java/com/learningapp/service/AdminBootstrap.java`
- Functional Impact: Existing admin bootstrap behavior preserved, better security added

**2.1.4 Permissive CORS Configuration**
- Problem: CORS allows too many origins including wildcards
- Risk: Increased attack surface for CSRF and other CORS-based attacks
- Recommended Solution: Restrict CORS to specific trusted origins while maintaining flexibility
- Files: `backend/src/main/java/com/learningapp/config/SecurityConfig.java`
- Functional Impact: Existing legitimate clients must continue to work

**2.1.5 Missing Password Recovery/Reset**
- Problem: No password recovery or reset functionality
- Risk: User account lockout, poor user experience
- Recommended Solution: Implement secure password reset via email with time-limited tokens
- Functional Impact: New feature added without breaking existing login functionality

### 2.2 Data Integrity
**2.2.1 Progress Table Inconsistency**
- Problem: Original schema defines `course_id` in Progress table, but implementation uses `lesson_id`
- Risk: Data inconsistency, incorrect progress tracking
- Recommended Solution: Analyze actual usage and resolve schema inconsistency through migration
- Files: Database schema, Progress model, ProgressRepository, ProgressService, ProgressController
- Functional Impact: Must maintain existing progress tracking behavior while fixing schema

**2.2.2 Course DTO Design Issue**
- Problem: CourseDto stores lesson IDs instead of complete lesson objects
- Risk: Incomplete data, additional queries needed for course details
- Recommended Solution: Consider returning complete lesson objects or adding methods to fetch them
- Files: `backend/src/main/java/com/learningapp/dto/CourseDto.java`, CourseService
- Functional Impact: Existing API contracts must remain unchanged

**2.2.3 Course/Lesson Relationship Validation**
- Problem: Insufficient validation for course-lesson relationships
- Risk: Broken relationships, data corruption
- Recommended Solution: Add comprehensive validation in services
- Files: CourseService, LessonService
- Functional Impact: Existing valid operations continue to work

### 2.3 Code Quality
**2.3.1 Code Duplication Across Services**
- Problem: Similar CRUD patterns repeated in UserService, CourseService, LessonService, etc.
- Risk: Maintenance burden, inconsistencies
- Recommended Solution: Create base service classes and common utilities
- Files: All service classes
- Functional Impact: Must maintain identical external behavior

**2.3.2 Repetitive Controller Code**
- Problem: Controllers follow identical CRUD patterns with minimal differences
- Risk: Code duplication, maintenance issues
- Recommended Solution: Create base controller classes or use patterns
- Files: All controller classes
- Functional Impact: API endpoints must remain unchanged

**2.3.3 Insufficient Test Coverage**
- Problem: Edge cases and error conditions may not be fully tested
- Risk: Unreliable production code
- Recommended Solution: Add comprehensive tests for edge cases
- Files: All test classes, additional test files
- Functional Impact: Test coverage improves without changing functionality

**2.3.4 Generic Error Handling**
- Problem: Error messages are generic and not user-friendly
- Risk: Poor user experience
- Recommended Solution: Customize error messages while maintaining error structure
- Files: GlobalExceptionHandler, controllers
- Functional Impact: Error structure preserved, messages improved

### 2.4 Architecture
**2.4.1 Tight Coupling/Direct Database Access**
- Problem: Some services have direct database access patterns
- Risk: Testing difficulties, tight coupling
- Recommended Solution: Use repository patterns consistently
- Files: Services using direct repository access
- Functional Impact: Must maintain same behavior through abstraction layers

**2.4.2 Validation Mixed with Business Logic**
- Problem: Validation logic mixed with business logic in services
- Risk: Code that's hard to test and maintain
- Recommended Solution: Separate validation concerns
- Files: Services with validation logic
- Functional Impact: Same business logic with better organization

**2.4.3 Missing API Documentation**
- Problem: No visible Swagger/OpenAPI documentation
- Risk: Poor developer experience, difficulties with API integration
- Recommended Solution: Add OpenAPI documentation generation
- Files: Maven configuration, documentation generation setup
- Functional Impact: New documentation without changing APIs

**2.4.4 Missing Social Login/Password Reset**
- Problem: No social authentication or password reset options
- Risk: Limited authentication options, user friction
- Recommended Solution: Add social login providers and password reset
- Functional Impact: New features without breaking existing auth

### 2.5 Frontend
**2.5.1 Mobile Responsiveness**
- Problem: Components may not be fully optimized for mobile devices
- Risk: Poor mobile user experience
- Recommended Solution: Improve responsive design and touch targets
- Files: CSS files, component styles
- Functional Impact: Same functionality with better mobile experience

**2.5.2 Image/Component Lazy Loading**
- Problem: No lazy loading of images or components
- Risk: Slow initial page load, poor performance
- Recommended Solution: Implement lazy loading for non-critical components
- Files: React components, routing configuration
- Functional Impact: Faster loading without changing functionality

**2.5.3 Accessibility/WCAG Improvements**
- Problem: Components may not meet WCAG accessibility standards
- Risk: Excludes users with disabilities
- Recommended Solution: Add ARIA labels, keyboard navigation, focus management
- Files: JSX components, accessibility testing
- Functional Impact: More accessible UI with same functionality

**2.5.4 Complex Form State Management**
- Problem: Form state management could be simplified
- Risk: Complex code, difficult maintenance
- Recommended Solution: Use modern state management patterns
- Files: React components with forms
- Functional Impact: Same functionality with cleaner code

### 2.6 Operations
**2.6.1 Environment Configuration Scattered**
- Problem: Environment variables scattered across multiple files
- Risk: Configuration management difficulties
- Recommended Solution: Centralized configuration management
- Files: Various configuration files
- Functional Impact: Better configuration management with same settings

**2.6.2 Limited Structured Logging**
- Problem: No structured logging implementation
- Risk: Difficult monitoring and debugging
- Recommended Solution: Add structured logging with appropriate levels
- Files: Logging configuration, service classes
- Functional Impact: Better observability without changing behavior

**2.6.3 No Visible Monitoring/Metrics**
- Problem: No application metrics or monitoring
- Risk: Difficult operational visibility
- Recommended Solution: Add basic monitoring endpoints
- Files: Spring Boot actuator, monitoring endpoints
- Functional Impact: New monitoring without changing functionality

**2.6.4 Manual Deployment Process**
- Problem: Manual deployment process
- Risk: Human error, slow deployment
- Recommended Solution: Automate deployment pipeline
- Files: Docker configuration, CI/CD setup
- Functional Impact: Automated deployment with same functionality

## 3. Priority

### P0 - Critical (Immediate/High Priority)
- **2.1.1 Hardcoded JWT Secret**: Critical security vulnerability
- **2.1.2 Database Credentials Exposed**: Critical security vulnerability
- **2.2.1 Progress Table Inconsistency**: Could cause data integrity issues
- **2.1.3 Admin Bootstrap Configuration**: Security configuration issue

### P1 - High Priority
- **2.2.2 Course DTO Design Issue**: Data completeness issue
- **2.1.4 Permissive CORS Configuration**: Security configuration
- **2.1.5 Missing Password Recovery**: User experience and support issue
- **2.3.2 Repetitive Controller Code**: Code quality/maintainability

### P2 - Medium Priority
- **2.3.1 Code Duplication Across Services**: Code quality/maintainability
- **2.4.3 Missing API Documentation**: Developer experience
- **2.4.2 Validation Mixed with Business Logic**: Code organization
- **2.3.3 Insufficient Test Coverage**: Reliability

### P3 - Low Priority
- **2.4.1 Tight Coupling/Direct Database Access**: Architecture/technical debt
- **2.4.4 Missing Social Login**: Feature gap
- **2.5.4 Complex Form State Management**: Code organization
- **2.5.1 Mobile Responsiveness**: UX refinement
- **2.6.4 Manual Deployment Process**: Operations improvement
- **2.6.3 No Visible Monitoring/Metrics**: Operations visibility
- **2.5.3 Accessibility/WCAG Improvements**: Accessibility compliance
- **2.5.2 Image/Component Lazy Loading**: Performance optimization
- **2.6.2 Limited Structured Logging**: Operations improvement
- **2.6.1 Environment Configuration Scattered**: Configuration management

## 4. Safe Implementation Plan

### 4.1 Security Fix Implementation
**Step 1: JWT Secret Management**
- **What**: Move JWT secret from `application.yml` to environment variable `JWT_SECRET`
- **Why**: Eliminates hardcoded secrets
- **Expected Result**: Same JWT functionality with environment-based configuration
- **Risk**: Configuration setup required
- **Rollback**: Revert to `application.yml` if environment variable not available
- **Verification**: Existing JWT tokens continue to validate correctly

**Step 2: Database Configuration Management**
- **What**: Move database configuration to environment variables
- **Why**: Eliminates credential exposure
- **Expected Result**: Same database connectivity with environment-based configuration
- **Risk**: Environment setup required
- **Rollback**: Revert to `application.yml` if environment variables not available
- **Verification**: Application connects to database normally

**Step 3: Admin Bootstrap Security**
- **What**: Improve AdminBootstrap with secure defaults and validation
- **Why**: Secure admin account creation
- **Expected Result**: Secure admin bootstrap without breaking existing functionality
- **Risk**: Admin account creation may fail without proper environment variables
- **Rollback**: Original AdminBootstrap logic preserved as fallback
- **Verification**: Admin bootstrap works with proper environment variables

**Step 4: CORS Configuration Security**
- **What**: Restrict CORS to specific patterns while maintaining flexibility
- **Why**: Reduce attack surface
- **Expected Result**: Same functionality for legitimate clients
- **Risk**: Some clients may need CORS origin updates
- **Rollback**: Revert to permissive configuration if needed
- **Verification**: Existing legitimate clients continue to work

**Step 5: Password Recovery Implementation**
- **What**: Add password reset functionality
- **Why**: Improve user experience and support
- **Expected Result**: New password reset feature
- **Risk**: Additional complexity, email configuration needed
- **Rollback**: Original login system preserved
- **Verification**: Existing login continues to work, reset feature functions

### 4.2 Data Integrity Resolution
**Step 6: Progress Table Schema Resolution**
- **What**: Analyze Progress table usage and resolve course_id/lesson_id inconsistency
- **Why**: Fix data integrity issue
- **Expected Result**: Consistent database schema
- **Risk**: Migration complexity
- **Rollback**: Original schema preserved if migration fails
- **Verification**: Progress tracking works as before

**Step 7: Course DTO Enhancement**
- **What**: Consider adding helper methods to CourseDto for lazy loading lessons
- **Why**: Improve data completeness
- **Expected Result**: Better data access patterns
- **Risk**: Changes to CourseDto interface
- **Rollback**: Original DTO preserved with fallback
- **Verification**: Course API returns same data

### 4.3 Backend Improvement Implementation
**Step 8: Code Duplication Reduction**
- **What**: Create base service and controller classes
- **Why**: Reduce duplication, improve maintainability
- **Expected Result**: Cleaner code structure
- **Risk**: Refactoring errors
- **Rollback**: Original classes restored
- **Verification**: All endpoints return same data

**Step 9: Validation Separation**
- **What**: Move validation logic to separate classes
- **Why**: Better separation of concerns
- **Expected Result**: Cleaner service layer
- **Risk**: Refactoring errors
- **Rollback**: Original service methods preserved
- **Verification**: All business logic works unchanged

**Step 10: Error Handling Improvement**
- **What**: Customize error messages while maintaining structure
- **Why**: Better user experience
- **Expected Result**: More user-friendly error messages
- **Risk**: Error message changes
- **Rollback**: Original error messages preserved
- **Verification**: Error responses maintain structure

### 4.4 Frontend Improvements
**Step 11: Responsive Design Improvements**
- **What**: Enhance responsive design and mobile support
- **Why**: Better mobile user experience
- **Expected Result**: Same functionality with better mobile support
- **Risk**: Design changes
- **Rollback**: Original responsive design preserved
- **Verification**: All functionality works on all devices

**Step 12: Lazy Loading Implementation**
- **What**: Implement lazy loading for non-critical components
- **Why**: Improve initial page load performance
- **Expected Result**: Faster application startup
- **Risk**: Component loading issues
- **Rollback**: Eager loading preserved
- **Verification**: All components load correctly

**Step 13: Accessibility Improvements**
- **What**: Add ARIA labels and keyboard navigation
- **Why**: Better accessibility compliance
- **Expected Result**: More accessible application
- **Risk**: Breaking changes for screen readers
- **Rollback**: Original accessibility preserved
- **Verification**: All functionality works with assistive technology

**Step 14: State Management Simplification**
- **What**: Simplify form state management
- **Why**: Cleaner code
- **Expected Result**: Easier maintenance
- **Risk**: Component behavior changes
- **Rollback**: Original state management preserved
- **Verification**: All forms work identically

### 4.5 Operations Enhancement
**Step 15: Centralized Configuration**
- **What**: Create centralized configuration management
- **Why**: Better configuration management
- **Expected Result**: Easier configuration management
- **Risk**: Configuration complexity
- **Rollback**: Original configuration files preserved
- **Verification**: Application configuration works identically

**Step 16: Structured Logging**
- **What**: Implement structured logging
- **Why**: Better observability
- **Expected Result**: Better logging and monitoring
- **Risk**: Logging format changes
- **Rollback**: Original logging preserved
- **Verification**: All logging functionality preserved

**Step 17: Monitoring and Metrics**
- **What**: Add Spring Boot actuator endpoints
- **Why**: Better operational visibility
- **Expected Result**: Monitoring capabilities
- **Risk**: Security considerations with monitoring endpoints
- **Rollback**: Monitoring endpoints disabled if needed
- **Verification**: Monitoring endpoints available but not required

**Step 18: Automated Deployment**
- **What**: Set up automated deployment pipeline
- **Why**: Reliable deployments
- **Expected Result**: Automated deployment capability
- **Risk**: Pipeline configuration
- **Rollback**: Manual deployment still available
- **Verification**: Deployments work identically

## 5. Security Fix Plan

### 5.1 JWT Secret Management
Create `.env` file example in root:
```env
# JWT Configuration
JWT_SECRET=your-secure-jwt-secret-here-generate-random
JWT_EXPIRATION=86400000 # 24 hours in milliseconds
```

Update `application.yml` to use placeholders:
```yaml
jwt:
    secret: ${JWT_SECRET}
    expiration: ${JWT_EXPIRATION:86400000}
```

### 5.2 Database Configuration Management
Create `.env` file example:
```env
# Database Configuration
DB_URL=jdbc:postgresql://localhost:5432/learning_app
DB_USERNAME=postgres
DB_PASSWORD=your-secure-db-password
```

Update `application.yml`:
```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

### 5.3 Admin Bootstrap Security
Enhance `AdminBootstrap.java` with validation and secure defaults while maintaining backward compatibility.

### 5.4 CORS Configuration Security
Modify `SecurityConfig.java` to use specific patterns instead of wildcards:
```java
corsConfiguration.setAllowedOriginPatterns(
    List.of(
        "http://localhost:*",
        "http://127.0.0.1:*",
        "http://192.168.*:*",
        "http://10.*:*"
    )
);
```

### 5.5 Password Recovery Implementation
Add new endpoints:
- `POST /api/auth/forgot-password` - Request password reset
- `POST /api/auth/reset-password` - Reset password with token

## 6. Database/Data Integrity Plan

### 6.1 Progress Table Schema Resolution
**Analysis Phase**: Review all Progress-related code to understand actual usage:
- `Progress.java` model class
- `ProgressRepository.java` interface
- `ProgressService.java` implementation
- `ProgressController.java` endpoints

**Findings**: After analysis, implement migration plan:

1. **Alter Progress Table**: Add `lesson_id` column if missing, keep `course_id` for backward compatibility
2. **Update Model**: Modify Progress entity to handle both fields
3. **Update Repository**: Add queries for both column types
4. **Update Service**: Implement logic to use appropriate column based on context
5. **Update Controller**: Ensure controllers work with new schema

**Rollback Strategy**: Keep original schema with migration script for reverting if needed.

### 6.2 Course DTO Enhancement
Consider adding to `CourseDto`:
```java
// Method to fetch lessons when needed
public List<LessonDto> getLessons(LessonRepository lessonRepository) {
    return lessonRepository.findByCourseId(this.id)
        .stream()
        .map(lesson -> new LessonDto(lesson.getId(), lesson.getTitle(), lesson.getContent(), lesson.getCourseId()))
        .collect(Collectors.toList());
}
```

## 7. Backend Improvement Plan

### 7.1 Validation Separation
Create `ValidationUtils.java` with common validation methods and move validation logic from services.

### 7.2 Code Duplication Reduction
Create abstract base classes:
- `BaseService.java` - Common service patterns
- `BaseController.java` - Common controller patterns

### 7.3 Error Handling Improvement
Enhance `GlobalExceptionHandler.java` with more specific error messages while maintaining response structure.

### 7.4 API Documentation
Add Springfox/Swagger configuration to generate OpenAPI documentation.

### 7.5 Testing Enhancement
Add tests for:
- Validation edge cases
- Error conditions
- Security scenarios
- Performance scenarios

## 8. Frontend Improvement Plan

### 8.1 Responsive Design
Enhance existing CSS with additional responsive breakpoints and mobile-first approach.

### 8.2 Lazy Loading
Implement code splitting and lazy loading using React Suspense and React.lazy().

### 8.3 Accessibility
Add:
- ARIA labels to all interactive elements
- Keyboard navigation support
- Focus management for modals and dropdowns
- Screen reader compatibility

### 8.4 State Management
Refactor forms to use React Hook Form or similar libraries for better state management.

## 9. Operations Plan

### 9.1 Configuration Management
Create `config/` directory with:
- `application.properties` template
- `docker-compose.yml` for environment-specific configurations
- CI/CD pipeline configuration

### 9.2 Structured Logging
Add structured logging using SLF4J with JSON output format.

### 9.3 Monitoring and Metrics
Add Spring Boot Actuator endpoints:
- `/actuator/health` - Health checks
- `/actuator/metrics` - Application metrics
- `/actuator/info` - Application information

### 9.4 Deployment Automation
Set up GitHub Actions or equivalent CI/CD pipeline for automated testing and deployment.

## 10. Testing Strategy

Create comprehensive test coverage for:

### 10.1 Authentication Tests
- Login success/failure scenarios
- Password validation
- JWT token validation
- Role-based authorization

### 10.2 Data Tests
- CRUD operations for all entities
- Relationship validation
- Constraint violations
- Data integrity scenarios

### 10.3 API Tests
- Endpoint authentication/authorization
- Request/response validation
- Error handling scenarios
- Performance testing

### 10.4 Frontend Tests
- Navigation flows
- Form validation
- Authentication flows
- Responsive behavior

## 11. Implementation Phases

### Phase 1 - Security (Weeks 1-2)
1. JWT secret environment variable setup
2. Database credential environment variables
3. Admin bootstrap security improvements
4. CORS configuration security

**Verification**: All existing authentication and authorization continues to work

### Phase 2 - Data Integrity (Weeks 3-4) — DONE 2026-10-21
1. Progress table schema analysis and resolution
2. Course DTO enhancement
3. Course/lesson relationship validation improvements

**Analysis finding:** the "progress table inconsistency" was documentation drift, not schema
drift. No Flyway or Liquibase is on the classpath, so `V1__init.sql` never ran and Hibernate's
`ddl-auto: update` built the schema from the entities. The live `progress` table was already
keyed by `user_id` / `lesson_id` with no `course_id` column — verified against the running
PostgreSQL instance. The old `V1__init.sql` described a MySQL-flavoured table that never
existed anywhere.

**What changed:**
- `V1__init.sql` rewritten to accurately document the live schema; `V2__progress_integrity.sql`
  added with optional, hand-applied foreign keys for the progress table.
- `CourseDto` carries an optional `lessons` field, populated only on `?include=lessons`. The
  default response body is unchanged.
- New endpoints: `DELETE /api/courses/{id}`, `DELETE /api/lessons/{id}`,
  `GET /api/lessons/by-course/{courseId}`, `GET /api/progress/{userId}/course/{courseId}`.
- Course/lesson relationship validation in `LessonService`; deleting a user, lesson or course
  removes the progress rows pointing at it.
- Course queries fetch their lessons in a single joined query instead of one query per course.

**Verification**: 29/29 backend tests pass (20 pre-existing + 9 new), the frontend builds, and
the live PostgreSQL schema was inspected and matches the entity mapping. Progress tracking
behaves identically and course data integrity is improved.

### Phase 3 - Backend Reliability (Weeks 5-6) — DONE 2026-10-21
1. Validation separation implementation
2. Base service/controller classes creation
3. Error handling improvements
4. API documentation setup

**What changed:**
- `service/validation/ValidationUtils.java` holds the checks the services shared (trimming a
  value, rejecting a missing one, rejecting two passwords that do not match).
  `service/validation/RequestValidator.java` holds the checks a request has to pass before the
  services act on it. The services no longer repeat them inline.
- `service/BaseService.java` names how a service reports a record that does not exist;
  `controller/BaseController.java` names how a controller answers with `200`, `201` and `204`.
- `GlobalExceptionHandler` keeps the response structure it produced before — the same status
  codes and the same body shape — adds a `fieldErrors` object to a validation failure so a
  client can point at the right input, and adds handlers for the request failures that
  previously fell through to a generic server error.
- springdoc-openapi generates the API contract. It is served at `/v3/api-docs` with a browsable
  UI at `/swagger-ui.html`, both restricted to the ADMIN role. Every controller carries
  `@Tag`, `@Operation` and `@ApiResponse` annotations.

**Deliberately not changed:** no validation rule was added or removed, no status code of an
existing endpoint moved, and no success response changed shape. The successful responses are
byte for byte the ones the endpoints produced before.

**Error wording did change, on purpose.** This is the "Error handling improvements" item, and
it is the one place where a response body is not identical:
- A validation failure used to read `"username is invalid."` for every constraint. It now
  names the constraint: `"username must not be blank."` The `message` field is still present
  and still readable, and `fieldErrors` is added alongside it.
- An unreadable request body used to read `"Invalid request."`. It now reads
  `"The request body could not be read."`
- A path variable that could not be converted, a missing query parameter, a wrong HTTP method
  and an unsupported content type used to fall through to a generic `500`. They now answer
  `400` / `405` / `415` with a message naming the problem.

The frontend does not depend on any of the old strings: it reads `data.message` and shows it
as-is, and no component matches on the previous wording.

**Verification**: 49/49 backend tests pass (30 pre-existing + 19 new), the frontend builds, and
the pre-existing contract tests confirm the successful responses are unchanged.

### Phase 4 - Testing (Week 7)
1. Add comprehensive test coverage
2. Test edge cases and error conditions
3. Performance testing setup
4. Security testing implementation

**What was delivered**

*Item 1 - comprehensive test coverage.* The backend suite grew from 49 to 198 tests. The new
tests are not a re-run of the old ones; they cover the parts of the codebase the earlier
phases left uncovered, found by reading the JaCoCo report rather than by guessing:
- `DataTransferObjectTests` (24 tests) pins the shape of every response the API sends - the
  user, sign in, course, lesson and error representations, the course/lesson models, the reset
  token and the qaida section. It asserts in particular that the default course response
  carries the lesson identifiers but not the lesson objects, so the Phase 2 response shape
  cannot drift.
- `EdgeCaseTests` (27 tests) covers the boundaries: empty collections, zero and negative
  counts, missing identifiers, over-long inputs, and the validation limits.
- `ValidationUnitTests` (31 tests) covers each constraint on its own, so a failure names the
  rule that broke rather than the request that broke it.
- `JwtSecretProviderTests` (11 tests) covers the secret handling added in Phase 1, including
  the case where the secret has to be created on first run.

Backend line coverage went from 91.0% to 94.8%, and branch coverage from 81.2%. The classes
that remain below 90% are the ones whose remaining lines are the unreachable error paths of
the mail sender and the main entry point.

The frontend gained a Jest suite as well: 11 test files and 103 tests over the
authentication forms, the protected and admin routes, the navigation, the layout and the
auth hook. The suite is configured so that it never runs during a Vite build - the Babel
config is scoped to the `test` environment only.

*Item 2 - edge cases and error conditions.* Every error path the API can take now has a test
behind it: unknown identifiers, a course that has no lessons, a lesson that belongs to
another course, a progress record that was already completed, a reset token that was already
used, and a reset token whose expiry has passed. The tests assert the status code and the
body, so the wording of an error cannot change unnoticed.

*Item 3 - performance testing setup.* A new Maven module, `backend-perf`, holds JMH
benchmarks:
- `JwtTokenBenchmark` measures signing, verifying and reading the subject of a token. This
  is the operation that sits in front of every authenticated request.
- `CourseFetchBenchmark` measures reading the courses with their lessons, once through the
  lazy lookup and once through the joined lookup that Phase 2 put in place. It runs at 10, 50
  and 200 courses.

The joined lookup is about nine times faster than the lazy one at 200 courses (16.8 ms
against 149.5 ms), which is the Phase 2 fix measured rather than assumed.

The benchmarks build their own in-memory H2 database. They never connect to the PostgreSQL
`juber` database, so running them cannot touch the development data.

*Item 4 - security testing implementation.* `SecurityTestingTests` (17 tests) covers the
access rules as they stand after Phase 1: the unauthenticated paths, the role separation
between the learner and the admin routes, the open API documentation routes, the password
rules, and the request that tries to reach a protected endpoint with a token it should not
have.

**Deliberately not changed:** no production code was modified in this phase. The phase adds
tests, a benchmark module and documentation. No endpoint, no status code, no response body,
no database behaviour, no UI behaviour and no routing changed.

**Verification**: 198/198 backend tests pass and 103/103 frontend tests pass, the frontend
builds, the backend jar packages as before, and the benchmark module builds and runs.

**Two things to do on a networked machine**: run `npm install` in `frontend/` so npm can
re-verify the dependency tree. The test dependencies were installed from the local npm cache
during this phase, and while the bytes were checked against the registry's own integrity
hashes, only npm itself can confirm the whole tree.

**One issue found and left alone**: `Navbar.jsx` and `BottomNavigation.jsx` both label
themselves `aria-label="Main navigation"`, so the page has two navigation landmarks with the
same name. Giving the bottom bar a distinct label fixes it, but it changes the rendered
markup, so it belongs to Phase 6 (accessibility enhancements) rather than to this one.

### Phase 5 - Code Quality (Weeks 8-9)
1. Code duplication reduction
2. Refactoring for maintainability
3. Code organization improvements

**Verification**: All tests pass, functionality identical

**Scope agreed**: the backend cleanup in full, and the low-risk half of the frontend. The
frontend work that carries a real risk of changing behaviour was left out and is recorded below
under "Deliberately deferred". The three items of this phase are met as follows.

#### What was delivered - backend

1. **One place builds the "not found" message.** The string `"<Name> not found with id <id>"`
   was hand written in seven places across the services and the request validator. It is now
   built by one factory method, `ResourceNotFoundException.notFound(resourceName, id)`, and
   every message it produces is byte for byte what it was before. `BaseService.requireFound`
   and `RequestValidator` both use it, and `ProgressService` now extends `BaseService` rather
   than repeating the same lookup and throw.
2. **Field injection replaced by constructor injection.** The services and the controllers
   used `@Autowired` on a field, which hides the dependencies from the constructor and makes
   them untestable. Every service and controller now takes its collaborators as constructor
   arguments. Nothing about how they are wired at runtime changed: Spring still finds one
   candidate constructor and uses it.
3. **One place maps a model to its response object.** `CourseService`, `LessonService` and
   `UserService` each carried a private `toDto` method that the DTOs now carry themselves as
   `UserDto.from(user)`, `LessonDto.from(lesson)` and `CourseDto.from(course)`. The mapping
   logic is unchanged.
4. **One place resolves the signed-in user.** `ProgressController` had private `isAdmin` and
   `currentUserId` methods, and the next controller needing them would have copied them. They
   are now `CurrentUserProvider`, a component the controllers share.
5. **One place checks that a username and an email are free.** `AuthService.register` and
   `UserService.createUser` each checked the same two things. They are now
   `UniqueIdentifierChecker`, with two clearly named methods because the two callers did
   **not** agree: the sign up form has always matched the email case sensitively and the
   administration screen has always matched it without regard to case. Both behaviours are
   preserved, and `UniqueIdentifierCheckerTests` pins them down.
6. **The fully qualified names that were written out in the code are now imported.**
   `org.springframework.http.HttpMethod`, `java.util.Map`, `java.util.List`,
   `com.learningapp.model.UserRole` and `com.learningapp.exception.ResourceNotFoundException`
   were appearing in the middle of expressions and declarations. They are ordinary imports now.
7. **The DTOs and the exception keep their own concerns.** `LessonDto` and `UserDto` grew a
   static factory each, which is where the mapping belongs.

#### What was delivered - frontend

1. **The no-op error handlers are gone.** `coursesApi.js`, `lessonsApi.js` and `progressApi.js`
   wrapped every request in `try { ... } catch (error) { throw error; }`. The catch rethrew
   the very error it had caught, so it did nothing at all. Seventeen of these blocks are gone.
   The two API modules that were already written without them, `authApi.js` and `qaidaApi.js`,
   are the shape the other three now have.
2. **One place holds the email rule.** The sign up form and the password recovery form each
   carried their own copy of the same regular expression. It is now `isValidEmail` in
   `utils/validation.js`. The rule itself is unchanged, and the two forms still trim the value
   exactly where they trimmed it before.
3. **One place holds the unmount guard.** Four screens kept a local `active` flag, checked it
   before every state write, and cleared it in the cleanup function. That is now
   `useSafeEffect`, which hands the effect a function that tells it whether it is still
   running.
4. **One path reaches the authentication hook.** The hook lived in `context/AuthContext` and
   was also reachable through `hooks/useAuth.js`, so it could be imported under two names.
   The application now imports it from `context/AuthContext` everywhere, and `hooks/useAuth.js`
   remains as an alias so that nothing outside the application breaks.

#### Deliberately deferred

These three were part of the frontend scope and are **not** done. They are listed here so the
decision is on the record rather than lost.

- **F3 - the auth form markup as components.** The three auth forms share a panel, a field
  row and a submit button, but each of them diverges in a way that a shared component would
  have to be told about: `Login` has a special case for a 401 answer, `ForgotPassword` swaps
  the whole form for a success view, and `ResetPassword` takes its token from the query
  string. The shared markup would need as many knobs as it saves lines.
- **F4 - a `useFormSubmit` hook.** The four forms share the shape of a submit handler, but not
  its details: `Register` validates seven fields against each other, `Login` treats a 401
  specially, and the others each have their own message. The hook would have to take a
  validator, a message and an error mapper, which is the form handler written in a different
  place.
- **F7 - a generic CRUD helper over the API modules.** With the no-op handlers gone, each API
  module is five short functions of two or three lines. A generic helper would put an
  abstraction layer over code that is already this small, and the three modules do not have
  quite the same shape (`coursesApi` carries an `include` option, `progressApi` has a
  two-argument read). The duplication that is worth removing was the no-op handlers, and that
  is gone.

#### What was deliberately not changed

- **The "not found" messages that are not in the shape of the factory.** `Progress not found.`,
  `User not found.` and `User not found: <username>` are worded differently from
  `<Name> not found with id <id>`. Making them consistent would change the text that clients
  receive, which is an API contract change and belongs to Phase 7.
- **`MessageResponse` lives in the `controller` package** although it is a response body
  rather than a controller. Moving it is a package change with no effect on behaviour, and it
  would have to be done in the same commit as any change to its callers.
- **The duplicate `aria-label="Main navigation"`** on `Navbar.jsx` and `BottomNavigation.jsx`,
  which was found during Phase 4 and is a Phase 6 item.

#### Verification

- **Backend**: 205 tests pass, 0 failures, 0 errors (`mvn -o test` in `backend/`). This is the
  198 tests of Phase 4 plus the 6 new `UniqueIdentifierCheckerTests` and the one new
  signature tampering test described below. The four `UserServiceUnitTests` that cover the
  uniqueness guards were re-pointed at the checker, because that is where the guard now lives;
  the guard itself is covered by the new tests.
- **Frontend**: 116 tests pass, 0 failures (`npx jest` in `frontend/`). This is the 103 tests
  of Phase 4 plus 5 for `useSafeEffect` and 8 for the email rule, less the one that moved.
- **The frontend still builds**: `npm run build` in `frontend/` produces the same bundle shape
  as before.
- **No API contract, database behaviour, UI behaviour, routing, authentication flow or
  business logic changed.** The only behaviour that moved is the location of a check that
  was already there, and of the mapping of a model to its response object, which was already
  there.

#### One flaky test found and fixed

`SecurityTestingTests.aTokenWhosePayloadWasAlteredIsRejected` failed about one time in eleven.
It was a test from Phase 4, and this phase did not cause it; it was found by running the suite
repeatedly rather than once.

The test altered the token by flipping its **last** character, and expected the token to stop
verifying. A 32 byte HMAC-SHA256 signature is 43 base64url characters long, and the last of
them carries only four meaningful bits — the other two are padding. The signature's last
character is only ever `'8'` or `'A'`:

- `'8'` became `'A'`. The four meaningful bits went from `1111` to `0000`, so the signature
  bytes changed, the token stopped verifying, and the endpoint answered `401` as expected.
- `'A'` became `'B'`. The four meaningful bits stayed `0000`, so **the signature bytes were
  identical**, the forged token still verified, and the endpoint answered `200`.

Measured over a thousand freshly signed tokens, the last character was `'A'` 92 times, so the
test failed about 9.2% of the time.

The test now alters the **payload**, which is what its name says it does: the subject is
changed and the signature is left alone, so the token still looks well formed but the signature
no longer covers it. A second test was added for the signature itself, which changes a
character in the **middle** of the signature, where all six bits are meaningful and the bytes
therefore always change. The class was then run eight times in a row and passed every time.

Nothing about the server changed: the tampering was always rejected in the end, the test was
simply asserting it in a way that did not hold every time.

### Phase 6 - Frontend (Weeks 10-11) — DONE 2026-10-22
1. Responsive design improvements
2. Lazy loading implementation
3. Accessibility enhancements
4. State management improvements

**Verification**: All user interfaces work identically

**Scope agreed**: all four items of this phase.

#### What was delivered - responsive design

1. **The course list had no styles at all.** `.course-list` and `.course-card` were
   referenced by `dashboard.css` but were never defined anywhere in the project, so the
   list stretched out to the full width of the page, the cards had no border or
   background, and the "Enroll Now" button ran to the edge of the viewport on a narrow
   screen. `src/components/courses/courses.css` now gives the list a responsive grid
   (`repeat(auto-fill, minmax(280px, 1fr))`), gives the cards their own border,
   background and spacing, and gives the button a minimum height of 36px so it is a
   comfortable target to press.
2. **The navigation bar and the course list share the same bottom padding.** The
   screens that sit above the fixed bottom bar already carried
   `padding-bottom: calc(104px + env(safe-area-inset-bottom))`, and the new course list
   styles follow the same rule, so no screen hides its last row of content behind the
   bar.

#### What was delivered - lazy loading

1. **Thirteen route screens are now fetched the first time their route is visited.**
   They are loaded with `React.lazy` and rendered inside a single `Suspense` boundary
   in `src/routes/AppRoutes.jsx`. The home page and the layout pieces (the navigation
   bar, the protected-route wrapper, the shared section page) stay in the main bundle
   on purpose: they are on almost every screen, so splitting them off would only add a
   round trip, and the home page is the first thing a visitor sees, so a loading
   spinner in place of it would be a regression rather than an improvement.
2. **The loading placeholder is `RouteFallback`**, a component that says "Loading…"
   with `aria-live="polite"`, uses the same `auth-loading` class as the other loading
   states the application already had, and carries the `main-content` id, so the
   skip link never points at nothing.
3. **The navigation bar sits outside the loading boundary**, so it stays on screen
   while a screen is being fetched instead of the whole page going blank.

The split was measured rather than assumed. The eager build was 213.00 KiB
(66.66 KiB gzipped) in a single chunk; the lazy build is 194.15 KiB (63.02 KiB
gzipped) in the main chunk plus fourteen route chunks, the largest of which is
`AdminQaidaPage` at 7.41 KiB. The 19 KiB that came out of the main chunk is exactly
the code of the thirteen screens that are no longer in it.

#### What was delivered - accessibility

1. **A skip link.** `Navbar` now renders `<a class="skip-link" href="#main-content">`
   as the first element in the tab order. It is positioned off-screen and slides into
   view when it takes focus, so it does not disturb the layout.
2. **The skip link has somewhere to land.** Every screen's `<main>` element now
   carries `id="main-content"` and `tabIndex={-1}`. The `tabIndex` matters: a
   fragment link only moves the keyboard focus when the target can take focus, so
   without it the link would scroll the page but leave the keyboard where it was.
   The `main-content` id was added to the home page, about page, profile page, lesson
   player, learn page, both Noorani Qaida pages, the dashboard, the admin page, the
   shared section page and the four authentication screens.
3. **The two navigation bars are now distinguishable.** Both carried
   `aria-label="Main navigation"`, which left a screen reader user with two
   identically named landmarks and no way to tell them apart. The top bar is now
   "Top navigation" and the bottom bar is "Bottom navigation". This is the item that
   Phase 4 found and Phase 5 recorded as deferred.
4. **Every interactive element has a visible focus ring.** The application's controls
   draw their own borders and backgrounds, and the two form styles set `outline: 0`,
   so a keyboard user had no way of telling which control was focused. A global
   `:focus-visible` rule in `src/index.css` puts a 2px ring back on every link,
   button, input, select and textarea, and `:focus-visible` keeps it out of the way of
   a mouse click, where the ring is only noise.
5. **Two text colours were raised to the WCAG AA threshold.** The contrast ratios
   were measured, not eyeballed:
   - the inactive bottom-navigation tab label was `#777187`, 3.87:1 against the bar;
     it is now `#918aa0`, 5.46:1;
   - the dashboard task count was `#8f899f`, 3.85:1 against the task card; it is now
     `#a29cb0`, 4.89:1.

   WCAG AA asks for 4.5:1 on text of this size. The colours that already passed were
   left alone. The two changed values are recorded in a comment next to the rule, and
   `src/components/common/contrastCheck.test.js` holds the measurements as a test.

#### What was delivered - state management

1. **Four screens now keep their state in a reducer instead of in separate
   `useState` calls.** In each of them the values describe one situation rather than
   several independent ones, and separate calls allowed those values to drift apart:

   | Screen | Before | Now |
   | --- | --- | --- |
   | `CourseList` | `courses`, `loading`, `error` | one reducer |
   | `NooraniQaidaPage` | `section`, `lessons`, `loading`, `error` | one reducer |
   | `QaidaLessonPage` | `lesson`, `loading`, `error` | one reducer |
   | `AdminQaidaPage` | nine values across two forms and two lists | one reducer |

   The reducer makes it impossible for the screens to show an error next to a stale
   list of lessons, which is what the separate calls allowed. `AdminQaidaPage` was the
   clearest case: which section is selected decides which lessons are shown, and
   whether a section is being edited decides what the section form holds, and nine
   independent values let those two drift apart.
2. **The selection rule of the admin screen is preserved exactly.** When the section
   list is refreshed, the previously selected section stays selected if it is still
   there, the section that was just saved is selected if one was given, and the first
   section is selected otherwise. That rule now lives in one branch of the reducer,
   and `AdminQaidaPage.reducer.test.jsx` pins it down.
3. **A dead `.finally()` block was removed** from `NooraniQaidaPage`. It ran after a
   `setLoading(false)` that had already been dispatched, so it did nothing; the
   reducer owns the loading flag now.

The plan's suggestion of React Hook Form was not taken. It is a new dependency, and
the four forms diverge in a way that a generic form library would have to be told
about: `Register` validates seven fields against each other, `Login` treats a 401
specially, and each form has its own message. The reducer achieves the goal the
phase asks for — one place that decides the state of the screen — without changing
what the forms do.

#### The one change that touched the test setup

`React.lazy` needs a dynamic `import()`, and Jest runs the tests as CommonJS, where
Node refuses to evaluate a dynamic import without `--experimental-vm-modules`. Rather
than adding a dependency, `src/babel.config.js` grew a small inline Babel plugin
that lowers the expression into a promise around a plain `require`. It follows the
pattern the file already used for `import.meta.env`, and it is inert outside the
`test` environment, so the production build is untouched.

#### Verification

- **Frontend**: 167 tests pass, 0 failures (`npx jest` in `frontend/`). This is the 116
  tests of Phase 5 plus 51 new ones, in eight new files:
  `AppRoutes.lazy.test.jsx` (4) for the lazy route loading, `RouteFallback.test.jsx` (4)
  for the loading placeholder, `Accessibility.test.jsx` (7) for the skip link and the
  landmarks, `contrastCheck.test.js` (7) for the contrast measurements,
  `CourseList.reducer.test.jsx` (4), `NooraniQaidaPage.reducer.test.jsx` (5),
  `QaidaLessonPage.reducer.test.jsx` (5) and `AdminQaidaPage.reducer.test.jsx` (15)
  for the reducers. The suite was run eight times in a row and passed every time.
- **The frontend still builds**: `npm run build` in `frontend/` produces the main
  chunk plus fourteen route chunks, as described above.
- **Backend**: 205 tests pass, 0 failures, 0 errors (`mvn -o test` in `backend/`). The
  backend was not touched by this phase.
- **No API contract, database behaviour, UI behaviour, routing, authentication flow or
  business logic changed.** Every screen renders what it rendered before; the only
  differences are that a screen now arrives a moment later, that the keyboard can
  skip over the navigation bar, and that the state of a screen is decided in one
  place rather than in several.

#### One flaky test found and fixed

`AppRoutes.test.jsx` failed about one run in ten with
`Unable to find an element with the text: probe/Today`. It did not reproduce in eight
isolated runs, which is what made it worth chasing.

The cause was the timing of the lazy import, not the assertion. `findByRole` waits for
an element, but its default timeout is one second, and resolving a lazy import has to
go through the module registry — the first resolution of a given module is the
slowest one, and the full suite runs every test file at once. The assertions that
waited for a lazily loaded screen were given a five second timeout instead, and the
thirteen that needed it were changed from the synchronous `getByRole` to the
asynchronous `findByRole`, which is what a lazily loaded screen needs anyway.

### Phase 7 - Operations (Weeks 12-13)
1. Centralized configuration setup
2. Structured logging implementation
3. Monitoring and metrics setup
4. Automated deployment pipeline

**Verification**: All operational aspects work as before or better

## 12. Before/After Checklist

### Before Each Change:
- [ ] Understand current behavior
- [ ] Document current state
- [ ] Create backup/rollback plan
- [ ] Identify test scenarios
- [ ] Get approval

### After Each Change:
- [ ] All existing tests pass
- [ ] Manual testing of affected functionality
- [ ] API contracts unchanged
- [ ] Database behavior preserved
- [ ] User experience identical
- [ ] Security requirements met
- [ ] Documentation updated

### Overall Project Status:
- [ ] All existing functionality preserved
- [ ] All existing APIs unchanged
- [ ] All existing database schemas maintained (or migrated safely)
- [ ] All existing user experiences identical
- [ ] All existing authentication flows work
- [ ] All existing authorization rules enforced
- [ ] No regressions introduced

## 13. Final Recommendation

**Safest Implementation Order**:

1. **Security fixes first** - Critical vulnerabilities must be addressed first
2. **Data integrity resolution** - Fix schema inconsistencies that could cause data issues
3. **Backend improvements** - Code quality and maintainability
4. **Testing implementation** - Ensure reliability before making changes
5. **Frontend improvements** - User experience enhancements
6. **Operations setup** - Better operational practices

This order minimizes risk by:
- Addressing security issues first
- Ensuring data integrity before making code changes
- Establishing testing coverage before refactoring
- Improving user experience last
- Setting up operations last

Each phase builds on the previous one, creating a solid foundation for subsequent improvements while maintaining 100% backward compatibility throughout the entire process.

---

**Summary**: The recommended implementation order is **Security → Data Integrity → Backend → Testing → Frontend → Operations**. This approach addresses the most critical issues first while maintaining complete backward compatibility throughout the entire transformation process.