import { useState } from "react";
import toast from "react-hot-toast";

export default function Income() {
  const [income, setIncome] = useState("");
  const [source, setSource] = useState("");

  const handleSubmit = (e) => {
    e.preventDefault();
    
    if (!income || !source) {
      toast.error("Please fill all fields");
      return;
    }

    // For now, just save to localStorage
    const currentIncome = parseFloat(localStorage.getItem("totalIncome") || "0");
    const newIncome = currentIncome + parseFloat(income);
    localStorage.setItem("totalIncome", newIncome.toString());

    toast.success("Income added successfully");
    setIncome("");
    setSource("");
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Add Income</h1>

      <div className="bg-white rounded-lg shadow-md p-6 max-w-2xl">
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Income Source
            </label>
            <input
              type="text"
              value={source}
              onChange={(e) => setSource(e.target.value)}
              placeholder="e.g., Salary, Freelance, etc."
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Amount (₹)
            </label>
            <input
              type="number"
              value={income}
              onChange={(e) => setIncome(e.target.value)}
              placeholder="Enter amount"
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>

          <button
            type="submit"
            className="w-full bg-blue-600 hover:bg-blue-700 text-white font-medium py-2 px-4 rounded-lg transition-colors"
          >
            Add Income
          </button>
        </form>
      </div>

      <div className="bg-white rounded-lg shadow-md p-6 max-w-2xl">
        <h2 className="text-lg font-semibold text-gray-800 mb-4">Total Income</h2>
        <p className="text-3xl font-bold text-green-600">
          ₹{parseFloat(localStorage.getItem("totalIncome") || "0").toLocaleString()}
        </p>
      </div>
    </div>
  );
}
