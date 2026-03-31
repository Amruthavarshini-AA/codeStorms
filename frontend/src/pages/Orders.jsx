import React, { useEffect, useState } from "react";
import { apiGet, apiPost } from "../lib/api.js";

function money(n) {
  if (n == null) return "0.00";
  return Number(n).toFixed(2);
}

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState("");
  const [detail, setDetail] = useState(null);
  const [loading, setLoading] = useState(false);

  const load = async () => {
    setError("");
    const data = await apiGet("/api/orders");
    setOrders(data);
  };

  useEffect(() => {
    load().catch((e) => setError(e.message || "Failed to load orders"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const cancelOrder = async (id) => {
    const ok = window.confirm("Cancel this order?");
    if (!ok) return;
    setLoading(true);
    setError("");
    try {
      await apiPost(`/api/orders/${id}/cancel`, {});
      await load();
      setDetail(null);
    } catch (e) {
      setError(e.message || "Cancellation failed");
    } finally {
      setLoading(false);
    }
  };

  const viewOrder = async (id) => {
    setLoading(true);
    setError("");
    try {
      const res = await apiGet(`/api/orders/${id}`);
      setDetail(res);
    } catch (e) {
      setError(e.message || "Failed to load order detail");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="grid">
      <div className="card">
        <h3>Order History</h3>
        {error ? <div className="error">{error}</div> : null}

        {orders.length === 0 ? <div className="muted">No orders yet.</div> : null}

        <div className="list">
          {orders.map((o) => (
            <div key={o.orderId} className="menu-item" style={{ marginBottom: 0 }}>
              <div>
                <b>#{o.orderId}</b>
                <div className="muted">
                  Status: {o.status} · Payment: {o.paymentMethod}
                </div>
                <div style={{ marginTop: 6 }}>Total: ₹{money(o.totalPrice)}</div>
              </div>
              <div style={{ display: "flex", flexDirection: "column", gap: 8, minWidth: 160 }}>
                <button className="btn mini" disabled={loading} onClick={() => viewOrder(o.orderId)}>
                  View
                </button>
                <button
                  className="btn mini btn-danger"
                  disabled={loading || o.status !== "CONFIRMED"}
                  onClick={() => cancelOrder(o.orderId)}
                  title={o.status !== "CONFIRMED" ? "Only CONFIRMED orders can be cancelled" : ""}
                >
                  Cancel
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {detail ? (
        <div className="card">
          <h3>Order Detail</h3>
          <div className="muted">
            Order #{detail.orderId} · {detail.status} · {detail.paymentMethod}
          </div>
          <div style={{ marginTop: 10 }}>
            Total: <b>₹{money(detail.totalPrice)}</b>
          </div>

          <div style={{ marginTop: 14 }}>
            <h4 style={{ margin: "0 0 10px" }}>Items</h4>
            <div className="list">
              {detail.items.map((it, idx) => (
                <div key={idx} className="order-line">
                  <span>
                    {it.menuItemName} <span className="muted">x {it.quantity}</span>
                  </span>
                  <span>₹{money(it.lineTotal)}</span>
                </div>
              ))}
            </div>
          </div>
          <div style={{ marginTop: 14 }}>
            <button className="btn" onClick={() => setDetail(null)}>
              Close
            </button>
          </div>
        </div>
      ) : null}
    </div>
  );
}

