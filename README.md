# Identity Service - Spring Boot Application

A Spring Boot application with OAuth2 (Google) authentication, email verification, and JWT-based security.

## Features

- ✅ User registration with email/password
- ✅ Email verification system
- ✅ Google OAuth2 login
- ✅ Account linking (use both email/password and OAuth)
- ✅ JWT token-based authentication
- ✅ Role-based access control

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Google Cloud Console account (for OAuth2)
- Gmail account with App Password (for email verification)

## Setup Instructions

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd indentity
```

### 2. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE identity;
```

### 3. Environment Variables

Copy the example environment file:

```bash
cp .env.example .env
```

Edit `.env` and fill in your actual credentials:

```properties
# Database
DB_PASSWORD=your_mysql_password

# Google OAuth2 (get from https://console.cloud.google.com/apis/credentials)
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

# Email (use Gmail App Password: https://myaccount.google.com/apppasswords)
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_gmail_app_password

# JWT (generate a secure random string, min 32 characters)
JWT_SIGNER_KEY=your_secure_random_key_here
```

### 4. Google OAuth2 Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable Google+ API
4. Create OAuth 2.0 credentials
5. Add authorized redirect URI: `http://localhost:8080/identity/api/v1/login/oauth2/code/google`
6. Copy Client ID and Client Secret to your `.env` file

### 5. Gmail App Password Setup

1. Enable 2-Step Verification on your Google account
2. Go to [App Passwords](https://myaccount.google.com/apppasswords)
3. Generate a new app password for "Mail"
4. Copy the password to your `.env` file

### 6. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or build and run:

```bash
mvn clean package
java -jar target/indentity-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080/identity/api/v1`

## API Endpoints

### Authentication

- `POST /auth/register` - Register new user
- `POST /auth/login` - Login with email/password
- `POST /auth/verify-email?token=<token>` - Verify email
- `GET /oauth2/authorization/google` - Login with Google

### User Management

- `GET /users` - Get all users (Admin only)
- `GET /users/{id}` - Get user by ID
- `PUT /users/{id}` - Update user
- `DELETE /users/{id}` - Delete user

## Authentication Methods

### Local Registration (Email/Password)
- User registers with email and password
- `authProvider = "LOCAL"`
- Email verification required

### Google OAuth2
- User logs in with Google account
- `authProvider = "GOOGLE"`
- Email auto-verified
- No password needed

### Account Linking
- User can use both methods with the same email
- Register manually → Login with Google = `authProvider = "BOTH"`
- User can authenticate using either method

## Security Notes

⚠️ **IMPORTANT**: Never commit sensitive credentials to Git!

- `.env` file is ignored by Git (contains your actual secrets)
- `application.yaml` uses environment variables
- `.env.example` is safe to commit (template only)

## Tech Stack

- **Framework**: Spring Boot 3.x
- **Security**: Spring Security + OAuth2 + JWT
- **Database**: MySQL + JPA/Hibernate
- **Email**: Spring Mail (SMTP)
- **Build Tool**: Maven

## Project Structure

```
src/
├── main/
│   ├── java/thanhdon/com/example/indentity/
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Business logic
│   │   ├── entity/          # JPA entities
│   │   ├── repository/      # Data access
│   │   ├── dto/            # Data transfer objects
│   │   ├── exception/       # Custom exceptions
│   │   ├── mapper/          # Entity-DTO mappers
│   │   └── constant/        # Constants
│   └── resources/
│       └── application.yaml # Configuration
└── test/                    # Tests
```

## License

[Your License Here]

## Contributing

[Your Contributing Guidelines Here]
