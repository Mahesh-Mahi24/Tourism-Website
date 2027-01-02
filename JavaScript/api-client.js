/* Incredible India API client — configure TRAVEL_API_BASE before deployment. */
(function () {
  "use strict";
  const API = window.TRAVEL_API_BASE || "http://localhost:8080";
  const tokenKey = "ii_access_token";

  async function request(path, options = {}) {
    const headers = new Headers(options.headers || {});
    headers.set("Content-Type", "application/json");
    const token = sessionStorage.getItem(tokenKey);
    if (token) headers.set("Authorization", "Bearer " + token);
    const response = await fetch(API + path, { ...options, headers });
    const payload = response.status === 204 ? null : await response.json().catch(() => null);
    if (!response.ok) throw new Error(payload?.message || payload?.error || "Something went wrong. Please try again.");
    return payload;
  }

  window.TravelAPI = Object.freeze({
    request,
    getToken: () => sessionStorage.getItem(tokenKey),
    logout: () => sessionStorage.removeItem(tokenKey),
    products: () => request("/api/catalog/products"),
    myBookings: () => request("/api/bookings/mine"),
    checkout: (productId, quantity, travelDate) =>
      request("/api/bookings/checkout", { method: "POST", body: JSON.stringify({ productId, quantity, travelDate }) }),
    verifyPayment: (details) =>
      request("/api/bookings/verify-payment", { method: "POST", body: JSON.stringify(details) })
  });

  const forms = [
    { selector: ".sign-in-form", endpoint: "/api/auth/login", fields: ["email", "password"] },
    { selector: ".sign-up-form", endpoint: "/api/auth/register", fields: ["fullName", "email", "password"] }
  ];

  forms.forEach(({ selector, endpoint, fields }) => {
    const form = document.querySelector(selector);
    if (!form) return;
    form.addEventListener("submit", async event => {
      event.preventDefault();
      const feedback = form.querySelector("[data-auth-feedback]");
      const button = form.querySelector('button[type="submit"]');
      const data = Object.fromEntries(new FormData(form).entries());
      if (feedback) { feedback.textContent = ""; feedback.classList.remove("is-error"); }
      if (button) button.disabled = true;
      try {
        const result = await request(endpoint, { method: "POST", body: JSON.stringify(Object.fromEntries(fields.map(k => [k, data[k]]))) });
        sessionStorage.setItem(tokenKey, result.accessToken);
        window.location.assign("finalyear-destinations.html");
      } catch (error) {
        if (feedback) { feedback.textContent = error.message; feedback.classList.add("is-error"); }
      } finally {
        if (button) button.disabled = false;
      }
    });
  });
})();
