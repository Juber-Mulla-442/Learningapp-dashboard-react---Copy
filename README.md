# Learning Application

This project is a learning application built using Java Spring Boot for the backend and React for the frontend. It provides a platform for users to register, log in, and access various courses and lessons.

## Project Structure

The project is structured into two main parts: the backend and the frontend.

### Backend

The backend is developed using Spring Boot and is responsible for handling business logic, data management, and API endpoints. The structure is as follows:

- **src/main/java/com/learningapp**: Contains the main application code.
  - **config**: Security configurations.
  - **controller**: REST API controllers for handling requests.
  - **dto**: Data Transfer Objects for communication between client and server.
  - **exception**: Custom exceptions and global exception handling.
  - **model**: Entity classes representing the database structure.
  - **repository**: Interfaces for database operations.
  - **security**: Security-related classes for JWT authentication.
  - **service**: Business logic for various functionalities.
- **src/main/resources**: Contains configuration files and database migration scripts.
- **src/test/java/com/learningapp**: Contains test cases for the application.
- **pom.xml**: Maven configuration file for dependencies and build settings.
- **.env.example**: Example environment variables for configuration.

### Frontend

The frontend is developed using React and provides a user interface for interacting with the backend. The structure is as follows:

- **public**: Contains static files like `robots.txt`.
- **src**: Contains the main application code.
  - **api**: API calls related to authentication, courses, lessons, and progress tracking.
  - **components**: Reusable components for the application.
  - **context**: Context API for managing global state.
  - **hooks**: Custom hooks for reusable logic.
  - **pages**: Different pages of the application.
  - **routes**: Application routing configuration.
  - **styles**: Global styles for the application.
  - **App.jsx**: Main application component.
  - **main.jsx**: Entry point for the React application.
- **.env.example**: Example environment variables for configuration.
- **index.html**: Main HTML file for the React application.
- **package.json**: npm configuration file for dependencies and scripts.
- **vite.config.js**: Configuration for Vite, the build tool.

## Getting Started

To get started with the application, follow these steps:

1. Clone the repository.
2. Navigate to the `backend` directory and run `mvn spring-boot:run` to start the backend server.
3. Navigate to the `frontend` directory and run `npm install` followed by `npm run dev` to start the frontend development server.
4. Access the application in your web browser at `http://localhost:3000`.

## Contributing

Contributions are welcome! Please open an issue or submit a pull request for any improvements or bug fixes.

## License

This project is licensed under the MIT License. See the LICENSE file for details.