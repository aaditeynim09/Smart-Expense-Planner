import { useEffect, useState } from "react";
import { dashboardAPI } from "../services/api";
import toast from "react-hot-toast";

export default function Dashboard() {
  const [loading, setLoading] = useState(true);
  const [data, setData] = useState({
    totalIncome: 0,
    totalExpenses: 0,
    remainingBalance: 0,
    monthlyTrends: [],
    categoryExpenses: [],
  });

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const res = await dashboardAPI.getDashboard();
      console.log("Dashboard API response:", res.data); // 👈 add this to confirm API call
      const payload = res.data?.data || res.data;
      setData(payload);
    } catch (err) {
      console.error("Error fetching dashboard:", err);
      toast.error("Failed to load dashboard");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  if (loading) return <div>Loading Dashboard...</div>;

  return (
    <div className="space-y-6">
      <h2 className="text-2xl font-bold">Smart Expense Planner</h2>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card title="Total Income" value={`₹${data.totalIncome}`} />
        <Card title="Total Expenses" value={`₹${data.totalExpenses}`} />
        <Card title="Remaining Balance" value={`₹${data.remainingBalance}`} />
      </div>

      <div className="bg-white p-4 rounded shadow">
        <h3 className="text-lg font-semibold mb-3">Monthly Expense Overview</h3>
        {data.monthlyTrends?.length ? (
          <ul className="list-disc pl-6">
            {data.monthlyTrends.map((m, i) => (
              <li key={i}>{m.month}: ₹{m.amount}</li>
            ))}
          </ul>
        ) : (
          <div className="text-gray-500">No trend data</div>
        )}
      </div>
    </div>
  );
}

function Card({ title, value }) {
  return (
    <div className="bg-white p-4 rounded shadow text-center">
      <p className="text-gray-500">{title}</p>
      <h3 className="text-2xl font-semibold">{value}</h3>
    </div>
  );
}
