import React, { useState, useMemo } from "react";

function Row({ t, onEdit, onDelete }) {
  return (
    <tr className="border-b">
      <td className="px-3 py-2">{t.name}</td>
      <td className="px-3 py-2">₹{t.amount}</td>
      <td className="px-3 py-2">{t.category}</td>
      <td className="px-3 py-2">{t.date}</td>
      <td className="px-3 py-2">
        <button onClick={() => onEdit(t.id)} className="text-blue-600 mr-3">Edit</button>
        <button onClick={() => onDelete(t.id)} className="text-red-600">Delete</button>
      </td>
    </tr>
  );
}

export default function TransactionTable({ items, onEdit, onDelete }) {
  const [q, setQ] = useState("");
  const filtered = useMemo(() => {
    if (!q) return items;
    return items.filter(
      (x) =>
        x.name.toLowerCase().includes(q.toLowerCase()) ||
        x.category.toLowerCase().includes(q.toLowerCase())
    );
  }, [items, q]);

  return (
    <div className="card p-4">
      <div className="flex items-center justify-between mb-3">
        <div className="text-lg font-semibold">Transactions</div>
        <input
          placeholder="Search name or category..."
          value={q}
          onChange={(e) => setQ(e.target.value)}
          className="p-2 border rounded w-64 bg-slate-50"
        />
      </div>

      <div className="overflow-x-auto">
        <table className="w-full table-auto">
          <thead className="bg-slate-50">
            <tr>
              <th className="text-left px-3 py-2">Name</th>
              <th className="text-left px-3 py-2">Amount</th>
              <th className="text-left px-3 py-2">Category</th>
              <th className="text-left px-3 py-2">Date</th>
              <th className="text-left px-3 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((t) => (
              <Row key={t.id} t={t} onEdit={onEdit} onDelete={onDelete} />
            ))}
            {filtered.length === 0 && (
              <tr>
                <td colSpan={5} className="p-4 text-center text-slate-500">
                  No transactions
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
