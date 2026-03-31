import React, { useEffect, useMemo, useState } from "react";
import { Navigate, Route, Routes, useNavigate } from "react-router-dom";
import LoginPage from "./pages/Login.jsx";
import SignupPage from "./pages/Signup.jsx";
import CatalogPage from "./pages/Catalog.jsx";
import OrdersPage from "./pages/Orders.jsx";

function Header({ token, onLogout }) {
  const navigate = useNavigate();
  return (
    <div className="topbar">
      <div className="brand" onClick={() => navigate("/")} style={{ cursor: "pointer" }}>
        Food Ordering
      </div>
      <div className="topbar-right">
        {token ? (
          <>
            <button className="btn btn-ghost" onClick={() => navigate("/orders")}>
              Orders
            </button>
            <button className="btn btn-danger" onClick={onLogout}>
              Logout
            </button>
          </>
        ) : (
          <>
            <button className="btn btn-ghost" onClick={() => navigate("/login")}>
              Login
            </button>
            <button className="btn btn-ghost" onClick={() => navigate("/signup")}>
              Sign Up
            </button>
          </>
        )}
      </div>
    </div>
  );
}

function Protected({ token, children }) {
  if (!token) return <Navigate to="/login" replace />;
  return children;
}

export default function App() {
  const navigate = useNavigate();
  const [token, setToken] = useState(() => localStorage.getItem("token"));

  useEffect(() => {
    const t = localStorage.getItem("token");
    setToken(t);
  }, []);

  const onLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("email");
    setToken(null);
    navigate("/login");
  };

  const email = useMemo(() => localStorage.getItem("email"), [token]);

  return (
    <div className="app">
      <Header token={token} onLogout={onLogout} />
      <div className="container">
        {token ? (
          <div className="subtle">
            Signed in as <b>{email || "user"}</b>
          </div>
        ) : (
          <div className="subtle">Sign in to place orders.</div>
        )}

        <Routes>
          <Route
            path="/"
            element={
              <Protected token={token}>
                <CatalogPage />
              </Protected>
            }
          />
          <Route path="/login" element={<LoginPage onAuth={setToken} />} />
          <Route path="/signup" element={<SignupPage onAuth={setToken} />} />
          <Route
            path="/orders"
            element={
              <Protected token={token}>
                <OrdersPage />
              </Protected>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
    </div>
  );
}

