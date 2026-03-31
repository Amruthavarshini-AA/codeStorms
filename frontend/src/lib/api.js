const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

function getToken() {
  return localStorage.getItem("token");
}

async function handleResponse(res) {
  const contentType = res.headers.get("content-type") || "";
  let body = null;
  if (contentType.includes("application/json")) {
    body = await res.json();
  } else {
    body = await res.text();
  }

  if (!res.ok) {
    const message =
      body?.message ||
      (typeof body === "string" ? body : "Request failed. Please try again.");
    const fieldErrors = body?.fieldErrors || {};
    const err = new Error(message);
    err.status = res.status;
    err.fieldErrors = fieldErrors;
    throw err;
  }
  return body;
}

export async function apiGet(path) {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: tokenHeaders()
  });
  return handleResponse(res);
}

export async function apiPost(path, payload) {
  const res = await fetch(`${API_BASE}${path}`, {
    method: "POST",
    headers: { ...tokenHeaders(), "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  return handleResponse(res);
}

function tokenHeaders() {
  const token = getToken();
  if (!token) return {};
  return { Authorization: `Bearer ${token}` };
}

