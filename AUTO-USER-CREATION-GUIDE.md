# Auto User Creation with OTP - Setup Guide

## ✅ What Changed

The `AuthService.sendOtp()` method now **automatically creates users** when they request an OTP, eliminating the need for manual registration.

### Key Features:
1. **Auto-provisioning**: New users are created automatically when they enter their email
2. **Default values**: 
   - Full Name: Extracted from email (e.g., "vinaychauhan7238@gmail.com" → "Vinaychauhan7238")
   - Role: "USER" (default)
   - Monthly Income: 0.0
   - Password: null (OTP-only login)
3. **Console logging**: If email service fails, OTP is printed to console for testing
4. **10-minute expiry**: OTP valid for 10 minutes

## 🚀 How to Test

### 1. Start Backend
```bash
cd C:\Users\nimaa\Desktop\smart-expense-backend
java -jar target\smart-expense-planner-1.0.0.jar
```

### 2. Start Frontend
```bash
cd C:\Users\nimaa\Desktop\smart-expense-frontend-main
npm run dev
```

### 3. Test Login Flow
1. Open browser: `http://localhost:5173`
2. Enter **any email** (doesn't need to exist in database)
3. Click "Send OTP"
4. Check:
   - **If email is configured**: Check your email inbox
   - **If email NOT configured**: Check backend console for OTP
5. Enter the OTP
6. Click "Verify & Login"
7. ✅ You're logged in!

## 📝 Example Flow

### First Time User
```
User enters: john.doe@example.com
↓
Backend checks database → User not found
↓
Backend creates new user:
  - Email: john.doe@example.com
  - Full Name: John.doe
  - Role: USER
  - Active: true
↓
Backend generates OTP: 123456
↓
Backend logs to console: "===== OTP for john.doe@example.com: 123456 ====="
↓
User enters OTP → Logged in!
```

### Returning User
```
User enters: john.doe@example.com
↓
Backend finds existing user
↓
Backend generates new OTP: 789012
↓
User enters OTP → Logged in!
```

## 🔍 Backend Console Output

When OTP is sent, you'll see:
```
===== OTP for john.doe@example.com: 123456 =====
```

Copy this OTP and paste it in the frontend.

## 📊 Database Changes

New users are automatically saved with:
```sql
INSERT INTO users (
  email,
  full_name,
  is_active,
  monthly_income,
  password,
  otp_code,
  otp_expiry,
  created_at,
  updated_at
) VALUES (
  'john.doe@example.com',
  'John.doe',
  true,
  0.0,
  NULL,
  '123456',
  '2025-11-07 16:18:00',
  NOW(),
  NOW()
);
```

## ⚙️ Configuration

### Email Service (Optional)
If you want to send real emails, configure your `application.properties`:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

### Without Email Service
The current implementation will:
1. Try to send email
2. If it fails, log OTP to console
3. Continue normally

## 🎯 Benefits

✅ **No registration required** - Users can start immediately  
✅ **Passwordless authentication** - More secure, no password to remember  
✅ **Auto-provisioning** - Reduces friction for new users  
✅ **Console fallback** - Easy testing without email setup  
✅ **Role-based access** - Default USER role assigned automatically

## 🔒 Security Notes

- OTP expires after 10 minutes
- OTP is cleared after successful login
- Email is normalized (lowercase, trimmed)
- Each OTP request generates a new code
- Old OTPs are invalidated when new ones are generated

## 🐛 Troubleshooting

### Issue: "User not found" error
**Solution**: This shouldn't happen anymore. The user is auto-created.

### Issue: OTP not received
**Solution**: Check backend console for the OTP log message.

### Issue: "OTP expired"
**Solution**: Request a new OTP. They expire after 10 minutes.

### Issue: "Invalid OTP"
**Solution**: Make sure you're entering the correct 6-digit code from console/email.

---

**Status**: ✅ Implemented  
**Build**: ✅ Successful  
**Ready to Use**: ✅ YES
