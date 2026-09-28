# Learning Application Backend Documentation

## Overview
This is the backend for the Learning Application, built using Java Spring Boot. The backend provides RESTful APIs for managing users, courses, lessons, and tracking progress.

## Project Structure
```
backend
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── learningapp
│   │   │           ├── config
│   │   │           ├── controller
│   │   │           ├── dto
│   │   │           ├── exception
│   │   │           ├── model
│   │   │           ├── repository
│   │   │           ├── security
│   │   │           └── service
│   │   └── resources
│   │       └── db
│   └── test
├── pom.xml
└── .env.example
```

## Technologies Used
- Java 11+
- Spring Boot
- Maven
- JPA/Hibernate
- MySQL (or any other database of your choice)

## Getting Started
1. Clone the repository:
   ```
   git clone <repository-url>
   ```
2. Navigate to the backend directory:
   ```
   cd backend
   ```
3. Install dependencies:
   ```
   mvn install
   ```
4. Configure your database settings in `src/main/resources/application.yml`.
5. Run the application:
   ```
   mvn spring-boot:run
   ```

## API Endpoints
- **Authentication**
  - POST `/api/auth/login`
  - POST `/api/auth/register`

- **Courses**
  - GET `/api/courses`
  - POST `/api/courses`
  - GET `/api/courses/{id}`
  - PUT `/api/courses/{id}`
  - DELETE `/api/courses/{id}`

- **Lessons**
  - GET `/api/lessons`
  - POST `/api/lessons`
  - GET `/api/lessons/{id}`
  - PUT `/api/lessons/{id}`
  - DELETE `/api/lessons/{id}`

- **Progress**
  - GET `/api/progress`
  - POST `/api/progress`
  - GET `/api/progress/{userId}`

- **Users**
  - GET `/api/users`
  - GET `/api/users/{id}`

## Testing
To run the tests, use the following command:
```
mvn test
```

## Environment Variables
Refer to `.env.example` for the required environment variables.

## License
This project is licensed under the MIT License - see the LICENSE file for details.