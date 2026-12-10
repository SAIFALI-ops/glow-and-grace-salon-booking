# Glow & Grace – Salon Appointment Booking System

A full-stack salon appointment booking application built using **Java, Spring Boot, MySQL, Thymeleaf, HTML, CSS, JavaScript and Bootstrap**.

Glow & Grace helps customers discover salon services, book appointments, manage their bookings and interact with the salon. Administrators can manage customers, services, appointments and reviews through a dedicated dashboard.

## Features

### Customer Features
- Customer registration and login
- Secure password hashing using BCrypt
- Customer profile management
- Browse salon services
- Book salon appointments
- View and manage appointments
- Cancel and reschedule appointments
- Appointment status tracking
- Submit and manage reviews
- In-app notifications
- Email notifications
- Forgot password and password reset

### Admin Features
- Admin dashboard
- Customer management
- Salon service management
- Appointment management
- Confirm and manage appointment statuses
- Review management
- Admin profile management

### Security and Reliability
- Role-based access using customer and admin roles
- Session-based login management
- CSRF protection for web forms
- Password hashing with BCrypt
- Appointment time-slot validation
- Prevention of overlapping appointments
- Environment-based configuration for sensitive credentials
- Separate production configuration
- Production logging and error handling

## Technologies Used

| Category | Technologies |
|---|---|
| Language | Java |
| Backend | Spring Boot, Spring MVC |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Frontend | HTML, CSS, JavaScript |
| UI Framework | Bootstrap 5 |
| Template Engine | Thymeleaf |
| Security | BCrypt, session management, CSRF protection |
| Build Tool | Maven |
| IDE | Eclipse |
| Version Control | Git and GitHub |

## Project Structure

```text
salonbooking/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/com/hairstylist/salonbooking/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── interceptor/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── SalonbookingApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       ├── application.properties
│   │       └── application-prod.properties
│   └── test/
├── .gitignore
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## Prerequisites

Install the following before running the project:

- Java JDK 17 or compatible version supported by the project
- MySQL Server
- Git
- Eclipse IDE (or another Java IDE)

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/SAIFALI-ops/glow-and-grace-salon-booking.git
```

### 2. Open the project

Import the cloned folder into Eclipse as an existing Maven project.

### 3. Create the database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE salon_booking;
```

### 4. Configure environment variables

Configure your database and email credentials through environment variables. Never commit actual passwords or credentials to GitHub.

| Variable | Description |
|---|---|
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `MAIL_USERNAME` | Email account used for notifications |
| `MAIL_PASSWORD` | Email app password |
| `APP_BASE_URL` | Application base URL |
| `SERVER_PORT` | Application port |

Example local database URL:

```text
jdbc:mysql://localhost:3306/salon_booking
```

Set the actual values in your local run configuration. Do not publish them.

### 5. Run the application

From the project root, execute:

```bash
./mvnw spring-boot:run
```

On Windows Command Prompt:

```cmd
mvnw.cmd spring-boot:run
```

Alternatively, run `SalonbookingApplication.java` from Eclipse.

### 6. Open the application

Visit:

```text
http://localhost:8080
```

## Production Configuration

The project includes a separate `application-prod.properties` profile.

Activate it using:

```text
-Dspring.profiles.active=prod
```

Provide the required environment variables before starting the application.

The production profile uses Hibernate schema validation. Ensure the database schema is prepared before deployment.

## Future Improvements

- Cloud deployment
- Custom domain and HTTPS
- Automated database backups
- Additional automated tests
- Further performance and scalability improvements

## Author

**SAIF ALI**

GitHub: [SAIFALI-ops](https://github.com/SAIFALI-ops)

## Repository

[Glow & Grace – Salon Appointment Booking System](https://github.com/SAIFALI-ops/glow-and-grace-salon-booking)
