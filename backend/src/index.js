const headers = {
  "content-type": "application/json; charset=utf-8",
  "access-control-allow-origin": "*",
  "access-control-allow-methods": "GET,POST,PATCH,DELETE,OPTIONS",
  "access-control-allow-headers": "content-type,authorization,x-admin-key"
};
const reply = (data, status=200) => new Response(JSON.stringify(data), {status,headers});
const error = (message,status=400) => reply({error:message},status);
const str = (v,n=160) => typeof v === "string" ? v.trim().slice(0,n) : "";
const num = v => Number.isFinite(Number(v)) ? Number(v) : 0;
const id = () => crypto.randomUUID();
const enc = b => btoa(String.fromCharCode(...new Uint8Array(b))).replace(/\+/g,"-").replace(/\//g,"_").replace(/=+$/,"");
const dec = s => Uint8Array.from(atob(s.replace(/-/g,"+").replace(/_/g,"/")),c=>c.charCodeAt(0));

async function hashPassword(password,salt=crypto.getRandomValues(new Uint8Array(16))) {
  const key=await crypto.subtle.importKey("raw",new TextEncoder().encode(password),"PBKDF2",false,["deriveBits"]);
  const bits=await crypto.subtle.deriveBits({name:"PBKDF2",salt,iterations:150000,hash:"SHA-256"},key,256);
  return enc(salt)+"."+enc(bits);
}
async function passwordOk(password,stored) {
  const parts=stored.split(".");
  return (await hashPassword(password,dec(parts[0]))).split(".")[1]===parts[1];
}
async function tokenFor(user,secret) {
  const head=enc(new TextEncoder().encode(JSON.stringify({alg:"HS256",typ:"JWT"})));
  const body=enc(new TextEncoder().encode(JSON.stringify({sub:user.id,role:user.role,name:user.name,exp:Math.floor(Date.now()/1000)+604800})));
  const raw=head+"."+body;
  const key=await crypto.subtle.importKey("raw",new TextEncoder().encode(secret),{name:"HMAC",hash:"SHA-256"},false,["sign"]);
  return raw+"."+enc(await crypto.subtle.sign("HMAC",key,new TextEncoder().encode(raw)));
}
async function getUser(req,env) {
  try {
    const t=(req.headers.get("authorization")||"").replace(/^Bearer\s+/i,"");
    const parts=t.split(".");
    if(parts.length!==3) return null;
    const key=await crypto.subtle.importKey("raw",new TextEncoder().encode(env.JWT_SECRET),{name:"HMAC",hash:"SHA-256"},false,["verify"]);
    const ok=await crypto.subtle.verify("HMAC",key,dec(parts[2]),new TextEncoder().encode(parts[0]+"."+parts[1]));
    const p=JSON.parse(new TextDecoder().decode(dec(parts[1])));
    return ok&&p.exp>Date.now()/1000?p:null;
  } catch { return null; }
}
async function readBody(req) { try{return await req.json();}catch{return null;} }
const validPhone = p => /^\+92[0-9]{10}$/.test(p);
const fare = (v,km,tons) => v.rate_type==="per_km" ? Math.round(v.rate_amount*km) : v.rate_type==="per_ton" ? Math.round(v.rate_amount*tons) : v.rate_amount;

export default {
 async fetch(req,env) {
  if(req.method==="OPTIONS") return new Response(null,{headers});
  const u=new URL(req.url), p=u.pathname;
  try {
   if(p==="/health") return reply({ok:true,service:"AETHER LoadConnect API"});
   if(p==="/api/auth/register"&&req.method==="POST") {
    const x=await readBody(req); if(!x)return error("Invalid JSON");
    const name=str(x.name,80),phone=str(x.phone,13),password=String(x.password||"");
    const role=["customer","owner"].includes(x.role)?x.role:"customer";
    if(!name||!validPhone(phone)||password.length<10)return error("Name, +92 phone and 10+ character password required");
    if(await env.DB.prepare("SELECT id FROM users WHERE phone=?").bind(phone).first())return error("Phone already registered",409);
    const user={id:id(),name,phone,role};
    const hash=await hashPassword(password);
    await env.DB.prepare("INSERT INTO users(id,name,phone,email,password_hash,role) VALUES(?,?,?,?,?,?)").bind(user.id,name,phone,str(x.email,120)||null,hash,role).run();
    return reply({token:await tokenFor(user,env.JWT_SECRET),user},201);
   }
   if(p==="/api/auth/login"&&req.method==="POST") {
    const x=await readBody(req);if(!x)return error("Invalid JSON");
    const row=await env.DB.prepare("SELECT id,name,phone,password_hash,role FROM users WHERE phone=?").bind(str(x.phone,13)).first();
    if(!row||!(await passwordOk(String(x.password||""),row.password_hash)))return error("Invalid phone or password",401);
    const user={id:row.id,name:row.name,phone:row.phone,role:row.role};
    return reply({token:await tokenFor(user,env.JWT_SECRET),user});
   }
   if(p==="/api/vehicles"&&req.method==="GET") {
    const type=str(u.searchParams.get("type"),80),cap=Math.max(0,num(u.searchParams.get("min_capacity")));
    const rows=await env.DB.prepare("SELECT id,vehicle_type,capacity_tons,rate_type,rate_amount FROM vehicles WHERE active=1 AND verification_status='approved' AND capacity_tons>=? AND (?='' OR vehicle_type=?) ORDER BY created_at DESC LIMIT 100").bind(cap,type,type).all();
    return reply({vehicles:rows.results});
   }
   if(p==="/api/vehicles"&&req.method==="POST") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);if(a.role!=="owner")return error("Owner account required",403);
    const x=await readBody(req);if(!x)return error("Invalid JSON");
    const vehicle=str(x.vehicle_type,80),reg=str(x.registration_number,40),cap=num(x.capacity_tons),rate=num(x.rate_amount),rt=str(x.rate_type,20),driver=str(x.driver_name,80),phone=str(x.driver_phone,13),lic=str(x.licence_number,60);
    if(!vehicle||!reg||cap<=0||rate<=0||!["per_km","per_ton","fixed"].includes(rt)||!driver||!validPhone(phone)||!lic)return error("Vehicle, verified capacity, rate and licensed driver details are required");
    const vid=id();
    await env.DB.prepare("INSERT INTO vehicles(id,owner_id,vehicle_type,registration_number,capacity_tons,rate_type,rate_amount,driver_name,driver_phone,licence_number,photo_urls) VALUES(?,?,?,?,?,?,?,?,?,?,?)").bind(vid,a.sub,vehicle,reg,cap,rt,rate,driver,phone,lic,JSON.stringify(Array.isArray(x.photo_urls)?x.photo_urls.slice(0,5):[])).run();
    return reply({id:vid,verification_status:"pending"},201);
   }
   if(p==="/api/bookings"&&req.method==="POST") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);if(a.role!=="customer")return error("Customer account required",403);
    const x=await readBody(req);if(!x)return error("Invalid JSON");
    const km=num(x.distance_km),tons=num(x.weight_tons),pickup=str(x.pickup,120),dest=str(x.destination,120);
    if(!pickup||!dest||km<=0||tons<=0)return error("Pickup, destination, distance and weight required");
    const v=await env.DB.prepare("SELECT * FROM vehicles WHERE id=? AND active=1 AND verification_status='approved'").bind(str(x.vehicle_id,50)).first();
    if(!v)return error("Approved vehicle not found",404);if(tons>v.capacity_tons)return error("Load exceeds verified capacity",409);
    const amount=fare(v,km,tons),bid=id(),method=["cash","jazzcash","easypaisa","bank_transfer"].includes(x.payment_method)?x.payment_method:"cash";
    await env.DB.prepare("INSERT INTO bookings(id,customer_id,vehicle_id,pickup,destination,distance_km,weight_tons,quoted_fare,payment_method) VALUES(?,?,?,?,?,?,?,?,?)").bind(bid,a.sub,v.id,pickup,dest,km,tons,amount,method).run();
    return reply({id:bid,quoted_fare:amount,currency:"PKR",status:"requested"},201);
   }
   if(p==="/api/bookings"&&req.method==="GET") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);
    const sql=a.role==="owner"?"SELECT b.* FROM bookings b JOIN vehicles v ON v.id=b.vehicle_id WHERE v.owner_id=? ORDER BY b.created_at DESC LIMIT 100":"SELECT * FROM bookings WHERE customer_id=? ORDER BY created_at DESC LIMIT 100";
    const rows=await env.DB.prepare(sql).bind(a.sub).all();return reply({bookings:rows.results});
   }
   const bm=p.match(/^\/api\/bookings\/([a-f0-9-]+)\/status$/i);
   if(bm&&req.method==="PATCH") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);if(a.role!=="owner")return error("Owner account required",403);
    const x=await readBody(req),status=str(x?.status,20);if(!["accepted","rejected","in_transit","completed"].includes(status))return error("Invalid status");
    const r=await env.DB.prepare("UPDATE bookings SET status=? WHERE id=? AND vehicle_id IN (SELECT id FROM vehicles WHERE owner_id=?)").bind(status,bm[1],a.sub).run();
    if(!r.meta.changes)return error("Booking not found",404);return reply({id:bm[1],status});
   }
   if(p==="/api/empty-trips"&&req.method==="POST") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);if(a.role!=="owner")return error("Owner account required",403);
    const x=await readBody(req);if(!x)return error("Invalid JSON");
    const vid=str(x.vehicle_id,50),origin=str(x.origin,120),dest=str(x.destination,120),date=new Date(x.departure_at),cap=num(x.available_capacity_tons),rate=num(x.rate_amount),rt=str(x.rate_type,20);
    if(!origin||!dest||!vid||Number.isNaN(date.getTime())||date.getTime()<Date.now()||cap<=0||rate<=0||!["per_km","per_ton","fixed"].includes(rt))return error("Valid route, future date, capacity and rate required");
    const v=await env.DB.prepare("SELECT id,capacity_tons FROM vehicles WHERE id=? AND owner_id=? AND verification_status='approved'").bind(vid,a.sub).first();
    if(!v)return error("Only your approved vehicle can post a return trip",403);if(cap>v.capacity_tons)return error("Capacity exceeds verified vehicle capacity");
    const tid=id(),expires=new Date(date.getTime()+12*3600000).toISOString(),consent=x.contact_visible===true?1:0;
    await env.DB.prepare("INSERT INTO empty_trips(id,owner_id,vehicle_id,origin,destination,departure_at,available_capacity_tons,rate_type,rate_amount,contact_visible,expires_at) VALUES(?,?,?,?,?,?,?,?,?,?,?)").bind(tid,a.sub,vid,origin,dest,date.toISOString(),cap,rt,rate,consent,expires).run();
    return reply({id:tid,status:"active",contact_visible:!!consent},201);
   }
   if(p==="/api/empty-trips"&&req.method==="GET") {
    const from=str(u.searchParams.get("from"),120),to=str(u.searchParams.get("to"),120);
    const rows=await env.DB.prepare("SELECT e.id,e.origin,e.destination,e.departure_at,e.available_capacity_tons,e.rate_type,e.rate_amount,e.contact_visible,v.vehicle_type,v.driver_name,v.driver_phone FROM empty_trips e JOIN vehicles v ON v.id=e.vehicle_id WHERE e.status='active' AND datetime(e.expires_at)>CURRENT_TIMESTAMP AND v.verification_status='approved' AND (?='' OR lower(e.origin) LIKE lower(?)) AND (?='' OR lower(e.destination) LIKE lower(?)) ORDER BY e.departure_at LIMIT 100").bind(from,"%"+from+"%",to,"%"+to+"%").all();
    return reply({trips:rows.results.map(({driver_phone,contact_visible,...t})=>({...t,contact_phone:contact_visible?driver_phone:null}))});
   }
   if(p==="/api/empty-trips/mine"&&req.method==="GET") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);if(a.role!=="owner")return error("Owner account required",403);
    const rows=await env.DB.prepare("SELECT * FROM empty_trips WHERE owner_id=? ORDER BY created_at DESC LIMIT 100").bind(a.sub).all();return reply({trips:rows.results});
   }
   const tm=p.match(/^\/api\/empty-trips\/([a-f0-9-]+)$/i);
   if(tm&&req.method==="DELETE") {
    const a=await getUser(req,env);if(!a)return error("Sign in required",401);if(a.role!=="owner")return error("Owner account required",403);
    const r=await env.DB.prepare("UPDATE empty_trips SET status='cancelled' WHERE id=? AND owner_id=? AND status='active'").bind(tm[1],a.sub).run();
    if(!r.meta.changes)return error("Trip not found",404);return reply({id:tm[1],status:"cancelled"});
   }
   const am=p.match(/^\/api\/admin\/vehicles\/([a-f0-9-]+)\/approval$/i);
   if(am&&req.method==="PATCH") {
    if(!env.ADMIN_KEY||req.headers.get("x-admin-key")!==env.ADMIN_KEY)return error("Admin access denied",403);
    const x=await readBody(req),status=str(x?.status,20);if(!["approved","rejected"].includes(status))return error("Status must be approved or rejected");
    const r=await env.DB.prepare("UPDATE vehicles SET verification_status=? WHERE id=?").bind(status,am[1]).run();
    if(!r.meta.changes)return error("Vehicle not found",404);return reply({id:am[1],verification_status:status});
   }
   return error("Route not found",404);
  } catch(e) { return reply({error:"Internal server error"},500); }
 }
};
