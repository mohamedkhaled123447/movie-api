# Movie API

A Spring Boot application that provides movie management capabilities with integration to the OMDB API. The application features role-based access control with separate dashboards for administrators and regular users.

## Table of Contents

- [Features](#features)
- [Technologies Used](#technologies-used)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Setup Instructions](#setup-instructions)
  - [Database Setup](#database-setup)
  - [Environment Configuration](#environment-configuration)
  - [Building the Application](#building-the-application)
- [Running the Application](#running-the-application)
  - [Development Mode](#development-mode)
  - [Production Mode](#production-mode)
- [API Documentation](#api-documentation)
  - [Authentication Endpoints](#authentication-endpoints)
  - [Admin Endpoints](#admin-endpoints)
  - [User Endpoints](#user-endpoints)
  - [Rating Endpoints](#rating-endpoints)
- [Usage Examples](#usage-examples)
  - [Admin Workflow](#admin-workflow)
  - [User Workflow](#user-workflow)
- [Configuration](#configuration)
- [Security](#security)
- [Database Schema](#database-schema)
- [Testing](#testing)
- [Deployment](#deployment)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)

## Features

### Admin Dashboard
- Secure JWT-based authentication
- Search movies from OMDB API
- Add/remove individual movies to the local database
- Batch add/remove movies functionality
- Full pagination support for search results

### Regular User Dashboard
- Secure JWT-based authentication
- View all movies added by administrators
- Search movies by title
- View detailed information for each movie
- Rate movies on a 1-10 scale
- Pagination support for movie listings

## Technologies Used

- **Spring Boot 3.5.5**
- **Spring Security** - JWT-based authentication
- **Spring Data JPA** - Database operations
- **PostgreSQL** - Primary database
- **Maven** - Dependency management
- **Lombok** - Boilerplate code reduction
- **MapStruct** - Object mapping
- **Hibernate** - ORM framework
- **JUnit 5** - Testing framework
- **REST API** - Web service architecture

## Architecture

The application follows a layered architecture pattern:

```
┌─────────────────────────────────────────────┐
│              Presentation Layer             │
│  (Controllers - REST Endpoints)             │
├─────────────────────────────────────────────┤
│              Service Layer                  │
│  (Business Logic)                           │
├─────────────────────────────────────────────┤
│              Repository Layer               │
│  (Data Access)                              │
├─────────────────────────────────────────────┤
│              Entity Layer                   │
│  (Data Models)                              │
└─────────────────────────────────────────────┘
```

Additional components:
- **DTOs**: Data Transfer Objects for API communication
- **Mappers**: MapStruct mappers for entity-DTO conversion
- **Security**: JWT-based authentication and authorization
- **Configuration**: Externalized configuration properties
- **Exception Handling**: Global exception handler

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
- **Maven 3.6** or higher
- **PostgreSQL 12** or higher
- **OMDB API Key** (free at https://www.omdbapi.com/apikey.aspx)

## Setup Instructions

### Database Setup

1. Install PostgreSQL if not already installed
2. Create a new database:
   ```sql
   CREATE DATABASE movie_api;
   ```
3. Create a database user (optional but recommended):
   ```sql
   CREATE USER movie_user WITH PASSWORD 'movie_password';
   GRANT ALL PRIVILEGES ON DATABASE movie_api TO movie_user;
   ```

### Environment Configuration

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd movie-api
   ```

2. Configure the application properties in `src/main/resources/application.properties`:
   ```properties
   # Database configuration
   spring.datasource.url=jdbc:postgresql://localhost:5432/movie_api
   spring.datasource.username=movie_user
   spring.datasource.password=movie_password
   
   # JWT configuration
   jwt.secret=your-secure-jwt-secret-here
   
   # OMDB API configuration
   omdb.api.url=https://www.omdbapi.com/
   omdb.api.key=your-omdb-api-key
   
   # CORS configuration
   cors.allowed-origins=http://localhost:4200
   cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS,PATCH
   ```

### Building the Application

1. Navigate to the project root directory
2. Build the project using Maven:
   ```bash
   mvn clean package
   ```

This will create an executable JAR file in the `target` directory.

## Running the Application

### Development Mode

To run the application in development mode:

```bash
mvn spring-boot:run
```

Or run the JAR file directly:
```bash
java -jar target/movie-api-0.0.1-SNAPSHOT.jar
```

### Production Mode

For production deployment, ensure all environment variables are properly set:

```bash
java -jar target/movie-api-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod \
  --spring.datasource.url=$DATABASE_URL \
  --spring.datasource.username=$DATABASE_USERNAME \
  --spring.datasource.password=$DATABASE_PASSWORD \
  --jwt.secret=$JWT_SECRET \
  --omdb.api.key=$OMDB_API_KEY
```

The application will start on port 8080 by default. You can change this by adding:
```bash
--server.port=9090
```

## API Documentation

### Authentication Endpoints

#### User Login
```http
POST /api/v1/auth/login
```

**Request Body:**
```json
{
  "username": "user",
  "password": "1234"
}
```

**Response:**
```json
{
  "jwt": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### User Registration
```http
POST /api/v1/auth/register
```

**Request Body:**
```json
{
  "username": "newuser",
  "password": "securepassword"
}
```

**Response:**
```json
{
  "username": "newuser"
}
```

### Admin Endpoints

All admin endpoints require the `ADMIN` role and a valid JWT token in the Authorization header.

#### Search OMDB Movies
```http
GET /api/movies/omdb/search?query={search_term}&page={page_number}&size={page_size}
Authorization: Bearer {jwt_token}
```

**Response:**
```json
{
  "content": [
    {
      "id": null,
      "title": "Movie Title",
      "year": "2023",
      "imdbID": "tt1234567",
      "type": "movie",
      "poster": "https://..."
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 100,
  "totalPages": 10
}
```

#### Add Single Movie to Database
```http
POST /api/movies
Authorization: Bearer {jwt_token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Movie Title",
  "year": "2023",
  "imdbID": "tt1234567",
  "type": "movie",
  "poster": "https://..."
}
```

#### Add Multiple Movies to Database (Batch)
```http
POST /api/movies/batch-add
Authorization: Bearer {jwt_token}
Content-Type: application/json
```

**Request Body:**
```json
[
  {
    "title": "Movie 1",
    "year": "2023",
    "imdbID": "tt1234567",
    "type": "movie",
    "poster": "https://..."
  },
  {
    "title": "Movie 2",
    "year": "2022",
    "imdbID": "tt7654321",
    "type": "movie",
    "poster": "https://..."
  }
]
```

#### Remove Single Movie from Database
```http
DELETE /api/movies/{movie_id}
Authorization: Bearer {jwt_token}
```

#### Remove Multiple Movies from Database (Batch)
```http
POST /api/movies/batch-delete
Authorization: Bearer {jwt_token}
Content-Type: application/json
```

**Request Body:**
```json
[1, 2, 3, 4, 5]
```

### User Endpoints

All user endpoints require authentication with a valid JWT token.

#### Get All Movies (with Pagination)
```http
GET /api/movies?page={page_number}&size={page_size}
Authorization: Bearer {jwt_token}
```

**Response:**
```json
{
  "content": [
    {
      "movie": {
        "id": 1,
        "title": "Movie Title",
        "year": "2023",
        "imdbID": "tt1234567",
        "type": "movie",
        "poster": "https://..."
      },
      "avgRating": 8.5
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 50,
  "totalPages": 5
}
```

#### Search Movies by Title
```http
GET /api/movies/search?title={search_term}&page={page_number}&size={page_size}
Authorization: Bearer {jwt_token}
```

#### Get Movie Details
```http
GET /api/movies/{movie_id}
Authorization: Bearer {jwt_token}
```

**Response:**
```json
{
  "id": 1,
  "title": "Movie Title",
  "year": "2023",
  "imdbID": "tt1234567",
  "type": "movie",
  "poster": "https://..."
}
```

### Rating Endpoints

#### Add Rating to Movie
```http
POST /api/ratings
Authorization: Bearer {jwt_token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "rating": 8,
  "userId": 1,
  "movieId": 1
}
```

**Response:**
```json
{
  "id": 1,
  "rating": 8,
  "userId": 1,
  "movieId": 1
}
```

#### Get Ratings for Movie
```http
GET /api/ratings/movie/{movie_id}
Authorization: Bearer {jwt_token}
```

**Response:**
```json
[
  {
    "id": 1,
    "rating": 8,
    "userId": 1,
    "movieId": 1
  },
  {
    "id": 2,
    "rating": 9,
    "userId": 2,
    "movieId": 1
  }
]
```

## Usage Examples

### Admin Workflow

1. **Login as Admin:**
   ```bash
   curl -X POST http://localhost:8080/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"1234"}'
   ```

2. **Search for Movies:**
   ```bash
   curl -X GET "http://localhost:8080/api/movies/omdb/search?query=avengers&page=0&size=5" \
     -H "Authorization: Bearer {your_jwt_token}"
   ```

3. **Add a Movie:**
   ```bash
   curl -X POST http://localhost:8080/api/movies \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer {your_jwt_token}" \
     -d '{
       "title": "Avengers: Endgame",
       "year": "2019",
       "imdbID": "tt4154796",
       "type": "movie",
       "poster": "https://m.media-amazon.com/images/M/MV5BMTc5MDE2ODcwNV5BMl5BanBnXkFtZTgwMzI2NzQ2NzM@._V1_SX300.jpg"
     }'
   ```

### User Workflow

1. **Login as User:**
   ```bash
   curl -X POST http://localhost:8080/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"user","password":"1234"}'
   ```

2. **View All Movies:**
   ```bash
   curl -X GET "http://localhost:8080/api/movies?page=0&size=10" \
     -H "Authorization: Bearer {your_jwt_token}"
   ```

3. **Search for Movies:**
   ```bash
   curl -X GET "http://localhost:8080/api/movies/search?title=avengers&page=0&size=10" \
     -H "Authorization: Bearer {your_jwt_token}"
   ```

4. **View Movie Details:**
   ```bash
   curl -X GET http://localhost:8080/api/movies/1 \
     -H "Authorization: Bearer {your_jwt_token}"
   ```

5. **Rate a Movie:**
   ```bash
   curl -X POST http://localhost:8080/api/ratings \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer {your_jwt_token}" \
     -d '{
       "rating": 9,
       "userId": 2,
       "movieId": 1
     }'
   ```

## Configuration

The application can be configured through the `application.properties` file:

### Database Configuration
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/movie_api
spring.datasource.username=movie_user
spring.datasource.password=movie_password
spring.datasource.driver-class-name=org.postgresql.Driver
```

### JPA/Hibernate Configuration
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### Security Configuration
```properties
jwt.secret=your-secure-jwt-secret-here
jwt.expiration=1800000
```

### External API Configuration
```properties
omdb.api.url=https://www.omdbapi.com/
omdb.api.key=your-omdb-api-key
```

### CORS Configuration
```properties
cors.allowed-origins=http://localhost:4200
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS,PATCH
```

### Server Configuration
```properties
server.port=8080
spring.application.name=movie-api
```

## Security

### Authentication
The application uses JWT (JSON Web Tokens) for authentication:
- Tokens are signed using HMAC SHA-256 algorithm
- Default token expiration is 30 minutes
- Passwords are hashed using BCrypt

### Authorization
Role-based access control is implemented:
- **USER**: Can view movies and add ratings
- **ADMIN**: Can perform all USER actions plus add/remove movies

### Best Practices Implemented
- Passwords are never stored in plain text
- JWT secrets are configurable
- API keys are externalized
- Role-based endpoint protection
- Input validation on all endpoints

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);
```

### Roles Table
```sql
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL
);
```

### User_Roles Table (Many-to-Many)
```sql
CREATE TABLE user_roles (
    user_id BIGINT REFERENCES users(id),
    role_id BIGINT REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);
```

### Movies Table
```sql
CREATE TABLE movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255),
    year VARCHAR(255),
    imdb_id VARCHAR(255),
    type VARCHAR(255),
    poster TEXT
);
```

### Ratings Table
```sql
CREATE TABLE ratings (
    id BIGSERIAL PRIMARY KEY,
    rating INTEGER,
    user_id BIGINT REFERENCES users(id),
    movie_id BIGINT REFERENCES movies(id),
    UNIQUE(user_id, movie_id)
);
```

## Testing

### Running Unit Tests
```bash
mvn test
```

### Running Integration Tests
```bash
mvn verify
```

### Test Coverage
The application includes:
- Unit tests for services
- Integration tests for controllers
- Security tests for authorization
- Repository tests for data access

## Deployment

### Building for Production
```bash
mvn clean package -Pprod
```

### Environment Variables
For production deployment, set these environment variables:
```bash
export DATABASE_URL=jdbc:postgresql://your-db-host:5432/movie_api
export DATABASE_USERNAME=your_db_username
export DATABASE_PASSWORD=your_db_password
export JWT_SECRET=your_production_jwt_secret
export OMDB_API_KEY=your_production_omdb_api_key
```

### Docker Deployment (Optional)
Create a `Dockerfile`:
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/movie-api-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:
```bash
docker build -t movie-api .
docker run -p 8080:8080 movie-api
```

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check database URL, username, and password in `application.properties`
   - Ensure PostgreSQL is running
   - Verify database and user exist

2. **JWT Secret Too Short**
   - Ensure JWT secret is at least 256 bits (32 characters)
   - Use a secure random string generator

3. **OMDB API Requests Failing**
   - Verify API key is correct
   - Check if you've exceeded the daily request limit
   - Ensure the API endpoint is accessible

4. **Permission Denied Errors**
   - Verify user roles in the database
   - Check that the user has the required role for the operation

### Logging

The application uses SLF4J with Logback for logging. Logs can be found in:
- Console output during development
- Configurable file output in production

To increase logging verbosity, add to `application.properties`:
```properties
logging.level.org.example.movieapi=DEBUG
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Code Style
- Follow standard Java naming conventions
- Use Lombok to reduce boilerplate code
- Write unit tests for new functionality
- Document public methods with Javadoc

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

**Note**: This application comes with default users for testing:
- Username: `user`, Password: `1234` (USER role)
- Username: `admin`, Password: `1234` (ADMIN role)

For production use, ensure to:
1. Change default passwords
2. Use a strong JWT secret
3. Secure your database
4. Use HTTPS in production