import { useAuth } from "../context/AuthContext";

export default function Navbar() {
  const { logout } = useAuth();

  const handleLogout = () => {
    logout();
    window.location.reload();
  };

  return (
    <nav className="bg-white shadow-sm px-6 py-4 flex justify-between items-center border-b">
      <h1 className="text-xl font-bold text-gray-800">Smart Expense Planner</h1>

      <button
        onClick={handleLogout}
        className="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded-lg transition-colors font-medium"
      >
        Logout
      </button>
    </nav>
  );
}
