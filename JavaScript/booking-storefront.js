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
    const quantityLabel = el("label", "", product.type === "PARTNER_HOTEL" ? "Rooms" : product.type === "PARTNER_CAB" ? "Passengers" : "Quantity");
    const quantity = el("input"); quantity.type = "number"; quantity.min = "1"; quantity.max = "12"; quantity.value = "1"; quantity.required = true;
    quantityLabel.append(quantity); controls.append(dateLabel, quantityLabel);
    const extra = {};
    let checkOut, guests, pickup, dropoff, pickupTime, contactPhone;
    if (product.type === "PARTNER_HOTEL") {
      const phoneLabel=el("label","","Contact phone");contactPhone=el("input");contactPhone.type="tel";contactPhone.required=true;contactPhone.pattern="[+]?[0-9]{10,15}";contactPhone.placeholder="+919876543210";phoneLabel.append(contactPhone);controls.append(phoneLabel);
      const endLabel=el("label","","Check-out date");checkOut=el("input");checkOut.type="date";checkOut.required=true;checkOut.min=date.min;
      date.addEventListener("change",()=>{checkOut.min=date.value;});endLabel.append(checkOut);
      const guestLabel=el("label","","Guests");guests=el("input");guests.type="number";guests.min="1";guests.max="20";guests.value="2";guests.required=true;guestLabel.append(guests);
      controls.append(endLabel,guestLabel);
    }
    if (product.type === "PARTNER_CAB") {
      const phoneLabel=el("label","","Contact phone");contactPhone=el("input");contactPhone.type="tel";contactPhone.required=true;contactPhone.pattern="[+]?[0-9]{10,15}";contactPhone.placeholder="+919876543210";phoneLabel.append(contactPhone);controls.append(phoneLabel);
      const pickupLabel=el("label","","Pickup location");pickup=el("input");pickup.type="text";pickup.maxLength=240;pickup.required=true;pickup.placeholder="Pickup address";pickupLabel.append(pickup);
      const dropLabel=el("label","","Drop-off location");dropoff=el("input");dropoff.type="text";dropoff.maxLength=240;dropoff.required=true;dropoff.placeholder="Destination address";dropLabel.append(dropoff);
      const timeLabel=el("label","","Pickup time");pickupTime=el("input");pickupTime.type="time";pickupTime.required=true;timeLabel.append(pickupTime);
      controls.append(pickupLabel,dropLabel,timeLabel);
    }
    card.append(controls);
    const button = el("button", "live-offer__book", "Continue to secure checkout");
    button.type = "button"; button.disabled = product.availableUnits < 1;
    button.addEventListener("click", async () => {
      if (!date.value || !quantity.reportValidity()) { date.reportValidity(); return; }
      if (product.type === "PARTNER_HOTEL" && (!contactPhone.reportValidity() || !checkOut.value || checkOut.value <= date.value || !guests.reportValidity())) { if(!checkOut.value || checkOut.value <= date.value) checkOut.reportValidity(); return; }
      if (product.type === "PARTNER_CAB" && (!contactPhone.reportValidity() || !pickup.reportValidity() || !dropoff.reportValidity() || !pickupTime.reportValidity())) return;
      button.disabled = true; button.textContent = "Preparing secure checkout…";
      if (product.type === "PARTNER_HOTEL") Object.assign(extra,{endDate:checkOut.value,guestCount:Number(guests.value),contactPhone:contactPhone.value});
      if (product.type === "PARTNER_CAB") Object.assign(extra,{pickupLocation:pickup.value,dropoffLocation:dropoff.value,serviceTime:pickupTime.value,contactPhone:contactPhone.value});
      try { await window.TravelAPI.startCheckout(product.id, Number(quantity.value), date.value, extra); }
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