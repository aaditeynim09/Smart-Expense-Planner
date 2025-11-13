import { useState, useEffect } from "react";
import AddExpenseModal from "../components/AddExpenseModal";
import ExpenseTable from "../components/ExpenseTable";

export default function AddExpense() {
  const [expenses, setExpenses] = useState([]);
  const [showModal, setShowModal] = useState(false);

  useEffect(() => {
    const saved = JSON.parse(localStorage.getItem("expenses")) || [];
    setExpenses(saved);
  }, []);

  const handleAddExpense = (newExpense) => {
    const updated = [...expenses, newExpense];
    setExpenses(updated);
    localStorage.setItem("expenses", JSON.stringify(updated));
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-semibold text-gray-800">Manage Expenses</h1>
        <button
          onClick={() => setShowModal(true)}
          className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700"
        >
          + Add Expense
        </button>
      </div>

      <ExpenseTable expenses={expenses} />

      {showModal && (
        <AddExpenseModal
          onAddExpense={handleAddExpense}
          onClose={() => setShowModal(false)}
        />
      )}
    </div>
  );
}
