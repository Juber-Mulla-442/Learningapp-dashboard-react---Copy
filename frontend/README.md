# Frontend Learning Application

This is the frontend part of the Learning Application built using React. The application interacts with a Spring Boot backend to provide a seamless learning experience.

## Project Structure

- **public/**: Contains static files.
  - **robots.txt**: Instructions for web crawlers.

- **src/**: Contains the source code for the application.
  - **api/**: Contains API calls related to authentication, courses, lessons, and progress tracking.
  - **components/**: Contains reusable components for the application.
    - **common/**: Common components like Navbar and ProtectedRoute.
    - **courses/**: Components related to courses.
    - **lessons/**: Components related to lessons.
  - **context/**: Contains context providers for managing global state.
  - **hooks/**: Custom hooks for reusable logic.
  - **pages/**: Contains different pages of the application.
  - **routes/**: Defines application routes.
  - **styles/**: Contains global styles.
  - **App.jsx**: Main application component.
  - **main.jsx**: Entry point for the React application.

## Getting Started

1. **Clone the repository**:
   ```
   git clone <repository-url>
   ```

2. **Navigate to the frontend directory**:
   ```
   cd frontend
   ```

3. **Install dependencies**:
   ```
   npm install
   ```

4. **Run the application**:
   ```
   npm run dev
   ```

## Environment Variables

Create a `.env` file in the frontend directory based on the `.env.example` file to configure environment variables.

## Contributing

Feel free to submit issues or pull requests for improvements or bug fixes.

## License

This project is licensed under the MIT License.