import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiPost } from "../lib/api.js";

export default function LoginPage({ onAuth }) {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const submit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const res = await apiPost("/api/auth/login", { email, password });
      localStorage.setItem("token", res.token);
      localStorage.setItem("email", res.email);
      onAuth(res.token);
      navigate("/");
    } catch (err) {
      setError(err.message || "Login failed");
    }
  };

  return (
    <div className="grid" style={{ maxWidth: 520 }}>
      <div className="card">
        <h3>Login</h3>
        {error ? <div className="error">{error}</div> : null}
        <form onSubmit={submit}>
          <div className="field">
            <label>Email</label>
            <input value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
          <div className="field">
            <label>Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>
          <button className="btn" type="submit">
            Sign In
          </button>
          <div className="subtle" style={{ marginTop: 10 }}>
            Demo user: <b>demo@foodapp.com</b> / <b>Demo1234!</b>
          </div>
        </form>
      </div>
    </div>
  );
}

