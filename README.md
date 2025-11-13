# Smart Expense & Budget Planner - Backend

A comprehensive Spring Boot backend application for expense tracking and budget management with ML-powered features.

## Features

### Core Features
- **User Authentication**: OTP-based secure login with JWT tokens
- **Expense Management**: Add, edit, delete, and track expenses
- **Budget Management**: Set budgets by category and month, track spending
- **Dashboard Analytics**: View total income, expenses, balance, and trends
- **Alert System**: Get notified about budget thresholds and anomalies
- **Report Generation**: Export data as PDF or Excel
- **CSV Import/Export**: Bulk import/export expense data

### ML-Powered Features
- **Anomaly Detection**: Uses Isolation Forest algorithm to detect unusual transactions
- **Auto-Categorization**: NLP-based expense categorization with confidence scoring
- **Feedback Loop**: Models improve with user corrections
- **Per-User Training**: Each user gets personalized ML models

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: MySQL 8.0+
- **Security**: Spring Security with JWT
- **ML Library**: Smile ML (Java-based)
- **Report Generation**: Apache POI (Excel), iText (PDF)
- **CSV Processing**: OpenCSV
- **Build Tool**: Maven

## Project Structure

```
smart-expense-backend/
├── src/main/java/com/smartexpense/
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repository/          # JPA repositories
│   ├── model/               # Entity classes
│   ├── dto/                 # Data Transfer Objects
│   ├── security/            # Security configuration
│   ├── ml/                  # ML modules
│   └── SmartExpenseApplication.java
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   └── application-prod.properties
├── database/
│   ├── schema.sql           # Database schema
│   └── seed_data.sql        # Sample data
├── pom.xml
└── README.md
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Database Setup

1. **Install MySQL** and start the service

2. **Create Database**:
```bash
mysql -u root -p
```

```sql
CREATE DATABASE smart_expense_db;
```

3. **Run Schema Script**:
```bash
mysql -u root -p smart_expense_db < database/schema.sql
```

4. **Load Seed Data** (Optional):
```bash
mysql -u root -p smart_expense_db < database/seed_data.sql
```

### Application Setup

1. **Clone the repository**:
```bash
cd C:/Users/nimaa/Desktop/smart-expense-backend
```

2. **Configure Database**:
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_expense_db
spring.datasource.username=root
spring.datasource.password=your_password
```

3. **Build the project**:
```bash
mvn clean install
```

4. **Run the application**:
```bash
mvn spring-boot:run
```

Or run with a specific profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/send-otp` - Send OTP to email
- `POST /api/auth/login` - Login with OTP

### Expenses
- `GET /api/expenses` - Get all expenses
- `POST /api/expenses` - Create expense (with ML categorization)
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense
- `GET /api/expenses/date-range` - Get expenses by date range
- `PUT /api/expenses/{id}/verify-category` - Verify/correct category (ML feedback)

### Budgets
- `GET /api/budgets` - Get all budgets
- `POST /api/budgets` - Create budget
- `PUT /api/budgets/{id}` - Update budget
- `DELETE /api/budgets/{id}` - Delete budget
- `GET /api/budgets/month/{month}` - Get budgets for specific month

### Dashboard
- `GET /api/dashboard` - Get dashboard analytics

### Alerts
- `GET /api/alerts` - Get all alerts
- `GET /api/alerts/unread` - Get unread alerts
- `PUT /api/alerts/{id}/read` - Mark alert as read
- `DELETE /api/alerts/{id}` - Delete alert

### Reports
- `GET /api/reports/excel` - Download Excel report
- `GET /api/reports/csv` - Download CSV report
- `POST /api/reports/import-csv` - Import expenses from CSV

### Categories
- `GET /api/categories` - Get all categories
- `GET /api/categories/{id}` - Get category by ID

## ML Features Documentation

### Anomaly Detection

**Algorithm**: Isolation Forest

**Features Used**:
- Normalized amount (z-score)
- Day of week
- Day of month
- Category frequency

**Training**:
- Minimum 10 historical expenses required
- Automatic retraining every 10 new expenses
- Per-user model caching

**Usage**:
```java
// Automatically triggered on expense creation
AnomalyResult result = anomalyDetectionService.detectAnomaly(userId, expense, history);
if (result.isAnomaly()) {
    // Alert created automatically
}
```

### Auto-Categorization

**Algorithm**: Random Forest with NLP

**Features Used**:
- Bag-of-words from title, description, merchant
- Transaction amount
- Text length
- Keyword matching

**Training**:
- Minimum 5 verified expenses required
- Improves with user feedback
- Fallback to keyword-based categorization

**Feedback Loop**:
```java
// User corrects category
expenseService.verifyCategoryCorrection(email, expenseId, correctCategoryId);
// Model automatically updates with feedback
```

## Testing

### Demo User Credentials
- **Email**: demo@smartexpense.com
- **Password**: password123

### Sample API Calls

**1. Send OTP**:
```bash
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@smartexpense.com"}'
```

**2. Login** (use OTP from console):
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@smartexpense.com","otp":"123456"}'
```

**3. Get Dashboard** (use token from login):
```bash
curl -X GET http://localhost:8080/api/dashboard \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Configuration

### Email Configuration (Optional)
To enable real email sending, configure SMTP in `application.properties`:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

### JWT Configuration
```properties
jwt.secret=your-secret-key-here
jwt.expiration=86400000  # 24 hours in milliseconds
```

## Deployment

### Production Checklist
1. Update `application-prod.properties` with production database credentials
2. Set strong JWT secret
3. Configure email service
4. Enable HTTPS
5. Set up database backups
6. Configure logging

### Run in Production
```bash
mvn clean package
java -jar target/smart-expense-planner-1.0.0.jar --spring.profiles.active=prod
```

## Troubleshooting

### Common Issues

**1. Database Connection Error**
- Verify MySQL is running
- Check credentials in `application.properties`
- Ensure database exists

**2. OTP Not Received**
- Check console logs (OTP printed in development mode)
- Configure email settings for production

**3. ML Models Not Training**
- Ensure minimum data requirements (10 expenses for anomaly, 5 for categorization)
- Check logs for training errors

## API Response Format

All API responses follow this structure:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

Error responses:
```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Create an issue on GitHub
- Email: support@smartexpense.com

## Acknowledgments

- Spring Boot Framework
- Smile ML Library
- Apache POI
- OpenCSV
- iText PDF

---

**Version**: 1.0.0  
**Last Updated**: November 2024
