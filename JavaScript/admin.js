(function(){
 const message=document.getElementById("adminMessage"),products=document.getElementById("adminProducts"),bookings=document.getElementById("adminBookings"),form=document.getElementById("productForm");
 const api=window.TravelAPI;
 if(!api||!api.getToken()){location.assign("finalyear-sign%20in-page.html");return;}
 const node=(tag,cls,text)=>{const e=document.createElement(tag);if(cls)e.className=cls;if(text!==undefined)e.textContent=text;return e;};
 const money=(v,c)=>new Intl.NumberFormat("en-IN",{style:"currency",currency:c}).format(v);
 async function load(){
  try{
   const [ps,bs]=await Promise.all([api.request("/api/admin/products"),api.request("/api/admin/bookings")]);
   products.replaceChildren();bookings.replaceChildren();
   if(!ps.length)products.append(node("p","","No offers published."));
   ps.forEach(p=>{
    const row=node("article","admin-row"),info=node("div"),title=node("h3", "",p.name),meta=node("p","",p.type+" · "+money(p.unitPrice,p.currency)+" · "+p.availableUnits+" units");
    info.append(title,meta);const toggle=node("button","admin-action",p.active?"Deactivate":"Activate");toggle.type="button";toggle.addEventListener("click",async()=>{toggle.disabled=true;try{await api.request("/api/admin/products/"+p.id+"/active?active="+(!p.active),{method:"PATCH"});await load();}catch(e){message.textContent=e.message;message.classList.add("error");toggle.disabled=false;}});row.append(info,toggle);products.append(row);
   });
   if(!bs.length)bookings.append(node("p","","No bookings received."));
   bs.forEach(b=>{
    const row=node("article","admin-row"),info=node("div"),title=node("h3","",b.productName),meta=node("p","",b.bookingReference+" · "+b.customerName+" · "+b.travelDate+" · "+money(b.totalAmount,b.currency)),state=node("p","",b.status+" / "+b.fulfilmentStatus);
    info.append(title,meta,state);row.append(info);
    if(b.status==="CONFIRMED"&&b.productType.startsWith("PARTNER_")&&b.fulfilmentStatus==="PARTNER_CONFIRMATION_REQUIRED"){
     const confirm=node("button","admin-action","Supplier confirmed");confirm.type="button";confirm.addEventListener("click",async()=>{confirm.disabled=true;try{await api.request("/api/admin/bookings/"+encodeURIComponent(b.bookingReference)+"/partner-confirmation?confirmed=true",{method:"PATCH"});await load();}catch(e){message.textContent=e.message;message.classList.add("error");confirm.disabled=false;}});row.append(confirm);
    }
    bookings.append(row);
   });
   message.textContent="Protected operations workspace connected.";message.classList.remove("error");
  }catch(e){message.textContent=e.message+" Confirm this account has ADMIN access.";message.classList.add("error");}
 }
 form.addEventListener("submit",async e=>{
  e.preventDefault();const data=Object.fromEntries(new FormData(form).entries());data.unitPrice=Number(data.unitPrice);data.availableUnits=Number(data.availableUnits);data.currency="INR";
  const submit=form.querySelector('button[type="submit"]');submit.disabled=true;
  try{await api.request("/api/admin/products",{method:"POST",body:JSON.stringify(data)});form.reset();message.textContent="Offer published.";await load();}
  catch(err){message.textContent=err.message;message.classList.add("error");}
  finally{submit.disabled=false;}
 });
 load();
})();