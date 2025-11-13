import { FiHome, FiPlusCircle, FiList, FiDollarSign, FiBarChart2 } from "react-icons/fi";

export default function Sidebar({ activePage, setActivePage }) {
  const menuItems = [
    { name: "Dashboard", key: "dashboard", icon: FiHome },
    { name: "Add Expense", key: "addExpense", icon: FiPlusCircle },
    { name: "View Expenses", key: "viewExpenses", icon: FiList },
    { name: "Income", key: "income", icon: FiDollarSign },
    { name: "Reports", key: "reports", icon: FiBarChart2 },
  ];

  return (
    <aside className="w-64 bg-blue-600 text-white min-h-screen flex flex-col">
      <div className="p-6">
        <h2 className="text-xl font-bold">Smart Expense Planner</h2>
      </div>

      <nav className="flex-1 px-4">
        <ul className="space-y-2">
          {menuItems.map((item) => {
            const Icon = item.icon;
            return (
              <li key={item.key}>
                <button
                  onClick={() => setActivePage(item.key)}
                  className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg transition-colors ${
                    activePage === item.key
                      ? "bg-blue-700 text-white"
                      : "text-blue-100 hover:bg-blue-500 hover:text-white"
                  }`}
                >
                  <Icon className="w-5 h-5" />
                  <span className="font-medium">{item.name}</span>
                </button>
              </li>
            );
          })}
        </ul>
      </nav>
    </aside>
  );
}
