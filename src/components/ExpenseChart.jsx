import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Legend,
} from "recharts";

export default function ExpenseChart({ expenses }) {
  if (!expenses || expenses.length === 0)
    return <p className="text-gray-500 text-center">No expense data available.</p>;

  // Group by month
  const monthlyData = expenses.reduce((acc, exp) => {
    const month = new Date(exp.date).toLocaleString("default", { month: "short" });
    acc[month] = (acc[month] || 0) + parseFloat(exp.amount);
    return acc;
  }, {});

  const categoryData = expenses.reduce((acc, exp) => {
    acc[exp.category] = (acc[exp.category] || 0) + parseFloat(exp.amount);
    return acc;
  }, {});

  const COLORS = ["#4f46e5", "#10b981", "#f59e0b", "#ef4444", "#3b82f6", "#8b5cf6"];

  return (
    <div className="space-y-8">
      {/* Line Chart */}
      <div className="bg-white p-5 rounded-xl shadow-md">
        <h3 className="text-lg font-semibold mb-3 text-gray-700">Monthly Expense Overview</h3>
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={Object.entries(monthlyData).map(([month, amount]) => ({ month, amount }))}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="month" />
            <YAxis />
            <Tooltip />
            <Line type="monotone" dataKey="amount" stroke="#4f46e5" strokeWidth={2} />
          </LineChart>
        </ResponsiveContainer>
      </div>

      {/* Pie Chart */}
      <div className="bg-white p-5 rounded-xl shadow-md">
        <h3 className="text-lg font-semibold mb-3 text-gray-700">Category-wise Expense Split</h3>
        <ResponsiveContainer width="100%" height={300}>
          <PieChart>
            <Pie
              data={Object.entries(categoryData).map(([category, amount]) => ({ category, amount }))}
              dataKey="amount"
              nameKey="category"
              outerRadius={100}
              label
            >
              {Object.keys(categoryData).map((_, index) => (
                <Cell key={index} fill={COLORS[index % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip />
            <Legend />
          </PieChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
