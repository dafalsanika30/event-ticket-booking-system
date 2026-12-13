# Event Ticket Booking System

A full-stack Event Ticket Booking System that allows customers to discover events, book tickets, and manage their bookings. Administrators can manage events, monitor seat availability, and control event capacity.

## Features

### Customer Features

- User registration and login.
- Secure authentication using JWT.
- Browse upcoming events.
- Search and filter events.
- View event details, venue, date, time, and ticket price.
- Select ticket quantity and book tickets.
- View personal booking history.
- Cancel bookings when cancellation is permitted.
- View updated seat availability.

### Administrator Features

- Admin dashboard with event statistics.
- Create new events.
- Update existing event details.
- Delete events when permitted by booking history.
- Add seats to existing events.
- Monitor total seats and available seats.

## Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- JWT Authentication
- Maven

### Frontend

- React
- Vite
- Tailwind CSS
- Axios
- React Router

### Testing

- JUnit 5
- Mockito
- Spring Boot Test
- MySQL integration testing

---

## System Architecture

The Event Ticket Booking System follows a client-server architecture with a React frontend, Spring Boot REST API backend, and MySQL database.

### Architecture Overview

```text
       Customer / Administrator
                 |
                 v
          React Frontend
       (Vite + Tailwind CSS)
                 |
                 | HTTP Requests (Axios)
                 | JWT Authentication
                 v
       Spring Boot REST API
                 |
        ---------------------
        |         |         |
     Controller Service  Security
        |         |         |
        ---------------------
                 |
                 v
          Spring Data JPA
             Hibernate
                 |
                 v
            MySQL Database
```

### Architecture Components

- **Frontend:** React handles the user interface, routing, forms, authentication state, and API communication.
- **Backend:** Spring Boot provides REST APIs and handles application business logic.
- **Security:** Spring Security and JWT provide authentication and role-based authorization for CUSTOMER and ADMIN users.
- **Persistence:** Spring Data JPA and Hibernate manage database operations.
- **Database:** MySQL stores user accounts, events, and booking records.

The backend is responsible for validating bookings, checking seat availability, managing cancellations, and maintaining data consistency. The frontend communicates with the backend through REST APIs.

## Project Structure

The project is organized into separate backend and frontend applications within a single repository.

```text
EventManagementApp/
│
├── booking-api/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/incubyte/booking/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   └── service/
│   │   │   └── resources/
│   │   │       └── application.properties.example
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── prompts/
│   └── ChatGPT/
│
├── screenshots/
│
├── README.md
└── .gitignore
```

### Backend Layer Responsibilities

- **Controller:** Handles incoming HTTP requests and returns API responses.
- **Service:** Contains business logic and application operations.
- **Repository:** Communicates with the database using Spring Data JPA.
- **Entity:** Represents database tables.
- **DTO:** Transfers request and response data between the frontend and backend.
- **Security:** Handles JWT authentication and role-based access control.
- **Exception:** Provides centralized exception handling.
- **Config:** Contains application configuration such as security and CORS.

---

## Database Design

The application uses MySQL as its relational database. The database name is `event_booking_db`.

### Database Tables

#### 1. Users

Stores registered customer and administrator information.

| Column | Description |
|---|---|
| id | Primary key |
| name | User's full name |
| email | Unique email address |
| password | Encrypted password |
| role | CUSTOMER or ADMIN |
| created_at | Account creation timestamp |

#### 2. Events

Stores information about events available for booking.

| Column | Description |
|---|---|
| id | Primary key |
| event_code | Unique event code |
| name | Event name |
| description | Event description |
| venue | Event location |
| category | Event category |
| event_date | Date and time of event |
| ticket_price | Price per ticket |
| total_seats | Total event capacity |
| available_seats | Remaining seats |

#### 3. Bookings

Stores customer booking information.

| Column | Description |
|---|---|
| id | Primary key |
| user_id | Foreign key referencing Users |
| event_id | Foreign key referencing Events |
| tickets | Number of tickets booked |
| total_price | Total booking amount |
| booked_at | Booking timestamp |
| status | CONFIRMED or CANCELLED |

### Relationships

- One user can have multiple bookings.
- One event can have multiple bookings.
- Each booking belongs to one user and one event.

### Booking and Seat Management

- Booking requests are validated on the backend.
- Available seats are updated when a booking succeeds.
- Transactions and pessimistic locking help prevent concurrent bookings from exceeding available capacity.
- Cancellation restores the booked seats.
- Cancelled booking records are retained for booking history.

---

## API Documentation

Base URL:

```text
http://localhost:8080/api
```

All protected endpoints require a JWT access token in the Authorization header:

```text
Authorization: Bearer <accessToken>
```

### Authentication APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/auth/register` | Register a new user | Public |
| POST | `/auth/login` | Authenticate a user | Public |

### Event APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/events` | Get upcoming events | Authenticated |
| GET | `/events/search` | Search and filter events | Authenticated |
| POST | `/events` | Create an event | ADMIN |
| PUT | `/events/{id}` | Update an event | ADMIN |
| DELETE | `/events/{id}` | Delete an event | ADMIN |
| POST | `/events/{id}/add-seats` | Add seats to an event | ADMIN |

### Booking APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/events/{id}/book` | Book event tickets | Authenticated |
| GET | `/bookings/me` | View logged-in user's bookings | Authenticated |
| POST | `/bookings/{id}/cancel` | Cancel a booking | Authenticated |

### Booking Request Example

**POST** `/events/1/book`

```json
{
  "tickets": 2
}
```

The backend validates ticket quantity and availability before confirming the booking.

### Authentication and Authorization

- Public users can register and log in.
- New registrations receive the CUSTOMER role.
- Registered customers can browse events and manage their own bookings.
- Administrators can create, update, delete events and add seats.
- Customers cannot access administrator-only operations.
- JWT authentication protects secured API endpoints.

---

## Getting Started

Follow these instructions to run the Event Ticket Booking System locally.

### Prerequisites

Make sure the following software is installed:

- Java Development Kit (JDK) 21
- Node.js and npm
- MySQL Server 8.x
- MySQL Workbench (optional)
- Git

### Clone the Repository

```bash
git clone https://github.com/dafalsanika30/event-ticket-booking-system.git
cd event-ticket-booking-system
```

### Database Configuration

1. Start your MySQL server.
2. Open MySQL Workbench or your preferred MySQL client.
3. Create the database:

```sql
CREATE DATABASE event_booking_db;
```

4. Navigate to `booking-api/src/main/resources/`.
5. Copy `application.properties.example` and rename the copy to `application.properties`.
6. Open `application.properties` and configure your local database credentials and JWT secret.

Update these properties:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
jwt.secret=YOUR_BASE64_ENCODED_JWT_SECRET
```

Use your own MySQL username, password, and a strong Base64-encoded JWT secret.

**Important:** The actual `application.properties` file is excluded from Git to prevent sensitive credentials from being committed. Only the example configuration file is included in the repository.

Hibernate automatically creates or updates the required database tables when the application starts.

## Running the Backend

Open a terminal and navigate to the backend directory:

```bash
cd booking-api
```

Run the Spring Boot application.

**Windows CMD / PowerShell:**

```cmd
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The backend will start at:

`http://localhost:8080`

## Running the Frontend

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install the dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

The frontend will be available at:

`http://localhost:5173`

Make sure the Spring Boot backend and MySQL server are running before using the frontend.

### Creating an Administrator Account

New registrations are assigned the CUSTOMER role by default.

To grant administrator access to a registered account, execute the following SQL query using your own registered email address:

```sql
USE event_booking_db;

UPDATE users
SET role = 'ADMIN'
WHERE email = 'admin@example.com';
```

Log out and log in again to obtain a JWT containing the updated role.

---

## Testing

### Backend Tests

Run the backend tests from the `booking-api` directory:

**Windows:**

```cmd
.\mvnw.cmd test
```

**Linux / macOS:**

```bash
./mvnw test
```

The backend test suite covers:

- Application context loading.
- Authentication and registration.
- JWT generation and validation.
- Event service operations.
- Booking service operations.
- Booking concurrency and seat availability.

### Frontend Build

Run the following commands from the `frontend` directory:

```bash
npm install
npm run build
```

This verifies that the frontend can be compiled for production.

## Test Report

### Backend Test Results

Previously verified backend test execution:

| Test Class | Tests |
|---|---:|
| BookingApiApplicationTests | 1 |
| AuthServiceTest | 5 |
| BookingConcurrencyIntegrationTest | 1 |
| BookingServiceTest | 12 |
| EventServiceTest | 18 |
| JwtServiceTest | 3 |
| **Total** | **40** |

| Result | Count |
|---|---:|
| Tests run | 40 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

**Build Status:** BUILD SUCCESS

### Frontend Build Results

Previously verified production build:

- Vite successfully transformed 91 modules.
- Production assets were generated.
- Build completed successfully.

### Manual End-to-End Testing

The following workflows were tested:

- Customer registration and login.
- Administrator login and dashboard access.
- Event creation and event updates.
- Event search and filtering.
- Ticket booking with quantity selection.
- Seat availability updates after booking.
- Booking cancellation and seat restoration.
- Adding seats to an existing event.
- Preventing unauthorized administrator operations.
- Preventing deletion of events with existing booking history.

The backend and frontend test results should be rerun before final submission.

---

## Screenshots

Screenshots of the application's user interface and important workflows will be added here.

Suggested screenshots:

### Login Page
![Login Page](screenshots/01-login.png)

### Customer Events Dashboard
![Events Dashboard](screenshots/02-events.png)


### My Bookings
![My Bookings](screenshots/03-bookings.png)

### Admin Dashboard
![Admin Dashboard](screenshots/04-admin.png)

### Admin Event Management
![Admin Event Management](screenshots/05-admin-events.png)

### Register Page
![Register Page](screenshots/06-register.png)

---

## My AI Usage

### AI Tool Used

- ChatGPT (OpenAI)

### How I Used ChatGPT

ChatGPT was used as an AI-assisted learning and development tool during this assessment.

The assistance included:

- Understanding the project requirements and breaking them into development tasks.
- Discussing backend architecture and Spring Boot implementation.
- Understanding REST APIs, JWT authentication, and role-based authorization.
- Reviewing service and repository layer implementation.
- Writing and understanding unit and integration tests.
- Debugging backend and frontend issues.
- Connecting the React frontend with the Spring Boot REST APIs.
- Improving the README documentation and project organization.
- Understanding Git commands and maintaining meaningful commits.

### My Approach to AI-Assisted Development

I used AI suggestions as guidance rather than blindly accepting generated code. I reviewed the implementation, asked questions to understand the concepts, and verified functionality by running the application, executing tests, checking API responses, and validating database operations.

### Conversation History

The following public ChatGPT conversation links document AI assistance used during this assessment.

- [ChatGPT Conversation – Project Assistance](https://chatgpt.com/share/6b1e7d64-5494-83ee-971a-27b23194a149)


---

## Git Commit Practices

Git was used for version control throughout the development process.

The project was organized into meaningful commits to track implementation progress and changes.

AI assistance was acknowledged in relevant commit messages using the following attribution:

```text
Assisted-by: ChatGPT
```

No unverified AI co-author identity or email address was used.

---

## Future Improvements

Possible enhancements for future versions include:

- Email notifications for booking confirmations and cancellations.
- Payment gateway integration.
- Event image uploads.
- Pagination for event listings.
- More advanced event search and filtering.
- Improved admin analytics and reporting.
- Deployment to a cloud hosting platform.
- Additional automated frontend tests.

---

## Author

Developed as part of the Incubyte Event Ticket Booking System assessment.

