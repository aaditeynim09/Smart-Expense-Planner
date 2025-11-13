export default function ExpenseTable({ expenses }) {
  return (
    <div className="overflow-x-auto mt-6 bg-white rounded-xl shadow-md p-4">
      <table className="min-w-full text-left text-gray-700">
        <thead>
          <tr className="bg-indigo-100">
            <th className="p-3">Title</th>
            <th className="p-3">Amount (₹)</th>
            <th className="p-3">Category</th>
            <th className="p-3">Date</th>
          </tr>
        </thead>
        <tbody>
          {expenses.length > 0 ? (
            expenses.map((exp, i) => (
              <tr key={i} className="border-t hover:bg-indigo-50">
                <td className="p-3">{exp.title}</td>
                <td className="p-3">{exp.amount}</td>
                <td className="p-3">{exp.category}</td>
                <td className="p-3">{exp.date}</td>
              </tr>
            ))
          ) : (
            <tr>
              <td colSpan="4" className="text-center p-3 text-gray-500">
                No expenses added yet.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}
