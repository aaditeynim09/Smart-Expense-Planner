import React from "react";
import ReactDOM from "react-dom/client";
import App from "./App.jsx";
import "./index.css";
import { Toaster } from "react-hot-toast";
import { BrowserRouter } from "react-router-dom";

// Optional global exposure (not mandatory)
window.API_BASE = import.meta.env.VITE_API_URL;

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode>

    {/* ✅ Debug line — this is what I asked you to add */}
    {console.log("VITE_API_URL =", import.meta.env.VITE_API_URL)}

    <BrowserRouter>
      <App />
      <Toaster
        position="top-right"
        toastOptions={{
          success: {
            style: { background: "#4ade80", color: "#000" },
          },
          error: {
            style: { background: "#f87171", color: "#fff" },
          },
        }}
      />
    </BrowserRouter>
  </React.StrictMode>
);
