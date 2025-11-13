export default function Budgets() {
  return (
    <div className="bg-white p-6 rounded-lg shadow-md max-w-lg mx-auto">
      <h2 className="text-xl font-semibold mb-4">Manage Budget</h2>
      <p className="text-gray-600 mb-4">
        Set your spending limits for each category to track your budget easily.
      </p>
      <form className="space-y-4">
        <input type="text" placeholder="Category" className="w-full p-2 border rounded" />
        <input type="number" placeholder="Budget Limit (₹)" className="w-full p-2 border rounded" />
        <button className="bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700">
          Save Budget
        </button>
      </form>
    </div>
  );
}
