# Pahana Edu Billing System

A comprehensive web-based billing management system built with Spring Boot for educational institutions.

## Features

- User authentication and role-based access control
- Customer management with auto-generated account numbers
- Inventory tracking and stock management
- Bill generation with PDF export
- Comprehensive reporting and analytics
- Help system and user documentation

## Technology Stack

- **Backend**: Spring Boot 3.2, Spring MVC, Spring Data JPA, Spring Security
- **Database**: PostgreSQL (MySQL compatible)
- **Frontend**: Thymeleaf, HTML5, CSS3, Bootstrap 5, JavaScript
- **Build Tool**: Maven 3.8+
- **Testing**: JUnit 5, Mockito, Spring Boot Test

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 13+ (or MySQL 8.0+)

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd pahana-edu-billing-system
   ```

2. **Database Setup**
   - Create a PostgreSQL database named `pahana_billing`
   - Update database credentials in `src/main/resources/application.properties`

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access the Application**
   - Open browser and navigate to `http://localhost:8080`
   - Default credentials: admin/admin123

## Project Structure

```
src/
├── main/
│   ├── java/com/pahanaedu/billing/
│   │   ├── controller/     # Presentation layer
│   │   ├── service/        # Business logic layer
│   │   ├── repository/     # Data access layer
│   │   ├── entity/         # JPA entities
│   │   ├── config/         # Configuration classes
│   │   └── exception/      # Custom exceptions
│   └── resources/
│       ├── templates/      # Thymeleaf templates
│       ├── static/         # CSS, JS, images
│       └── application.properties
└── test/
    └── java/               # Test classes
```

## Development

- Run tests: `mvn test`
- Run with dev profile: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`
- Generate test coverage: `mvn jacoco:report`

## Contributing

1. Follow the 3-tier architecture pattern
2. Write unit tests for all service methods
3. Use proper validation annotations
4. Follow Spring Boot best practices
5. Update documentation for new features