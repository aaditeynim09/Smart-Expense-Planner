export default function ExpenseCard({ title, value, color }) {
  return (
    <div className={`rounded-xl shadow-md text-white p-5 ${color}`}>
      <h3 className="text-sm font-medium opacity-80">{title}</h3>
      <p className="text-2xl font-semibold mt-2">{value}</p>
    </div>
  );
}
