-- Seed Data for Smart Expense Planner
USE smart_expense_db;

-- Insert Default Categories
INSERT INTO categories (name, description, icon_name, color_code, is_system_category) VALUES
('Food', 'Food and dining expenses', 'utensils', '#FF6B6B', TRUE),
('Travel', 'Transportation and travel costs', 'plane', '#4ECDC4', TRUE),
('Shopping', 'Shopping and retail purchases', 'shopping-cart', '#45B7D1', TRUE),
('Entertainment', 'Movies, games, and entertainment', 'film', '#FFA07A', TRUE),
('Healthcare', 'Medical and healthcare expenses', 'heart', '#98D8C8', TRUE),
('Education', 'Education and learning costs', 'book', '#F7DC6F', TRUE),
('Utilities', 'Bills and utility payments', 'zap', '#BB8FCE', TRUE),
('Rent', 'Rent and housing costs', 'home', '#85C1E2', TRUE),
('Insurance', 'Insurance premiums', 'shield', '#F8B739', TRUE),
('Other', 'Miscellaneous expenses', 'more-horizontal', '#95A5A6', TRUE);

-- Insert Category Keywords for ML Categorization
INSERT INTO category_keywords (category_id, keyword) VALUES
-- Food keywords
(1, 'restaurant'), (1, 'food'), (1, 'cafe'), (1, 'coffee'), (1, 'lunch'), (1, 'dinner'), (1, 'breakfast'),
(1, 'pizza'), (1, 'burger'), (1, 'grocery'), (1, 'swiggy'), (1, 'zomato'), (1, 'uber eats'),

-- Travel keywords
(2, 'uber'), (2, 'ola'), (2, 'taxi'), (2, 'flight'), (2, 'train'), (2, 'bus'), (2, 'metro'),
(2, 'petrol'), (2, 'fuel'), (2, 'parking'), (2, 'toll'), (2, 'travel'),

-- Shopping keywords
(3, 'amazon'), (3, 'flipkart'), (3, 'shopping'), (3, 'clothes'), (3, 'shoes'), (3, 'electronics'),
(3, 'mall'), (3, 'store'), (3, 'myntra'), (3, 'ajio'),

-- Entertainment keywords
(4, 'movie'), (4, 'cinema'), (4, 'netflix'), (4, 'spotify'), (4, 'game'), (4, 'concert'),
(4, 'theatre'), (4, 'entertainment'), (4, 'bookmyshow'),

-- Healthcare keywords
(5, 'hospital'), (5, 'doctor'), (5, 'medicine'), (5, 'pharmacy'), (5, 'clinic'), (5, 'medical'),
(5, 'health'), (5, 'apollo'), (5, 'practo'),

-- Education keywords
(6, 'course'), (6, 'book'), (6, 'tuition'), (6, 'school'), (6, 'college'), (6, 'education'),
(6, 'udemy'), (6, 'coursera'), (6, 'training'),

-- Utilities keywords
(7, 'electricity'), (7, 'water'), (7, 'gas'), (7, 'internet'), (7, 'phone'), (7, 'mobile'),
(7, 'bill'), (7, 'recharge'), (7, 'broadband'),

-- Rent keywords
(8, 'rent'), (8, 'housing'), (8, 'apartment'), (8, 'flat'), (8, 'maintenance'),

-- Insurance keywords
(9, 'insurance'), (9, 'premium'), (9, 'policy'), (9, 'lic'),

-- Other keywords
(10, 'miscellaneous'), (10, 'other'), (10, 'general');

-- Insert Demo User (Password: password123)
-- BCrypt hash for 'password123'
INSERT INTO users (email, password, full_name, monthly_income, is_active) VALUES
('demo@smartexpense.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Demo User', 50000.00, TRUE);

-- Assign USER role to demo user
INSERT INTO user_roles (user_id, role) VALUES (1, 'USER');

-- Insert Sample Expenses for Demo User
INSERT INTO expenses (user_id, title, amount, category_id, description, expense_date, merchant_name, is_category_verified) VALUES
(1, 'Grocery Shopping', 2500.00, 1, 'Monthly grocery shopping', '2024-11-01', 'Big Bazaar', TRUE),
(1, 'Uber Ride', 350.00, 2, 'Office commute', '2024-11-02', 'Uber', TRUE),
(1, 'Netflix Subscription', 499.00, 4, 'Monthly subscription', '2024-11-03', 'Netflix', TRUE),
(1, 'Restaurant Dinner', 1200.00, 1, 'Dinner with friends', '2024-11-04', 'Barbeque Nation', TRUE),
(1, 'Electricity Bill', 1800.00, 7, 'Monthly electricity bill', '2024-11-05', 'BESCOM', TRUE),
(1, 'Medicine', 850.00, 5, 'Monthly medicines', '2024-11-06', 'Apollo Pharmacy', TRUE),
(1, 'Online Course', 2999.00, 6, 'Udemy course purchase', '2024-11-07', 'Udemy', TRUE),
(1, 'Apartment Rent', 15000.00, 8, 'Monthly rent', '2024-11-01', 'Landlord', TRUE),
(1, 'Shopping', 3500.00, 3, 'Clothes shopping', '2024-11-08', 'Myntra', TRUE),
(1, 'Movie Tickets', 600.00, 4, 'Weekend movie', '2024-11-09', 'PVR Cinemas', TRUE);

-- Insert Sample Budgets for Demo User
INSERT INTO budgets (user_id, category_id, budget_limit, actual_spent, budget_month, alert_threshold) VALUES
(1, 1, 5000.00, 3700.00, '2024-11', 80.0),
(1, 2, 3000.00, 350.00, '2024-11', 80.0),
(1, 3, 5000.00, 3500.00, '2024-11', 80.0),
(1, 4, 2000.00, 1099.00, '2024-11', 80.0),
(1, 7, 2500.00, 1800.00, '2024-11', 80.0),
(1, 8, 15000.00, 15000.00, '2024-11', 90.0);
