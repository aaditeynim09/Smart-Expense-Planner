// src/services/expenseService.js
import {
  expenseAPI,
  categoryAPI,
  budgetAPI,
  dashboardAPI,
  alertAPI,
  reportAPI,
} from "./api";

// Helper to unwrap `{ success, message, data }` or raw data
const unwrap = (res) => (res?.data?.data ?? res?.data ?? res);

/* ===========================
 * Dashboard
 * =========================== */
export const getDashboard = async () => {
  const res = await dashboardAPI.getDashboard();
  return unwrap(res);
};

/* ===========================
 * Expenses
 * =========================== */
export const fetchExpenses = async (params = {}) => {
  const res = await expenseAPI.getExpenses(params);
  return unwrap(res);
};

export const createExpense = async (payload) => {
  const res = await expenseAPI.createExpense(payload);
  return unwrap(res);
};

export const updateExpense = async (id, payload) => {
  const res = await expenseAPI.updateExpense(id, payload);
  return unwrap(res);
};

export const deleteExpense = async (id) => {
  const res = await expenseAPI.deleteExpense(id);
  return unwrap(res);
};

export const getExpenseById = async (id) => {
  const res = await expenseAPI.getExpenseById(id);
  return unwrap(res);
};

/* ===========================
 * Categories
 * =========================== */
export const getCategories = async () => {
  const res = await categoryAPI.getCategories();
  return unwrap(res);
};

export const createCategory = async (payload) => {
  const res = await categoryAPI.createCategory(payload);
  return unwrap(res);
};

export const updateCategory = async (id, payload) => {
  const res = await categoryAPI.updateCategory(id, payload);
  return unwrap(res);
};

export const deleteCategory = async (id) => {
  const res = await categoryAPI.deleteCategory(id);
  return unwrap(res);
};

/* ===========================
 * Budgets
 * =========================== */
export const getBudgets = async () => {
  const res = await budgetAPI.getBudgets();
  return unwrap(res);
};

export const createBudget = async (payload) => {
  const res = await budgetAPI.createBudget(payload);
  return unwrap(res);
};

export const updateBudget = async (id, payload) => {
  const res = await budgetAPI.updateBudget(id, payload);
  return unwrap(res);
};

export const deleteBudget = async (id) => {
  const res = await budgetAPI.deleteBudget(id);
  return unwrap(res);
};

export const getBudgetById = async (id) => {
  const res = await budgetAPI.getBudgetById(id);
  return unwrap(res);
};

/* ===========================
 * Alerts
 * =========================== */
export const getAlerts = async () => {
  const res = await alertAPI.getAlerts();
  return unwrap(res);
};

export const markAlertAsRead = async (id) => {
  const res = await alertAPI.markAsRead(id);
  return unwrap(res);
};

export const deleteAlert = async (id) => {
  const res = await alertAPI.deleteAlert(id);
  return unwrap(res);
};

/* ===========================
 * Reports
 * =========================== */
export const generateReport = async (params) => {
  const res = await reportAPI.generateReport(params);
  return unwrap(res);
};

export const exportExpenses = async (params) => {
  const res = await reportAPI.exportExpenses(params);
  return res?.data;
};

export const exportBudgetReport = async (params) => {
  const res = await reportAPI.exportBudgetReport(params);
  return res?.data;
};
