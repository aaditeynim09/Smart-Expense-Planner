# Quick Start Guide - Smart Expense Planner Backend

## 🚀 Get Started in 5 Minutes

### Step 1: Install Prerequisites
- **Java 17+**: Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
- **Maven 3.6+**: Download from [Apache Maven](https://maven.apache.org/download.cgi)
- **MySQL 8.0+**: Download from [MySQL](https://dev.mysql.com/downloads/mysql/)

### Step 2: Setup Database

Open MySQL command line:
```bash
mysql -u root -p
```

Create database and load schema:
```sql
CREATE DATABASE smart_expense_db;
USE smart_expense_db;
SOURCE C:/Users/nimaa/Desktop/smart-expense-backend/database/schema.sql;
SOURCE C:/Users/nimaa/Desktop/smart-expense-backend/database/seed_data.sql;
```

### Step 3: Configure Application

Edit `src/main/resources/application.properties`:
```properties
# Update these lines with your MySQL credentials
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### Step 4: Build & Run

```bash
cd C:/Users/nimaa/Desktop/smart-expense-backend
mvn clean install
mvn spring-boot:run
```

✅ Server starts at: `http://localhost:8080`

---

## 🧪 Test the API

### 1. Send OTP (Demo User)
```bash
curl -X POST http://localhost:8080/api/auth/send-otp ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"demo@smartexpense.com\"}"
```

**Check console for OTP** (printed in development mode)

### 2. Login with OTP
```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"demo@smartexpense.com\",\"otp\":\"YOUR_OTP\"}"
```

**Copy the token from response**

### 3. Get Dashboard
```bash
curl -X GET http://localhost:8080/api/dashboard ^
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

## 📊 Demo Credentials

**Email**: `demo@smartexpense.com`  
**Password**: `password123` (for registration, not OTP login)

The demo account comes with:
- 10 sample expenses
- 6 budgets
- Pre-configured categories

---

## 🎯 Key Features to Test

### 1. ML Auto-Categorization
```bash
# Create expense without category
curl -X POST http://localhost:8080/api/expenses ^
  -H "Authorization: Bearer YOUR_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"title\":\"Uber ride to office\",\"amount\":250,\"expenseDate\":\"2024-11-15\"}"
```
✨ **Result**: Automatically categorized as "Travel" with confidence score

### 2. Anomaly Detection
```bash
# Create unusually high expense
curl -X POST http://localhost:8080/api/expenses ^
  -H "Authorization: Bearer YOUR_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"title\":\"Emergency expense\",\"amount\":50000,\"expenseDate\":\"2024-11-15\",\"categoryId\":1}"
```
🚨 **Result**: Flagged as anomaly, alert created

### 3. Budget Alerts
```bash
# Create budget
curl -X POST http://localhost:8080/api/budgets ^
  -H "Authorization: Bearer YOUR_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1,\"budgetLimit\":5000,\"budgetMonth\":\"2024-11\"}"
```
📊 **Result**: Auto-calculates spent amount, sends alert if threshold exceeded

### 4. Export Reports
```bash
# Download Excel report
curl -X GET "http://localhost:8080/api/reports/excel?startDate=2024-11-01&endDate=2024-11-30" ^
  -H "Authorization: Bearer YOUR_TOKEN" ^
  --output expense-report.xlsx
```

---

## 🔧 Troubleshooting

### Issue: "Access denied for user"
**Solution**: Update MySQL credentials in `application.properties`

### Issue: "Table doesn't exist"
**Solution**: Run the schema.sql script:
```bash
mysql -u root -p smart_expense_db < database/schema.sql
```

### Issue: "Port 8080 already in use"
**Solution**: Change port in `application.properties`:
```properties
server.port=8081
```

### Issue: "OTP not received"
**Solution**: Check console logs - OTP is printed in development mode

---

## 📱 Connect Frontend

The frontend is already available at:
`C:/Users/nimaa/Desktop/smart-expense-frontend-main`

Update frontend API base URL to: `http://localhost:8080`

---

## 🎓 Next Steps

1. **Read Full Documentation**: `README.md`
2. **Explore API Endpoints**: `API_DOCUMENTATION.md`
3. **Customize Categories**: Add your own in `seed_data.sql`
4. **Configure Email**: Set up SMTP for real OTP emails
5. **Deploy to Production**: Follow deployment guide in `README.md`

---

## 📚 Project Structure

```
smart-expense-backend/
├── src/main/java/com/smartexpense/
│   ├── controller/      # REST APIs
│   ├── service/         # Business logic
│   ├── ml/              # ML models
│   ├── model/           # Database entities
│   ├── repository/      # Data access
│   └── security/        # JWT & auth
├── database/
│   ├── schema.sql       # Database structure
│   └── seed_data.sql    # Sample data
└── src/main/resources/
    └── application.properties  # Configuration
```

---

## 💡 Tips

- **Development Mode**: OTP printed in console
- **Production Mode**: Configure SMTP for real emails
- **ML Training**: Requires minimum 10 expenses for anomaly detection, 5 for categorization
- **Feedback Loop**: Correct categories to improve ML accuracy
- **Budget Tracking**: Automatically updates when expenses are added

---

## 🆘 Need Help?

- Check `README.md` for detailed documentation
- Review `API_DOCUMENTATION.md` for all endpoints
- Examine console logs for errors
- Verify MySQL connection and credentials

---

## ✨ Features Included

✅ OTP-based authentication  
✅ JWT token security  
✅ Expense CRUD operations  
✅ Budget management  
✅ ML-powered categorization  
✅ Anomaly detection  
✅ Real-time alerts  
✅ Dashboard analytics  
✅ Excel/CSV reports  
✅ CSV import  
✅ Role-based access  
✅ CORS configuration  

---

**Happy Coding! 🎉**

For issues or questions, check the documentation or create an issue on GitHub.
