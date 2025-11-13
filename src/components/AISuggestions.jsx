// src/components/AISuggestions.jsx
import React from "react";

export default function AISuggestions({ children }) {
  return (
    <div className="bg-white p-6 rounded-lg shadow-sm border border-gray-100">
      <h3 className="text-lg font-semibold mb-3 text-blue-600">
        Smart Insights 💡
      </h3>
      {children ? (
        <div>{children}</div>
      ) : (
        <p className="text-slate-600">No insights available yet.</p>
      )}
    </div>
  );
}
