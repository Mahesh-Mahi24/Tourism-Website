(function(){
 const root=document.getElementById("bookingList"),message=document.getElementById("bookingMessage");
 if(!root||!window.TravelAPI)return;
 const params=new URLSearchParams(location.search);
 if(params.get("payment")==="pending")message.textContent="We received a payment response but could not yet verify capture. Check the status below before attempting another payment.";
 if(!window.TravelAPI.getToken()){location.assign("finalyear-sign%20in-page.html");return;}
 const fmt=(v,c)=>new Intl.NumberFormat("en-IN",{style:"currency",currency:c}).format(v);
 window.TravelAPI.myBookings().then(rows=>{
  root.replaceChildren();
  if(!rows.length){const p=document.createElement("p");p.className="booking-empty";p.textContent="No bookings yet. Your next journey is waiting.";root.append(p);return;}
  rows.forEach(b=>{
   const card=document.createElement("article");card.className="booking-row";
   const info=document.createElement("div"),title=document.createElement("h2"),meta=document.createElement("p"),ref=document.createElement("p");
   title.textContent=b.productName;meta.textContent=b.travelDate+(b.endDate?" to "+b.endDate:"")+" · "+b.quantity+" item(s)"+(b.guestCount?" · "+b.guestCount+" guests":"")+(b.pickupLocation?" · "+b.pickupLocation+" → "+b.dropoffLocation:"")+(b.serviceTime?" · "+b.serviceTime:"")+(b.contactPhone?" · "+b.contactPhone:"")+" · "+fmt(b.totalAmount,b.currency);
   ref.textContent="Booking reference: "+b.bookingReference+" · Fulfilment: "+b.fulfilmentStatus;
   info.append(title,meta,ref);const status=document.createElement("span");status.className="booking-row__status";status.textContent=b.status;
   card.append(info,status);
   if(b.status==="PENDING_PAYMENT"){
    const retry=document.createElement("button");retry.type="button";retry.className="live-offer__book";retry.textContent="Retry secure payment";
    retry.addEventListener("click",async()=>{retry.disabled=true;try{await window.TravelAPI.retryPayment(b.bookingReference);}catch(e){window.alert(e.message);retry.disabled=false;}});
    card.append(retry);
   }
   root.append(card);
  });
 }).catch(()=>{root.replaceChildren();const p=document.createElement("p");p.className="booking-empty";p.textContent="Could not load your bookings. Please sign in again.";root.append(p);});
})();