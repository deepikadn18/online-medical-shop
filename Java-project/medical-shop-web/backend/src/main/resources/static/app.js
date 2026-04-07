const API = "/api";

let currentFilter = "ALL";
let checkoutUnlocked = false;

// ---------------- Tabs ----------------
const tabs = document.querySelectorAll(".tab");
const panels = {
  shop: document.getElementById("panel-shop"),
  cart: document.getElementById("panel-cart"),
  checkout: document.getElementById("panel-checkout"),
  orders: document.getElementById("panel-orders"),
};

function setTab(name) {
  tabs.forEach(t => t.classList.toggle("active", t.dataset.tab === name));
  Object.entries(panels).forEach(([k, el]) => {
    if (el) el.classList.toggle("hidden", k !== name);
  });

  if (name === "shop") loadProducts();
  if (name === "cart") loadCart();
  if (name === "orders") loadOrders();
}

tabs.forEach(t => t.addEventListener("click", () => setTab(t.dataset.tab)));

// ---------------- Toast ----------------
const toastEl = document.getElementById("toast");

function toast(msg, ok = true) {
  if (!toastEl) return;
  toastEl.className = "toast " + (ok ? "ok" : "err");
  toastEl.textContent = msg;
  toastEl.classList.remove("hidden");
  setTimeout(() => toastEl.classList.add("hidden"), 2200);
}

// ---------------- Theme ----------------
const themeToggle = document.getElementById("themeToggle");

function applyTheme(theme) {
  document.documentElement.setAttribute("data-theme", theme);
  localStorage.setItem("theme", theme);
  if (themeToggle) {
    themeToggle.textContent = theme === "light" ? "🌙 Dark" : "☀️ Light";
  }
}

function initTheme() {
  const saved = localStorage.getItem("theme");
  applyTheme(saved === "light" ? "light" : "dark");
}

if (themeToggle) {
  themeToggle.addEventListener("click", () => {
    const current = document.documentElement.getAttribute("data-theme") || "dark";
    applyTheme(current === "dark" ? "light" : "dark");
  });
}

// ---------------- Shop ----------------
const searchInput = document.getElementById("searchInput");
const productsGrid = document.getElementById("productsGrid");
const filterBtns = document.querySelectorAll(".filter-btn");

if (searchInput) {
  searchInput.addEventListener("input", renderProducts);
}

filterBtns.forEach(btn => {
  btn.addEventListener("click", () => {
    filterBtns.forEach(b => b.classList.remove("active"));
    btn.classList.add("active");
    currentFilter = btn.dataset.filter;
    renderProducts();
  });
});

async function loadProducts() {
  try {
    const [humanRes, petRes] = await Promise.all([
      fetch(`${API}/products?type=HUMAN`),
      fetch(`${API}/products?type=PET`)
    ]);

    const humanData = humanRes.ok ? await humanRes.json() : [];
    const petData = petRes.ok ? await petRes.json() : [];

    window.__allProducts = [
      ...(Array.isArray(humanData) ? humanData.map(p => ({ ...p, type: "HUMAN" })) : []),
      ...(Array.isArray(petData) ? petData.map(p => ({ ...p, type: "PET" })) : [])
    ];

    renderProducts();
  } catch (e) {
    console.error("loadProducts error:", e);
    toast("Failed to load products", false);
    if (productsGrid) {
      productsGrid.innerHTML = `<div class="muted">Failed to load products.</div>`;
    }
  }
}

function renderProducts() {
  if (!productsGrid) return;

  const q = (searchInput?.value || "").toLowerCase().trim();

  const products = (window.__allProducts || []).filter(p => {
    const name = (p.name || "").toLowerCase();
    const idStr = String(p.id ?? "");
    return (name.includes(q) || idStr.includes(q)) &&
           (currentFilter === "ALL" || p.type === currentFilter);
  });

  if (!products.length) {
    productsGrid.innerHTML = `<div class="muted">No medicines found.</div>`;
    return;
  }

  productsGrid.innerHTML = products.map(p => {
    const stock = Number(p.stock ?? 0);
    const low = stock > 0 && stock <= 10;
    const out = stock <= 0;

    const badge = out
      ? `<span class="badge warn">Out</span>`
      : low
        ? `<span class="badge warn">Low</span>`
        : `<span class="badge ok">In</span>`;

    return `
      <div class="prod">
        <div class="prod-top">
          <div>
            <div class="prod-name">${escapeHtml(p.name)}</div>
            <div class="muted small">ID: ${p.id} • Type: ${p.type}</div>
          </div>
          <div class="badges">${badge}</div>
        </div>

        <div class="prod-meta">
          <div>₹${Number(p.price ?? 0).toFixed(2)}</div>
          <div>Stock: ${stock}</div>
        </div>

        <div class="prod-actions">
          <input type="number" min="1" value="1" id="qty-${p.type}-${p.id}" ${out ? "disabled" : ""}/>
          <button class="btn primary" type="button" onclick="addToCart(${p.id}, '${p.type}')" ${out ? "disabled" : ""}>
            Add
          </button>
        </div>
      </div>
    `;
  }).join("");
}

window.addToCart = async function addToCart(productId, type) {
  const qty = Number(document.getElementById(`qty-${type}-${productId}`)?.value || 0);

  if (!Number.isFinite(qty) || qty <= 0) {
    toast("Quantity must be > 0", false);
    return;
  }

  try {
    const res = await fetch(`${API}/cart/add`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ productId, quantity: qty, type })
    });

    const data = await res.json().catch(() => ({}));

    if (res.ok && data.ok) {
      toast(data.msg || "Added to cart!", true);
      await loadProducts();
      await loadCart();
    } else {
      toast(data.msg || "Add to cart failed", false);
    }
  } catch (e) {
    console.error(e);
    toast("Add to cart failed", false);
  }
};

// ---------------- Cart ----------------
const cartBody = document.getElementById("cartBody");
const cartTotal = document.getElementById("cartTotal");
const confirmOrderBtn = document.getElementById("confirmOrderBtn");
const cartRefreshBtn = document.getElementById("cartRefreshBtn");
const clearCartBtn = document.getElementById("clearCartBtn");

cartRefreshBtn?.addEventListener("click", loadCart);
clearCartBtn?.addEventListener("click", clearCart);

confirmOrderBtn?.addEventListener("click", async () => {
  const total = await loadCart();
  if (total <= 0) {
    toast("Cart is empty.", false);
    return;
  }

  checkoutUnlocked = true;
  document.getElementById("panel-cart")?.classList.add("hidden");
  document.getElementById("panel-checkout")?.classList.remove("hidden");
  await loadCartIntoCheckout();
});

async function loadCart() {
  try {
    const res = await fetch(`${API}/cart`);
    if (!res.ok) throw new Error(`Cart failed: ${res.status}`);
    const items = await res.json();
    return renderCart(items);
  } catch (e) {
    console.error(e);
    if (cartBody) {
      cartBody.innerHTML = `<tr><td colspan="5" class="muted">Failed to load cart.</td></tr>`;
    }
    if (cartTotal) cartTotal.textContent = "₹0.00";
    toast("Failed to load cart", false);
    return 0;
  }
}

function renderCart(items) {
  if (!cartBody || !cartTotal) return 0;

  cartBody.innerHTML = "";

  if (!Array.isArray(items) || items.length === 0) {
    cartBody.innerHTML = `<tr><td colspan="5" class="muted">Cart is empty.</td></tr>`;
    cartTotal.textContent = "₹0.00";
    return 0;
  }

  let grand = 0;

  for (const it of items) {
    const id = it.productId;
    const name = it.productName;
    const price = Number(it.price || 0);
    const qty = Number(it.quantity || 0);
    const total = Number(it.itemTotal || 0);

    if (!id || !name || qty <= 0) {
      continue;
    }

    grand += total;

    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${id}</td>
      <td>${escapeHtml(name)}</td>
      <td>₹${price.toFixed(2)}</td>
      <td>${qty}</td>
      <td>₹${total.toFixed(2)}</td>
    `;
    cartBody.appendChild(tr);
  }

  if (cartBody.innerHTML.trim() === "") {
    cartBody.innerHTML = `<tr><td colspan="5" class="muted">Cart is empty.</td></tr>`;
    cartTotal.textContent = "₹0.00";
    return 0;
  }

  cartTotal.textContent = `₹${grand.toFixed(2)}`;
  return grand;
}

async function clearCart() {
  try {
    const res = await fetch(`${API}/cart/clear`, { method: "POST" });
    const data = await res.json().catch(() => ({}));
    toast(data.msg || "Cart cleared", !!data.ok);
    checkoutUnlocked = false;
    document.getElementById("panel-checkout")?.classList.add("hidden");
    const total = await loadCart();
    syncCheckoutTotals(total, 0, total);
  } catch (e) {
    console.error(e);
    toast("Failed to clear cart", false);
  }
}

// ---------------- Checkout ----------------
const sumTotal = document.getElementById("sumTotal");
const sumDiscount = document.getElementById("sumDiscount");
const sumFinal = document.getElementById("sumFinal");
const checkoutType = document.getElementById("checkoutType");
const couponInput = document.getElementById("couponInput");
const checkoutBtn = document.getElementById("checkoutBtn");

checkoutBtn?.addEventListener("click", checkout);

function syncCheckoutTotals(total, discount, finalAmount) {
  if (sumTotal) sumTotal.textContent = `₹${Number(total || 0).toFixed(2)}`;
  if (sumDiscount) sumDiscount.textContent = `₹${Number(discount || 0).toFixed(2)}`;
  if (sumFinal) sumFinal.textContent = `₹${Number(finalAmount || 0).toFixed(2)}`;
}

async function loadCartIntoCheckout() {
  const total = await loadCart();
  syncCheckoutTotals(total, 0, total);
}

async function checkout() {
  const type = checkoutType?.value || "HUMAN";
  const coupon = (couponInput?.value || "").trim() || "NO";

  try {
    const res = await fetch(`${API}/checkout`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ type, coupon })
    });

    const data = await res.json().catch(() => ({}));

    if (res.ok && data.ok) {
      syncCheckoutTotals(data.total, data.discount, data.finalAmount);
      toast(`Order #${data.orderId} placed successfully!`, true);

      checkoutUnlocked = false;
      document.getElementById("panel-checkout")?.classList.add("hidden");
      await loadProducts();
      await loadCart();
      await loadOrders();
      setTab("orders");
    } else {
      toast(data.msg || "Checkout failed", false);
    }
  } catch (e) {
    console.error(e);
    toast("Checkout failed", false);
  }
}

// ---------------- Orders ----------------
const ordersBody = document.getElementById("ordersBody");
const ordersRefreshBtn = document.getElementById("ordersRefreshBtn");

ordersRefreshBtn?.addEventListener("click", loadOrders);

async function loadOrders() {
  try {
    const res = await fetch(`${API}/orders`);
    if (!res.ok) throw new Error(`Orders failed: ${res.status}`);

    const orders = await res.json();
    renderOrders(orders);
  } catch (e) {
    console.error(e);
    if (ordersBody) {
      ordersBody.innerHTML = `<tr><td colspan="5" class="muted">Failed to load orders.</td></tr>`;
    }
  }
}

async function toggleOrderItems(orderId, triggerRow) {
  const next = triggerRow.nextElementSibling;

  if (next && next.classList.contains("order-items-row")) {
    next.remove();
    return;
  }

  try {
    const res = await fetch(`${API}/orders/${orderId}/items`);
    if (!res.ok) throw new Error(`Order items failed: ${res.status}`);

    const items = await res.json();

    const detailRow = document.createElement("tr");
    detailRow.className = "order-items-row";

    const content = !Array.isArray(items) || items.length === 0
      ? `<div class="muted">No order items found.</div>`
      : `
        <div class="order-items-box">
          <table class="table inner-table">
            <thead>
              <tr>
                <th>Product</th>
                <th>Price</th>
                <th>Qty</th>
                <th>Item Total</th>
              </tr>
            </thead>
            <tbody>
              ${items.map(it => `
                <tr>
                  <td>${escapeHtml(it.productName ?? "-")}</td>
                  <td>₹${Number(it.price ?? 0).toFixed(2)}</td>
                  <td>${Number(it.quantity ?? 0)}</td>
                  <td>₹${Number(it.itemTotal ?? 0).toFixed(2)}</td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      `;

    detailRow.innerHTML = `<td colspan="5">${content}</td>`;
    triggerRow.insertAdjacentElement("afterend", detailRow);

  } catch (e) {
    console.error(e);
    toast("Failed to load order items", false);
  }
}

function renderOrders(orders) {
  if (!ordersBody) return;

  ordersBody.innerHTML = "";

  if (!Array.isArray(orders) || orders.length === 0) {
    ordersBody.innerHTML = `<tr><td colspan="5" class="muted">No previous orders found.</td></tr>`;
    return;
  }

  for (const o of orders) {
    const tr = document.createElement("tr");
    tr.className = "order-row";
    tr.style.cursor = "pointer";

    tr.innerHTML = `
      <td>${o.orderId ?? "-"}</td>
      <td>₹${Number(o.totalAmount ?? 0).toFixed(2)}</td>
      <td>₹${Number(o.discount ?? 0).toFixed(2)}</td>
      <td>₹${Number(o.finalAmount ?? 0).toFixed(2)}</td>
      <td>${escapeHtml(o.orderDate ?? "-")}</td>
    `;

    tr.addEventListener("click", () => toggleOrderItems(o.orderId, tr));
    ordersBody.appendChild(tr);
  }
}

// ---------------- Utils ----------------
function escapeHtml(s) {
  return String(s ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

// ---------------- Start ----------------
initTheme();
setTab("shop");