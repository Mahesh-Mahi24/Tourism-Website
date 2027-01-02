(function () {
  "use strict";
  const root = document.getElementById("liveOffers");
  if (!root || !window.TravelAPI) return;
  const money = (amount, currency) => new Intl.NumberFormat("en-IN", { style: "currency", currency }).format(amount);
  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
  }
  function render(product) {
    const card = el("article", "live-offer");
    card.append(el("span", "live-offer__type", product.type.replaceAll("_", " ")));
    card.append(el("h3", "", product.name));
    card.append(el("p", "live-offer__description", product.description));
    const price = el("p", "live-offer__price", money(product.unitPrice, product.currency));
    price.append(el("small", "", "Per traveller / unit"));
    card.append(price);
    const controls = el("div", "live-offer__controls");
    const dateLabel = el("label", "", "Travel date");
    const date = el("input"); date.type = "date"; date.required = true; date.min = new Date(Date.now() + 86400000).toISOString().slice(0,10);
    dateLabel.append(date);
    const quantityLabel = el("label", "", "Quantity");
    const quantity = el("input"); quantity.type = "number"; quantity.min = "1"; quantity.max = "12"; quantity.value = "1"; quantity.required = true;
    quantityLabel.append(quantity); controls.append(dateLabel, quantityLabel); card.append(controls);
    const button = el("button", "live-offer__book", "Continue to secure checkout");
    button.type = "button"; button.disabled = product.availableUnits < 1;
    button.addEventListener("click", async () => {
      if (!date.value || !quantity.reportValidity()) { date.reportValidity(); return; }
      button.disabled = true; button.textContent = "Preparing secure checkout…";
      try { await window.TravelAPI.startCheckout(product.id, Number(quantity.value), date.value); }
      catch (error) { window.alert(error.message); }
      finally { button.disabled = false; button.textContent = "Continue to secure checkout"; }
    });
    card.append(button);
    card.append(el("p", "live-offer__notice", product.type.startsWith("PARTNER_") ? "Partner service · supplier confirmation is required after payment." : "First-party package · operated by our travel team."));
    return card;
  }
  window.TravelAPI.products().then(products => {
    root.replaceChildren();
    if (!products.length) { root.append(el("p", "live-offers__state", "New journeys are being prepared. Please check back soon.")); return; }
    products.forEach(product => root.append(render(product)));
  }).catch(() => root.replaceChildren(el("p", "live-offers__state", "Live availability is temporarily unavailable. Please try again shortly.")));
})();