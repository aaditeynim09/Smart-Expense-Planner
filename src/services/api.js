import axios from 'axios';

// Create axios instance with base configuration
const api = axios.create({
  baseURL: `${import.meta.env.VITE_API_URL}/api`, // Uses environment variable
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid, redirect to login
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// ✅ AUTH API (Only this section updated — no other APIs touched)
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),

  register: (userData) => api.post('/auth/register', userData),

  // ✅ Send OTP (Correct)
  sendOtp: (emailData) => api.post('/auth/send-otp', emailData),

  // ✅ Verify OTP → your backend uses /auth/login for OTP verification
  verifyOtp: ({ email, otp }) =>
    api.post('/auth/login', { email, otp }),
};

// Dashboard API
export const dashboardAPI = {
  getDashboard: () => api.get('/dashboard'),
};

// Expense API
export const expenseAPI = {
  getExpenses: (params) => api.get('/expenses', { params }),
  createExpense: (expenseData) => api.post('/expenses', expenseData),
  updateExpense: (id, expenseData) => api.put(`/expenses/${id}`, expenseData),
  deleteExpense: (id) => api.delete(`/expenses/${id}`),
  getExpenseById: (id) => api.get(`/expenses/${id}`),
};

// Category API
export const categoryAPI = {
  getCategories: () => api.get('/categories'),
  createCategory: (categoryData) => api.post('/categories', categoryData),
  updateCategory: (id, categoryData) => api.put(`/categories/${id}`, categoryData),
  deleteCategory: (id) => api.delete(`/categories/${id}`),
};

// Budget API
export const budgetAPI = {
  getBudgets: () => api.get('/budgets'),
  createBudget: (budgetData) => api.post('/budgets', budgetData),
  updateBudget: (id, budgetData) => api.put(`/budgets/${id}`, budgetData),
  deleteBudget: (id) => api.delete(`/budgets/${id}`),
  getBudgetById: (id) => api.get(`/budgets/${id}`),
};

// Alert API
export const alertAPI = {
  getAlerts: () => api.get('/alerts'),
  markAsRead: (id) => api.put(`/alerts/${id}/read`),
  deleteAlert: (id) => api.delete(`/alerts/${id}`),
};

// Report API
export const reportAPI = {
  generateReport: (params) => api.get('/reports/generate', { params }),
  exportExpenses: (params) =>
    api.get('/reports/export/expenses', { params, responseType: 'blob' }),
  exportBudgetReport: (params) =>
    api.get('/reports/export/budget', { params, responseType: 'blob' }),
};

export default api;
