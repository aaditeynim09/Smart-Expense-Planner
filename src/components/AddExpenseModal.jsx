import { useState } from "react";
import { motion } from "framer-motion";
import toast from "react-hot-toast";

export default function AddExpenseModal({ onAddExpense, onClose }) {
  const [expense, setExpense] = useState({
    title: "",
    amount: "",
    category: "",
    date: "",
  });

  const handleChange = (e) => {
    setExpense({ ...expense, [e.target.name]: e.target.value });
  };

  const handleSubmit = (e) => {
    e.preventDefault();

    if (!expense.title || !expense.amount || !expense.category || !expense.date) {
      toast.error("⚠️ Please fill all fields!");
      return;
    }

    if (expense.amount <= 0) {
      toast.error("Amount must be greater than 0!");
      return;
    }

    onAddExpense(expense);
    setExpense({ title: "", amount: "", category: "", date: "" });
    toast.success("✅ Expense Added Successfully!");
    onClose();
  };

  return (
    <motion.div
      className="fixed inset-0 flex items-center justify-center bg-black bg-opacity-50 z-50"
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
    >
      <motion.div
        className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg w-96"
        initial={{ scale: 0.9 }}
        animate={{ scale: 1 }}
      >
        <h2 className="text-xl font-semibold mb-4 text-gray-700 dark:text-gray-200">
          Add New Expense
        </h2>
        <form onSubmit={handleSubmit} className="space-y-4">
          <input
            type="text"
            name="title"
            placeholder="Expense Title"
            value={expense.title}
            onChange={handleChange}
            className="w-full p-2 border rounded dark:bg-gray-700 dark:border-gray-600"
          />
          <input
            type="number"
            name="amount"
            placeholder="Amount (₹)"
            value={expense.amount}
            onChange={handleChange}
            className="w-full p-2 border rounded dark:bg-gray-700 dark:border-gray-600"
          />
          <input
            type="text"
            name="category"
            placeholder="Category (Food, Travel, etc.)"
            value={expense.category}
            onChange={handleChange}
            className="w-full p-2 border rounded dark:bg-gray-700 dark:border-gray-600"
          />
          <input
            type="date"
            name="date"
            value={expense.date}
            onChange={handleChange}
            className="w-full p-2 border rounded dark:bg-gray-700 dark:border-gray-600"
          />
          <div className="flex justify-end gap-2 pt-3">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 bg-gray-300 dark:bg-gray-600 rounded-lg"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg"
            >
              Add Expense
            </button>
          </div>
        </form>
      </motion.div>
    </motion.div>
  );
}
