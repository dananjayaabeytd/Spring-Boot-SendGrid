# Spring Boot Email Service with SendGrid

A minimal Spring Boot 3.3 / Java 21 backend that sends emails using SendGrid's HTTP API and deploys on Railway.

## Why SendGrid HTTP API instead of SMTP?

Railway's free tier blocks SMTP ports (25, 587, 465) for security reasons, making traditional email sending via SMTP impossible. This project uses SendGrid's HTTP API instead, which works reliably on Railway and other cloud platforms.

**Benefits:**

- ✅ Works on Railway free tier
- ✅ More reliable than SMTP
- ✅ Better error handling and status codes
- ✅ No blocked ports issues

## Local Development

### Prerequisites

- Java 21
- Maven 3.6+
- SendGrid API key (free tier available)

### Running Locally

1. **Clone and navigate to the project:**

   ```bash
   cd mail-send
   ```

2. **Set environment variables:**

   ```bash
   # Windows PowerShell
   $env:SENDGRID_API_KEY="SG.your-sendgrid-api-key-here"
   $env:EMAIL_FROM="your-verified@gmail.com"
   $env:EMAIL_REPLY_TO="support@example.com"
   $env:EMAIL_ENABLED="true"

   # Or create a .env file and load it
   ```

3. **Run the application:**

   ```bash
   ./mvnw spring-boot:run
   ```

4. **Test the endpoints:**

   ```bash
   # Health check
   curl "http://localhost:8080/api/hello"

   # Send test email
   curl -X POST "http://localhost:8080/api/email/test?to=recipient@example.com"
   ```

## Railway Deployment

### Required Environment Variables

Set these in your Railway project dashboard:

| Variable           | Example               | Description                      |
| ------------------ | --------------------- | -------------------------------- |
| `PORT`             | `8080`                | Port for Railway (auto-set)      |
| `SENDGRID_API_KEY` | `SG.xxxxx`            | Your SendGrid API key            |
| `EMAIL_FROM`       | `tharindu@gmail.com`  | **Must be verified in SendGrid** |
| `EMAIL_REPLY_TO`   | `support@example.com` | Reply-to address                 |
| `EMAIL_ENABLED`    | `true`                | Enable/disable email sending     |

### SendGrid Setup

1. **Create SendGrid account** (free tier available)
2. **Generate API key** with "Mail Send" permissions
3. **Verify sender identity** in SendGrid dashboard:
   - Go to Settings → Sender Authentication
   - Verify the email address you'll use in `EMAIL_FROM`
   - This is **required** - SendGrid won't send from unverified addresses

### Deploy to Railway

```bash
# Connect to Railway
railway login

# Deploy
railway up
```

## API Endpoints

### GET `/api/hello`

Health check endpoint.

**Response:**

```json
{
  "status": "ok",
  "message": "Hello from Railway!"
}
```

**Example:**

```bash
curl "$URL/api/hello"
```

### POST `/api/email/test?to=<email>`

Sends a test HTML email via SendGrid HTTP API.

**Parameters:**

- `to` (required): Valid email address

**Response (Success):**

```json
{
  "ok": true,
  "status": 202
}
```

**Response (Email Disabled):**

```json
{
  "ok": true,
  "status": "email-disabled"
}
```

**Example:**

```bash
curl -X POST "$URL/api/email/test?to=client@example.com"
```

## Features

- ✅ **No SMTP dependencies** - uses SendGrid HTTP API only
- ✅ **Railway-ready** - binds to `PORT` environment variable
- ✅ **Retry logic** - 2 attempts with backoff for reliability
- ✅ **Proper validation** - email format validation
- ✅ **CORS enabled** - supports frontend integration
- ✅ **HTML emails** - rich content support
- ✅ **Error handling** - comprehensive logging and error responses
- ✅ **Environment-based config** - easy deployment across environments

## Project Structure

```
src/main/java/
├── com/mailsend/mail_send/
│   ├── MailSendApplication.java          # Main application class
│   ├── config/
│   │   └── CorsConfig.java               # CORS configuration
│   ├── web/
│   │   ├── HelloController.java          # Health check endpoint
│   │   └── EmailController.java          # Email endpoints
│   └── email/
│       ├── SendGridEmailService.java     # SendGrid HTTP API integration
│       └── dto/
│           └── SendEmailRequest.java     # Email request record
src/main/resources/
├── application.yml                       # Configuration
src/test/java/
└── com/mailsend/mail_send/web/
    └── HelloControllerTest.java         # Basic web layer test
```

## Configuration Details

The application uses environment variables for configuration:

```yaml
server:
  port: ${PORT:8080} # Railway sets this automatically

email:
  enabled: ${EMAIL_ENABLED:true} # Toggle email functionality
  from: ${EMAIL_FROM:tharindu@gmail.com} # Must be verified in SendGrid
  replyTo: ${EMAIL_REPLY_TO:support@example.com}

sendgrid:
  apiKey: ${SENDGRID_API_KEY:} # Your SendGrid API key
```

## Dependencies

- **Spring Boot 3.3.5** - Framework
- **Java 21** - Runtime
- **spring-boot-starter-web** - REST API
- **spring-boot-starter-validation** - Input validation
- **lombok** - Code generation
- **sendgrid-java:4.10.3** - SendGrid HTTP API client
- **spring-boot-starter-test** - Testing framework

## Troubleshooting

### Common Issues

1. **"Forbidden" error when sending emails:**

   - Ensure `EMAIL_FROM` is verified in SendGrid's Sender Authentication
   - Check your SendGrid API key has "Mail Send" permissions

2. **"Port already in use" locally:**

   - Change the port: `./mvnw spring-boot:run -Dserver.port=8081`

3. **CORS errors in browser:**

   - Check the frontend URL is allowed in `CorsConfig.java`
   - For production, replace wildcards with actual domains

4. **Email not received:**
   - Check spam folder
   - Verify SendGrid activity in their dashboard
   - Ensure `EMAIL_ENABLED=true`

### Logs

The application provides detailed logging for email operations:

- Email service initialization
- Send attempts and retries
- SendGrid API responses
- Error details

## License

This project is provided as-is for educational and demonstration purposes.
