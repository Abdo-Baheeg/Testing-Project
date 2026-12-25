// Shared data and rules used by login.html, dashboard.html and admin.html
const KEY="bankDB",LIMIT=1000;
const T={Unverified:{Verify:"Verified",Close:"Closed"},Verified:{Suspend:"Suspended",Close:"Closed"},Suspended:{Appeal:"Verified",Close:"Closed"},Closed:{}};
const $=id=>document.getElementById(id);
const esc=s=>String(s).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const fmt=n=>"$"+n.toLocaleString("en-US",{minimumFractionDigits:2,maximumFractionDigits:2});
function seed(){const c=(name,balance,status)=>({name,balance,status,pin:"1234",role:"Client"});
 return{accounts:{"ACC-0001":{name:"Admin",balance:0,status:"Verified",pin:"0000",role:"Administrator"},
 "ACC-1001":c("John Doe",1000,"Verified"),"ACC-1002":c("Jane Smith",500,"Unverified"),
 "ACC-1003":c("Sam Lee",2000,"Suspended"),"ACC-1004":c("Mona Ali",300,"Closed")},log:[]}}
function load(){try{const d=localStorage.getItem(KEY);if(d)return JSON.parse(d)}catch(e){}const d=seed();save(d);return d}
function save(d){localStorage.setItem(KEY,JSON.stringify(d))}
function audit(d,m){d.log.unshift(new Date().toLocaleTimeString()+" - "+m)}
function toast(msg,type,id){const t=$(id||"toast");t.textContent=msg;t.className=type||""}
function session(){try{return JSON.parse(sessionStorage.getItem("session"))}catch(e){return null}}
function transition(id,action){const d=load(),a=d.accounts[id],to=T[a.status][action];
 if(!to){audit(d,"BLOCKED "+action+" on "+id+" (status "+a.status+")");save(d);
  return{ok:false,msg:"Illegal transition: "+action+" is not allowed from "+a.status}}
 audit(d,action+" "+id+": "+a.status+" -> "+to);a.status=to;save(d);return{ok:true,msg:id+" is now "+to}}
function parseAmount(raw){raw=raw.trim();
 if(raw==="")return{err:"Amount cannot be blank."};
 if(!/^-?\d+(\.\d+)?$/.test(raw))return{err:"Amount must be a number."};
 const v=parseFloat(raw);if(v<=0)return{err:"Amount must be greater than zero."};return{v}}
