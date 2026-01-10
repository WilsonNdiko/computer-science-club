# Computer Science Club Management System

A comprehensive web application for managing a university computer science club, built with Spring Boot and Vaadin. This system provides a complete platform for club administration, member management, event organization, and community engagement.

## Features

### 🎯 Core Functionality

#### User Management
- **Secure Authentication**: Spring Security with BCrypt password hashing
- **Role-Based Access Control**: Admin and Member roles with different permissions
- **Member Registration**: Easy registration process for new club members
- **Profile Management**: Users can update their information and view activity

#### Event Management System
- **Event Creation**: Authenticated users can create and submit events for approval
- **Event Registration**: Members can register for upcoming events with capacity limits
- **Event Categories**: Events organized by type (Workshop, Seminar, Competition, Social, Meeting)
- **Event Status Tracking**: Events go through PENDING → APPROVED → COMPLETED workflow
- **Registration Deadlines**: Configurable registration periods for events
- **Attendee Management**: Track registered users and manage waitlists

#### Content Management
- **News & Blog Posts**: Rich text announcements and club updates
- **Resource Library**: Past papers, study materials, and educational resources
- **File Upload Support**: PDF handling for exam papers and documents
- **Content Moderation**: Admin approval system for user-generated content

#### Communication Features
- **Real-time Chat**: Live chat functionality for member interaction
- **Discussion Forums**: Topic-based discussions and Q&A sections
- **Notification System**: Email notifications for events and updates

### 👑 Administrative Features

#### Dashboard & Analytics
- **Admin Dashboard**: Comprehensive overview of club activities
- **User Management**: View, edit, and manage member accounts
- **Event Moderation**: Approve/reject submitted events
- **Content Oversight**: Manage news posts and resources
- **System Monitoring**: Health checks and system status

#### Election Management
- **Candidate Registration**: Aspirants can apply for club positions
- **Voting System**: Secure voting for club elections
- **Election Results**: Real-time results and statistics

### 🔧 Technical Features

#### User Interface
- **Responsive Design**: Mobile-first approach with Vaadin components
- **Modern UI**: Clean, intuitive interface with custom theming
- **Accessibility**: WCAG compliant components and navigation

#### Data & Integration
- **Database Flexibility**: H2 for development, MySQL for production
- **Email Integration**: SMTP support for notifications and alerts
- **PDF Processing**: PDFBox integration for document handling
- **API Endpoints**: RESTful API for external integrations

#### Security & Performance
- **Spring Security**: Comprehensive security configuration
- **CSRF Protection**: Cross-site request forgery protection
- **Session Management**: Secure session handling
- **Performance Optimization**: Lazy loading and efficient queries

## Technology Stack

- **Backend**: Java 21, Spring Boot 3.5.4
- **Frontend**: Vaadin 24.8.6 (Java-based UI framework)
- **Database**: H2 (development), MySQL (production)
- **Security**: Spring Security
- **Build Tool**: Maven
- **Additional Libraries**:
  - Spring Data JPA for data persistence
  - Spring Mail for email functionality
  - PDFBox for PDF processing
  - Jackson for JSON handling

## Prerequisites

- Java 21 or higher
- Maven 3.6+ (or use included Maven wrapper)
- For production: MySQL database

## Quick Start

### Development Setup

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd computer-science-clubV3
   ```

2. **Run with Maven**:
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Access the application**:
   - Open http://localhost:8080 in your browser
   - Default admin credentials: `admin@club.com` / `password`

### IDE Setup

1. Open the project in your preferred IDE (IntelliJ IDEA, Eclipse, VS Code)
2. Locate the `Application.java` class in `src/main/java/com/compscienceclub/`
3. Run the main method

For IntelliJ IDEA with Vaadin plugin:
- Use "Debug using HotswapAgent" for live code reloading

## Configuration

### Database Configuration

**Development (H2)**:
- Automatically configured for development
- Access H2 console at: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:clubdb`
- Username: `sa`, Password: (empty)

**Production (MySQL)**:
- Uncomment MySQL dependency in `pom.xml`
- Configure connection in `application.properties`:
  ```properties
  spring.datasource.url=jdbc:mysql://localhost:3306/clubdb
  spring.datasource.username=your_username
  spring.datasource.password=your_password
  ```

### Email Configuration

Configure SMTP settings in `application.properties`:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

## Project Structure

```
src/
├── main/
│   ├── java/com/compscienceclub/
│   │   ├── Application.java              # Main Spring Boot application
│   │   ├── AppShell.java                 # Vaadin app shell configuration
│   │   ├── config/                       # Configuration classes
│   │   ├── data/                         # JPA entities and repositories
│   │   │   ├── AbstractEntity.java       # Base entity class
│   │   │   ├── Event.java                # Event entity
│   │   │   ├── User.java                 # User entity
│   │   │   └── *Repository.java          # Data repositories
│   │   ├── models/                       # Additional models
│   │   ├── security/                     # Security configuration
│   │   ├── services/                     # Business logic services
│   │   └── views/                        # Vaadin UI views
│   │       ├── MainLayout.java           # Main application layout
│   │       ├── home/                     # Home page
│   │       ├── events/                   # Event management views
│   │       ├── auth/                     # Authentication views
│   │       ├── admin/                    # Admin dashboard
│   │       └── ...                       # Other feature views
│   ├── frontend/                         # Vaadin frontend resources
│   │   ├── index.html                    # Main HTML template
│   │   └── themes/                       # CSS themes and styles
│   └── resources/
│       ├── application.properties        # Application configuration
│       ├── data.sql                      # Initial data
│       └── banner.txt                    # Startup banner
└── test/                                 # Test classes
```

## Building for Production

### Standard JAR Build
```bash
./mvnw clean package -Pproduction
java -jar target/comp-science-club-1.0-SNAPSHOT.jar
```

### Docker Deployment
```bash
# Build the application
mvn clean package -Pproduction

# Build Docker image
docker build . -t comp-science-club:latest

# Run container
docker run -p 8080:8080 comp-science-club:latest
```

### Kubernetes Deployment
```bash
# Apply Kubernetes configuration
kubectl apply -f kubernetes.yaml

# Access at http://localhost:8000 (adjust port if needed)
```

## Database Schema

### Core Entities

#### Users Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY,
    version BIGINT,
    email VARCHAR(255) UNIQUE NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'MEMBER'
);
```

#### Events Table
```sql
CREATE TABLE events (
    id BIGINT PRIMARY KEY,
    version BIGINT,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    event_date DATE NOT NULL,
    event_time TIME NOT NULL,
    location VARCHAR(255) NOT NULL,
    category VARCHAR(50),
    organizer_id BIGINT,
    image_url VARCHAR(500),
    max_attendees INTEGER,
    status VARCHAR(20) DEFAULT 'PENDING',
    registration_deadline DATE,
    FOREIGN KEY (organizer_id) REFERENCES users(id)
);
```

#### User-Event Relationships
```sql
CREATE TABLE user_events (
    user_id BIGINT,
    event_id BIGINT,
    PRIMARY KEY (user_id, event_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (event_id) REFERENCES events(id)
);
```

## API Documentation

### Authentication Endpoints

#### POST /login
Authenticate user credentials.
```json
{
  "username": "user@example.com",
  "password": "password"
}
```

#### POST /register
Register new user account.
```json
{
  "email": "user@example.com",
  "fullName": "John Doe",
  "password": "securepassword"
}
```

### Event Management Endpoints

#### GET /api/events
Retrieve list of upcoming events.
**Query Parameters:**
- `category` - Filter by event category
- `date` - Filter by specific date
- `status` - Filter by event status (PENDING, APPROVED, COMPLETED)

#### GET /api/events/{id}
Get detailed information about a specific event.

#### POST /api/events
Create a new event (authenticated users).
```json
{
  "title": "Workshop Title",
  "description": "Workshop description...",
  "eventDate": "2025-12-15",
  "eventTime": "14:00:00",
  "location": "Room 101",
  "category": "Workshop",
  "maxAttendees": 50,
  "registrationDeadline": "2025-12-10"
}
```

#### PUT /api/events/{id}
Update event details (organizer or admin only).

#### POST /api/events/{id}/register
Register current user for an event.

#### DELETE /api/events/{id}/register
Unregister current user from an event.

### User Management Endpoints (Admin Only)

#### GET /api/users
List all users with pagination.
**Query Parameters:**
- `page` - Page number (default: 0)
- `size` - Page size (default: 20)
- `role` - Filter by user role

#### GET /api/users/{id}
Get detailed user information.

#### PUT /api/users/{id}
Update user information (admin only).

#### DELETE /api/users/{id}
Deactivate user account (admin only).

### Content Management Endpoints

#### GET /api/news
Retrieve news posts and announcements.

#### POST /api/news
Create new news post (admin only).
```json
{
  "title": "Club Meeting Announcement",
  "content": "Full announcement content...",
  "published": true
}
```

#### GET /api/resources
List available resources (past papers, study materials).

#### POST /api/resources
Upload new resource (admin only).
**Content-Type:** multipart/form-data
**Parameters:**
- `file` - PDF or document file
- `title` - Resource title
- `description` - Resource description
- `category` - Resource category

## Development Guidelines

### Code Style

This project uses Eclipse code formatting. The formatter configuration is located in `eclipse-formatter.xml`.

#### Formatting Commands
```bash
# Format code
mvn spotless:apply

# Check formatting
mvn spotless:check
```

### Branching Strategy

- `main` - Production-ready code
- `develop` - Integration branch for features
- `feature/*` - Feature branches
- `bugfix/*` - Bug fix branches
- `release/*` - Release preparation

### Commit Conventions

Follow conventional commit format:
- `feat:` - New features
- `fix:` - Bug fixes
- `docs:` - Documentation changes
- `style:` - Code style changes
- `refactor:` - Code refactoring
- `test:` - Test additions/modifications
- `chore:` - Maintenance tasks

### Testing

#### Running Tests
```bash
# Run all tests
mvn test

# Run integration tests
mvn verify -Pintegration-test

# Run with coverage
mvn test jacoco:report
```

#### Test Structure
- Unit tests: `src/test/java/**/*Test.java`
- Integration tests: `src/test/java/**/*IT.java`
- Frontend tests: `src/test/java/**/*FT.java`

## Screenshots

### Home Dashboard
![Home Dashboard](screenshots/home-dashboard.png)
*Main dashboard showing upcoming events and announcements*

### Event Management
![Event Management](screenshots/event-management.png)
*Event creation and management interface*

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)
*Administrative overview with user and content management*

## Troubleshooting

### Common Issues

#### Application Won't Start
**Problem:** Port 8080 already in use
**Solution:**
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (Windows)
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8081
```

#### Database Connection Issues
**Problem:** Cannot connect to MySQL database
**Solution:**
- Verify MySQL service is running
- Check connection credentials in `application.properties`
- Ensure database exists: `CREATE DATABASE clubdb;`

#### Frontend Build Issues
**Problem:** Vaadin frontend compilation fails
**Solution:**
```bash
# Clean and rebuild frontend
mvn clean
mvn vaadin:clean-frontend
mvn compile
```

#### Memory Issues
**Problem:** Out of memory errors
**Solution:**
```bash
# Increase JVM memory
java -Xmx2g -Xms1g -jar target/comp-science-club-1.0-SNAPSHOT.jar
```

### Debug Mode

Enable debug logging in `application.properties`:
```properties
logging.level.org.springframework=DEBUG
logging.level.com.compscienceclub=DEBUG
```

### Health Checks

Access health endpoint at: `http://localhost:8080/actuator/health`

## Changelog

### Version 1.0.0 (Current)
- ✅ Complete event management system
- ✅ User authentication and authorization
- ✅ Admin dashboard
- ✅ News and announcements
- ✅ Resource library with PDF support
- ✅ Election management system
- ✅ Real-time chat functionality
- ✅ Responsive UI with Vaadin
- ✅ Docker and Kubernetes deployment
- ✅ Email notification system

### Version 0.9.0 (Previous)
- ✅ Basic user registration and login
- ✅ Event creation and viewing
- ✅ Initial admin features
- ✅ Database setup with H2/MySQL

### Version 0.8.0
- ✅ Project initialization with Vaadin starter
- ✅ Basic Spring Boot configuration
- ✅ Initial UI components

## Contributors

- **Development Team** - Core application development
- **UI/UX Designers** - Interface design and user experience
- **QA Team** - Testing and quality assurance

## Acknowledgments

- Built with [Vaadin](https://vaadin.com/) framework
- Spring Boot starter template from [start.vaadin.com](https://start.vaadin.com/)
- Icons provided by [Line Awesome](https://icons8.com/line-awesome)

## Sample Data

The application includes sample data for testing:
- Sample users (admin@club.com, john.doe@student.edu, jane.smith@student.edu)
- Sample events across different categories
- All sample passwords are `password`

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE.md file for details.

## Support

For questions or issues:
- Check the Vaadin documentation: https://vaadin.com/docs
- Create an issue in the repository
- Contact the development team

## Roadmap

- [ ] Enhanced chat features with file sharing
- [ ] Mobile app companion
- [ ] Advanced analytics dashboard
- [ ] Integration with university systems
- [ ] Multi-language support
