# Smart Expense Planner - API Documentation

Base URL: `http://localhost:8080`

## Authentication

All endpoints except `/api/auth/*` require JWT token in the Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

---

## 1. Authentication Endpoints

### 1.1 Register User
**POST** `/api/auth/register`

**Request Body**:
```json
{
  "email": "user@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "monthlyIncome": 50000.00
}
```

**Response**:
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "message": "User registered successfully",
    "email": "user@example.com"
  }
}
```

### 1.2 Send OTP
**POST** `/api/auth/send-otp`

**Request Body**:
```json
{
  "email": "user@example.com"
}
```

**Response**:
```json
{
  "success": true,
  "message": "OTP sent successfully",
  "data": {
    "message": "OTP sent successfully",
    "email": "user@example.com"
  }
}
```

### 1.3 Login with OTP
**POST** `/api/auth/login`

**Request Body**:
```json
{
  "email": "user@example.com",
  "otp": "123456"
}
```

**Response**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "user@example.com",
    "fullName": "John Doe",
    "roles": ["USER"]
  }
}
```

---

## 2. Expense Endpoints

### 2.1 Create Expense
**POST** `/api/expenses`

**Headers**: `Authorization: Bearer <token>`

**Request Body**:
```json
{
  "title": "Grocery Shopping",
  "amount": 2500.00,
  "categoryId": 1,
  "description": "Monthly groceries",
  "expenseDate": "2024-11-15",
  "merchantName": "Big Bazaar",
  "paymentMethod": "Credit Card",
  "isRecurring": false
}
```

**Response**:
```json
{
  "success": true,
  "message": "Expense created successfully",
  "data": {
    "id": 1,
    "title": "Grocery Shopping",
    "amount": 2500.00,
    "category": {
      "id": 1,
      "name": "Food"
    },
    "predictedCategory": "Food",
    "categoryConfidence": 0.95,
    "isCategoryVerified": true,
    "isAnomaly": false,
    "anomalyScore": -0.2,
    "expenseDate": "2024-11-15",
    "createdAt": "2024-11-15T10:30:00"
  }
}
```

### 2.2 Get All Expenses
**GET** `/api/expenses`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "title": "Grocery Shopping",
      "amount": 2500.00,
      "category": { "id": 1, "name": "Food" },
      "expenseDate": "2024-11-15"
    }
  ]
}
```

### 2.3 Update Expense
**PUT** `/api/expenses/{id}`

**Headers**: `Authorization: Bearer <token>`

**Request Body**: Same as Create Expense

### 2.4 Delete Expense
**DELETE** `/api/expenses/{id}`

**Headers**: `Authorization: Bearer <token>`

### 2.5 Get Expenses by Date Range
**GET** `/api/expenses/date-range?startDate=2024-11-01&endDate=2024-11-30`

**Headers**: `Authorization: Bearer <token>`

### 2.6 Verify/Correct Category (ML Feedback)
**PUT** `/api/expenses/{id}/verify-category?categoryId=2`

**Headers**: `Authorization: Bearer <token>`

---

## 3. Budget Endpoints

### 3.1 Create Budget
**POST** `/api/budgets`

**Headers**: `Authorization: Bearer <token>`

**Request Body**:
```json
{
  "categoryId": 1,
  "budgetLimit": 5000.00,
  "budgetMonth": "2024-11",
  "alertThreshold": 80.0
}
```

**Response**:
```json
{
  "success": true,
  "message": "Budget created successfully",
  "data": {
    "id": 1,
    "category": { "id": 1, "name": "Food" },
    "budgetLimit": 5000.00,
    "actualSpent": 2500.00,
    "budgetMonth": "2024-11",
    "percentageUsed": 50.0,
    "remainingBudget": 2500.00
  }
}
```

### 3.2 Get All Budgets
**GET** `/api/budgets`

**Headers**: `Authorization: Bearer <token>`

### 3.3 Get Budgets by Month
**GET** `/api/budgets/month/2024-11`

**Headers**: `Authorization: Bearer <token>`

### 3.4 Update Budget
**PUT** `/api/budgets/{id}`

**Headers**: `Authorization: Bearer <token>`

### 3.5 Delete Budget
**DELETE** `/api/budgets/{id}`

**Headers**: `Authorization: Bearer <token>`

---

## 4. Dashboard Endpoint

### 4.1 Get Dashboard Data
**GET** `/api/dashboard`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "totalIncome": 50000.00,
    "totalExpenses": 11999.00,
    "remainingBalance": 38001.00,
    "monthlyTrends": [
      { "month": "2024-10", "amount": 8500.00 },
      { "month": "2024-11", "amount": 11999.00 }
    ],
    "categoryExpenses": [
      { "category": "Food", "amount": 3700.00, "percentage": 30.8 },
      { "category": "Rent", "amount": 15000.00, "percentage": 62.5 }
    ],
    "unreadAlertsCount": 3
  }
}
```

---

## 5. Alert Endpoints

### 5.1 Get All Alerts
**GET** `/api/alerts`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "alertType": "ANOMALY_DETECTED",
      "title": "Unusual Transaction Detected",
      "message": "An unusual transaction of ₹5000.00 was detected...",
      "severity": "MEDIUM",
      "isRead": false,
      "createdAt": "2024-11-15T10:30:00"
    }
  ]
}
```

### 5.2 Get Unread Alerts
**GET** `/api/alerts/unread`

**Headers**: `Authorization: Bearer <token>`

### 5.3 Get Unread Count
**GET** `/api/alerts/unread-count`

**Headers**: `Authorization: Bearer <token>`

**Response**:
```json
{
  "success": true,
  "message": "Success",
  "data": 3
}
```

### 5.4 Mark Alert as Read
**PUT** `/api/alerts/{id}/read`

**Headers**: `Authorization: Bearer <token>`

### 5.5 Mark All Alerts as Read
**PUT** `/api/alerts/mark-all-read`

**Headers**: `Authorization: Bearer <token>`

### 5.6 Delete Alert
**DELETE** `/api/alerts/{id}`

**Headers**: `Authorization: Bearer <token>`

---

## 6. Category Endpoints

### 6.1 Get All Categories
**GET** `/api/categories`

**Response**:
```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": 1,
      "name": "Food",
      "description": "Food and dining expenses",
      "iconName": "utensils",
      "colorCode": "#FF6B6B",
      "keywords": ["restaurant", "food", "cafe"]
    }
  ]
}
```

### 6.2 Get Category by ID
**GET** `/api/categories/{id}`

---

## 7. Report Endpoints

### 7.1 Download Excel Report
**GET** `/api/reports/excel?startDate=2024-11-01&endDate=2024-11-30`

**Headers**: `Authorization: Bearer <token>`

**Response**: Excel file download

### 7.2 Download CSV Report
**GET** `/api/reports/csv?startDate=2024-11-01&endDate=2024-11-30`

**Headers**: `Authorization: Bearer <token>`

**Response**: CSV file download

### 7.3 Import CSV
**POST** `/api/reports/import-csv`

**Headers**: 
- `Authorization: Bearer <token>`
- `Content-Type: multipart/form-data`

**Form Data**:
- `file`: CSV file

**CSV Format**:
```csv
Date,Title,Category,Amount,Description,Merchant
2024-11-01,Grocery,Food,2500.00,Monthly groceries,Big Bazaar
```

**Response**:
```json
{
  "success": true,
  "message": "CSV imported successfully",
  "data": {
    "importedCount": 10,
    "totalRows": 10
  }
}
```

---

## Error Responses

All error responses follow this format:

```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

**Common HTTP Status Codes**:
- `200 OK`: Success
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Missing or invalid token
- `403 Forbidden`: Insufficient permissions
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Server error

---

## ML Features

### Anomaly Detection
- Automatically triggered on expense creation
- Uses Isolation Forest algorithm
- Flags unusual transactions based on:
  - Amount deviation from user's pattern
  - Unusual category for user
  - Uncommon transaction timing

### Auto-Categorization
- Predicts category based on:
  - Title, description, merchant name
  - Historical patterns
  - Keyword matching
- Returns confidence score
- Improves with user feedback

### Feedback Loop
When user corrects a category:
```
PUT /api/expenses/{id}/verify-category?categoryId=2
```
The ML model automatically learns from this correction.

---

## Rate Limiting

Currently no rate limiting is implemented. For production, consider:
- 100 requests per minute per user
- 1000 requests per hour per user

---

## CORS Configuration

Allowed origins:
- `http://localhost:3000`
- `http://localhost:5173`
- `http://localhost:5174`

For production, update `SecurityConfig.java` with your frontend URL.

---

## Testing with Postman

1. **Import Collection**: Create a Postman collection with all endpoints
2. **Set Environment Variables**:
   - `base_url`: `http://localhost:8080`
   - `token`: (Set after login)
3. **Authentication Flow**:
   - Send OTP → Login → Save token
   - Use token in subsequent requests

---

## WebSocket Support (Future)

For real-time alerts, WebSocket support can be added:
```
ws://localhost:8080/ws/alerts
```

---

**Last Updated**: November 2024  
**API Version**: 1.0.0
