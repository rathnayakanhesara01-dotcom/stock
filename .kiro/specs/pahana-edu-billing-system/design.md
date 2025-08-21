# Design Document

## Overview

The Pahana Edu Billing System is designed as a modern web application using Spring Boot framework with a 3-tier architecture. The system provides comprehensive billing management capabilities including user authentication, customer management, inventory tracking, bill generation, and business reporting. The design emphasizes maintainability, scalability, and adherence to enterprise Java best practices.

## Architecture

### 3-Tier Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        A[Web Browser] --> B[Thymeleaf Templates]
        B --> C[Spring MVC Controllers]
    end
    
    subgraph "Business Logic Layer"
        C --> D[Service Classes]
        D --> E[Validation Logic]
        D --> F[Business Rules]
        D --> G[Bill Calculation Engine]
    end
    
    subgraph "Data Access Layer"
        D --> H[Spring Data JPA Repositories]
        H --> I[JPA Entities]
        I --> J[(MySQL/PostgreSQL Database)]
    end
```

### Technology Stack

- **Backend Framework**: Spring Boot 3.x with Spring MVC, Spring Data JPA, Spring Security
- **Database**: MySQL 8.0+ or PostgreSQL 13+
- **Frontend**: Thymeleaf templates with HTML5, CSS3, Bootstrap 5, JavaScript
- **Build Tool**: Maven 3.8+
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Security**: Spring Security with session-based authentication
- **PDF Generation**: iText or Apache PDFBox
- **Email/SMS**: Spring Mail, Twilio API (optional)

## Components and Interfaces

### Controller Layer

```java
@Controller
public class AuthController {
    // Handles login, logout, session management
}

@Controller
public class CustomerController {
    // CRUD operations for customer management
}

@Controller
public class ItemController {
    // Inventory management operations
}

@Controller
public class BillingController {
    // Bill creation, viewing, PDF generation
}

@Controller
public class ReportController {
    // Business reports and analytics
}

@Controller
public class HelpController {
    // Static help content
}
```

### Service Layer

```java
@Service
public class AuthenticationService {
    // User authentication, session management, role validation
}

@Service
public class CustomerService {
    // Customer CRUD, account number generation, validation
}

@Service
public class ItemService {
    // Item management, stock tracking, low-stock alerts
}

@Service
public class BillingService {
    // Bill creation, calculation, PDF generation, stock updates
}

@Service
public class ReportService {
    // Sales reports, customer analytics, inventory reports
}

@Service
public class NotificationService {
    // Email/SMS notifications, audit logging
}
```

### Repository Layer

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Optional<Customer> findByAccountNumber(String accountNumber);
}

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByStockQuantityLessThan(Integer threshold);
}

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByBillDateBetween(LocalDate startDate, LocalDate endDate);
    List<Bill> findByCustomerOrderByBillDateDesc(Customer customer);
}
```

## Data Models

### Entity Relationship Diagram

```mermaid
erDiagram
    USER {
        bigint user_id PK
        varchar username UK
        varchar password_hash
        varchar role
        timestamp created_at
        timestamp updated_at
    }
    
    CUSTOMER {
        bigint customer_id PK
        varchar account_number UK
        varchar name
        text address
        varchar phone
        decimal units_consumed
        timestamp created_at
        timestamp updated_at
    }
    
    ITEM {
        bigint item_id PK
        varchar name
        decimal price
        integer stock_quantity
        integer low_stock_threshold
        timestamp created_at
        timestamp updated_at
    }
    
    BILL {
        bigint bill_id PK
        bigint customer_id FK
        varchar bill_number UK
        date bill_date
        decimal total_amount
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    
    BILL_ITEM {
        bigint bill_item_id PK
        bigint bill_id FK
        bigint item_id FK
        integer quantity
        decimal unit_price
        decimal line_total
    }
    
    AUDIT_LOG {
        bigint log_id PK
        bigint user_id FK
        varchar action
        varchar entity_type
        bigint entity_id
        text details
        timestamp created_at
    }
    
    CUSTOMER ||--o{ BILL : "has many"
    BILL ||--o{ BILL_ITEM : "contains"
    ITEM ||--o{ BILL_ITEM : "appears in"
    USER ||--o{ AUDIT_LOG : "performs"
```

### JPA Entity Classes

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String passwordHash;
    
    @Enumerated(EnumType.STRING)
    private UserRole role;
    
    // Timestamps, constructors, getters, setters
}

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;
    
    @Column(unique = true, nullable = false)
    private String accountNumber;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String address;
    
    @Column(nullable = false)
    private String phone;
    
    private BigDecimal unitsConsumed;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Bill> bills = new ArrayList<>();
    
    // Constructors, getters, setters, validation annotations
}
```

## Error Handling

### Exception Hierarchy

```java
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException {
    // Custom validation errors
}

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    // Entity not found errors
}

@ResponseStatus(HttpStatus.CONFLICT)
public class BusinessRuleException extends RuntimeException {
    // Business logic violations
}

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ValidationException.class)
    public ModelAndView handleValidation(ValidationException ex) {
        // Return error view with user-friendly message
    }
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleDataIntegrity(DataIntegrityViolationException ex) {
        // Handle database constraint violations
    }
}
```

### Validation Strategy

- **Frontend Validation**: JavaScript for immediate user feedback
- **Backend Validation**: Bean Validation (JSR-303) annotations with custom validators
- **Database Constraints**: Foreign keys, unique constraints, check constraints
- **Business Rule Validation**: Service layer validation for complex business logic

## Testing Strategy

### Unit Testing

```java
@ExtendWith(MockitoExtension.class)
class BillingServiceTest {
    @Mock
    private BillRepository billRepository;
    
    @Mock
    private ItemRepository itemRepository;
    
    @InjectMocks
    private BillingService billingService;
    
    @Test
    void shouldCalculateBillTotalCorrectly() {
        // Test bill calculation logic
    }
    
    @Test
    void shouldReduceStockWhenBillCreated() {
        // Test stock reduction logic
    }
}
```

### Integration Testing

```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class BillingIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    
    @Test
    void shouldCreateBillEndToEnd() {
        // Test complete bill creation workflow
    }
}
```

### Test Coverage Goals

- **Unit Tests**: 90%+ coverage for service and utility classes
- **Integration Tests**: Critical business workflows
- **Controller Tests**: All endpoints with various scenarios
- **Repository Tests**: Custom query methods

### Testing Approach

1. **Test-Driven Development**: Write tests before implementation
2. **Mocking Strategy**: Mock external dependencies, use real database for integration tests
3. **Test Data Management**: Use @Sql scripts for consistent test data
4. **Continuous Testing**: GitHub Actions pipeline runs tests on every commit

## Security Considerations

### Authentication & Authorization

- **Session-based Authentication**: Spring Security with HTTP sessions
- **Password Security**: BCrypt hashing with salt
- **Role-based Access Control**: Different permissions for admin, clerk, manager roles
- **Session Management**: Configurable timeout, secure session cookies

### Data Protection

- **Input Validation**: Prevent SQL injection, XSS attacks
- **CSRF Protection**: Spring Security CSRF tokens
- **SQL Injection Prevention**: Parameterized queries via JPA
- **Audit Trail**: Log all significant user actions

## Performance Considerations

### Database Optimization

- **Indexing Strategy**: Indexes on frequently queried columns (username, account_number, bill_date)
- **Query Optimization**: Use JPA projections for reports, avoid N+1 queries
- **Connection Pooling**: HikariCP for efficient database connections
- **Pagination**: Implement pagination for large result sets

### Caching Strategy

- **Application-level Caching**: Cache frequently accessed reference data
- **Database Query Caching**: JPA second-level cache for read-heavy operations
- **Session Caching**: Efficient session storage and retrieval

## Deployment Architecture

### Local Development

```yaml
# docker-compose.yml for local development
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - db
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      
  db:
    image: postgres:13
    environment:
      POSTGRES_DB: pahana_billing
      POSTGRES_USER: dev
      POSTGRES_PASSWORD: dev123
    ports:
      - "5432:5432"
```

### Production Considerations

- **Environment Configuration**: Separate profiles for dev, test, prod
- **Database Migration**: Flyway or Liquibase for schema versioning
- **Monitoring**: Actuator endpoints for health checks and metrics
- **Logging**: Structured logging with appropriate log levels
- **Backup Strategy**: Automated database backups and recovery procedures