import React, { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiGet, apiPost } from "../lib/api.js";

function money(n) {
  if (n == null) return "0.00";
  return Number(n).toFixed(2);
}

export default function CatalogPage() {
  const navigate = useNavigate();

  const [brands, setBrands] = useState([]);
  const [categories, setCategories] = useState([]);
  const [restaurants, setRestaurants] = useState([]);
  const [menuItems, setMenuItems] = useState([]);

  const [brandId, setBrandId] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [restaurantId, setRestaurantId] = useState("");

  const [cart, setCart] = useState([]); // {menuItemId, name, price, quantity}
  const [error, setError] = useState("");

  const [paymentOpen, setPaymentOpen] = useState(false);
  const [paymentMethod, setPaymentMethod] = useState("CASH_ON_DELIVERY");
  const [placing, setPlacing] = useState(false);
  const [orderSuccess, setOrderSuccess] = useState(null);

  const cartTotal = useMemo(() => {
    return cart.reduce((sum, it) => sum + it.price * it.quantity, 0);
  }, [cart]);

  const token = localStorage.getItem("token");
  const requireToken = () => {
    if (!token) navigate("/login");
  };

  const refreshBrands = async () => {
    setError("");
    const data = await apiGet("/api/catalog/brands");
    setBrands(data);
  };

  useEffect(() => {
    requireToken();
    refreshBrands().catch((e) => setError(e.message || "Failed to load catalog"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    if (!brandId) return;
    setError("");
    setCategoryId("");
    setRestaurantId("");
    setRestaurants([]);
    setMenuItems([]);
    apiGet(`/api/catalog/categories?brandId=${brandId}`)
      .then(setCategories)
      .catch((e) => setError(e.message || "Failed to load categories"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [brandId]);

  useEffect(() => {
    if (!brandId || !categoryId) return;
    setError("");
    setRestaurantId("");
    setMenuItems([]);
    apiGet(`/api/catalog/restaurants?brandId=${brandId}&categoryId=${categoryId}`)
      .then(setRestaurants)
      .catch((e) => setError(e.message || "Failed to load restaurants"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [brandId, categoryId]);

  useEffect(() => {
    if (!restaurantId) return;
    setError("");
    apiGet(`/api/catalog/menu?restaurantId=${restaurantId}`)
      .then(setMenuItems)
      .catch((e) => setError(e.message || "Failed to load menu"));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [restaurantId]);

  const getCartQty = (menuItemId) => {
    return cart.find((x) => x.menuItemId === menuItemId)?.quantity || 0;
  };

  const addToCart = (item, delta) => {
    setError("");
    setCart((prev) => {
      const next = [...prev];
      const idx = next.findIndex((x) => x.menuItemId === item.id);
      const newQty = (idx >= 0 ? next[idx].quantity : 0) + delta;
      if (newQty <= 0) {
        if (idx >= 0) next.splice(idx, 1);
        return next;
      }
      const maxStock = item.stockQuantity ?? 999999;
      const cappedQty = Math.min(newQty, maxStock);
      if (idx >= 0) next[idx] = { ...next[idx], quantity: cappedQty };
      else next.push({ menuItemId: item.id, name: item.name, price: item.price, quantity: cappedQty });
      return next;
    });
  };

  const adjustCartQuantity = (menuItemId, delta) => {
    setError("");
    setCart((prev) => {
      const next = [...prev];
      const idx = next.findIndex((x) => x.menuItemId === menuItemId);
      if (idx < 0) return prev;
      const newQty = next[idx].quantity + delta;
      if (newQty <= 0) {
        next.splice(idx, 1);
      } else {
        next[idx] = { ...next[idx], quantity: newQty };
      }
      return next;
    });
  };

  const placeOrder = async () => {
    setPlacing(true);
    setError("");
    try {
      const payload = {
        paymentMethod,
        items: cart.map((it) => ({ menuItemId: it.menuItemId, quantity: it.quantity }))
      };
      const res = await apiPost("/api/orders", payload);
      setOrderSuccess(res);
      setCart([]);
      setPaymentOpen(false);
      navigate("/orders");
    } catch (e) {
      setError(e.message || "Order failed");
    } finally {
      setPlacing(false);
    }
  };

  return (
    <div className="grid grid-2">
      <div className="grid">
        <div className="card">
          <h3>Menu</h3>

          <div className="row" style={{ gap: 12, flexWrap: "wrap" }}>
            <div style={{ flex: "1 1 220px" }}>
              <div className="field">
                <label>Brand</label>
                <select value={brandId} onChange={(e) => setBrandId(e.target.value)}>
                  <option value="">Select...</option>
                  {brands.map((b) => (
                    <option key={b.id} value={b.id}>
                      {b.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>
            <div style={{ flex: "1 1 220px" }}>
              <div className="field">
                <label>Category</label>
                <select
                  value={categoryId}
                  onChange={(e) => setCategoryId(e.target.value)}
                  disabled={!brandId}
                >
                  <option value="">Select...</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>
            <div style={{ flex: "1 1 220px" }}>
              <div className="field">
                <label>Restaurant</label>
                <select
                  value={restaurantId}
                  onChange={(e) => setRestaurantId(e.target.value)}
                  disabled={!categoryId}
                >
                  <option value="">Select...</option>
                  {restaurants.map((r) => (
                    <option key={r.id} value={r.id}>
                      {r.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>
          </div>

          {error ? <div className="error">{error}</div> : null}

          <div style={{ marginTop: 14 }}>
            {menuItems.map((mi) => (
              <div key={mi.id} className="menu-item">
                <div>
                  <b>{mi.name}</b>
                  <div className="desc">{mi.description}</div>
                  <div className="muted">
                    Price: ₹{money(mi.price)} · In stock: {mi.stockQuantity}
                  </div>
                </div>
                <div>
                  <div className="qty-stepper">
                    <button
                      className="btn mini"
                      onClick={() => addToCart(mi, -1)}
                      disabled={getCartQty(mi.id) <= 0}
                    >
                      -
                    </button>
                    <div style={{ minWidth: 36, textAlign: "center" }}>
                      <b>{getCartQty(mi.id)}</b>
                    </div>
                    <button
                      className="btn mini"
                      onClick={() => addToCart(mi, +1)}
                      disabled={getCartQty(mi.id) >= mi.stockQuantity}
                    >
                      +
                    </button>
                  </div>
                </div>
              </div>
            ))}
            {menuItems.length === 0 ? <div className="muted">Select brand/category/restaurant to view menu.</div> : null}
          </div>
        </div>
      </div>

      <div className="card">
        <h3>Your Cart</h3>
        {cart.length === 0 ? <div className="muted">Cart is empty.</div> : null}

        {cart.map((it) => (
          <div key={it.menuItemId} style={{ marginBottom: 10 }}>
            <div className="order-line">
              <span>
                <b>{it.name}</b> <span className="muted">x {it.quantity}</span>
              </span>
              <span>₹{money(it.price * it.quantity)}</span>
            </div>
            <div className="row" style={{ marginTop: 6 }}>
              <button className="btn mini" onClick={() => adjustCartQuantity(it.menuItemId, -1)}>
                -
              </button>
              <div style={{ flex: 1 }} className="muted">
                Unit: ₹{money(it.price)}
              </div>
              <button className="btn mini" onClick={() => adjustCartQuantity(it.menuItemId, +1)}>
                +
              </button>
            </div>
          </div>
        ))}

        <div style={{ marginTop: 18, borderTop: "1px solid rgba(255,255,255,0.08)", paddingTop: 12 }}>
          <div className="order-line">
            <span>Total</span>
            <span>
              <b>₹{money(cartTotal)}</b>
            </span>
          </div>
          <button
            className="btn"
            style={{ width: "100%", marginTop: 12 }}
            onClick={() => setPaymentOpen(true)}
            disabled={cart.length === 0 || placing}
          >
            Checkout
          </button>
        </div>

        {orderSuccess ? (
          <div className="ok" style={{ marginTop: 12 }}>
            Order placed: #{orderSuccess.orderId} · Status: {orderSuccess.status}
          </div>
        ) : null}
      </div>

      {paymentOpen ? (
        <div className="modal-overlay" onClick={() => (placing ? null : setPaymentOpen(false))}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3 style={{ marginTop: 0 }}>Payment</h3>
            {error ? <div className="error">{error}</div> : null}

            <div className="radio-row">
              <input
                type="radio"
                name="pm"
                checked={paymentMethod === "CASH_ON_DELIVERY"}
                onChange={() => setPaymentMethod("CASH_ON_DELIVERY")}
              />
              <div>
                <b>Cash on Delivery</b>
                <div className="muted">Pay at doorstep.</div>
              </div>
            </div>
            <div className="radio-row">
              <input
                type="radio"
                name="pm"
                checked={paymentMethod === "NET_BANKING"}
                onChange={() => setPaymentMethod("NET_BANKING")}
              />
              <div>
                <b>Net Banking</b>
                <div className="muted">Demo popup only (no real payment).</div>
              </div>
            </div>

            <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
              <button className="btn btn-ghost" onClick={() => setPaymentOpen(false)} disabled={placing}>
                Cancel
              </button>
              <button className="btn" style={{ flex: 1 }} onClick={placeOrder} disabled={placing}>
                {placing ? "Placing..." : `Confirm Order (₹${money(cartTotal)})`}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </div>
  );
}

