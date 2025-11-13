import React from "react";

export default function MetricCard({ title, value, sub, icon }) {
  return (
    <div className="card p-5 flex items-start gap-4">
      {icon && <div className="p-3 rounded-md bg-slate-50">{icon}</div>}
      <div>
        <div className="text-sm text-slate-500">{title}</div>
        <div className="text-2xl font-bold">{value}</div>
        {sub && <div className="text-xs text-slate-500 mt-1">{sub}</div>}
      </div>
    </div>
  );
}
