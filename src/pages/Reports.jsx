import { useEffect, useState } from "react";
import { Pie } from "react-chartjs-2";
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from "chart.js";
import { dashboardAPI } from "../services/api";
import toast from "react-hot-toast";

ChartJS.register(ArcElement, Tooltip, Legend);

export default function Reports() {
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const response = await dashboardAPI.getDashboard();
      setDashboardData(response.data.data);
    } catch (error) {
      console.error("Failed to fetch dashboard data:", error);
      toast.error("Failed to load report data");
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!dashboardData || !dashboardData.categoryExpenses || dashboardData.categoryExpenses.length === 0) {
    return (
      <div className="text-center p-8">
        <p className="text-gray-600">No expense data available</p>
      </div>
    );
  }

  const chartData = {
    labels: dashboardData.categoryExpenses.map((cat) => cat.category),
    datasets: [
      {
        data: dashboardData.categoryExpenses.map((cat) => cat.amount),
        backgroundColor: [
          "#3B82F6", // Blue
          "#10B981", // Green
          "#F59E0B", // Amber
          "#EF4444", // Red
          "#8B5CF6", // Purple
          "#EC4899", // Pink
          "#14B8A6", // Teal
          "#F97316", // Orange
        ],
        borderColor: "#ffffff",
        borderWidth: 2,
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: "bottom",
        labels: {
          padding: 20,
          font: {
            size: 12,
          },
        },
      },
      tooltip: {
        callbacks: {
          label: function (context) {
            const label = context.label || "";
            const value = context.parsed || 0;
            return `${label}: ₹${value.toLocaleString()}`;
          },
        },
      },
    },
  };

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-lg shadow-lg p-8 max-w-3xl mx-auto">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold text-blue-600 mb-2">
            Expense Reports
          </h1>
          <p className="text-gray-600">
            Visual representation of your expenses by category
          </p>
        </div>

        <div className="h-96 flex items-center justify-center">
          <Pie data={chartData} options={chartOptions} />
        </div>

        <div className="mt-8 border-t pt-6">
          <h3 className="text-lg font-semibold text-gray-800 mb-4">
            Category Breakdown
          </h3>
          <div className="space-y-2">
            {dashboardData.categoryExpenses.map((cat, index) => (
              <div
                key={index}
                className="flex justify-between items-center p-3 bg-gray-50 rounded-lg"
              >
                <span className="font-medium text-gray-700">{cat.category}</span>
                <div className="text-right">
                  <span className="font-bold text-gray-900">
                    ₹{cat.amount.toLocaleString()}
                  </span>
                  <span className="text-sm text-gray-500 ml-2">
                    ({cat.percentage.toFixed(1)}%)
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
