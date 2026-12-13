import 'dotenv/config';
import express from 'express';
import helmet from 'helmet';
import cors from 'cors';
import crypto from 'node:crypto';
import axios from 'axios';
import admin from 'firebase-admin';
import Razorpay from 'razorpay';

const app=express();
app.use(helmet());
app.use(cors({origin:(origin,cb)=>{const allowed=(process.env.CORS_ORIGINS||'').split(',').map(x=>x.trim()).filter(Boolean); if(!origin||allowed.includes(origin)) return cb(null,true); cb(new Error('Origin not allowed'));}}));
app.use(express.json({limit:'1mb'}));

if(!process.env.DEMO_AUTH_SECRET) throw new Error('DEMO_AUTH_SECRET is required');
if(!admin.apps.length){
  const raw=process.env.FIREBASE_SERVICE_ACCOUNT_JSON;
  if(!raw) throw new Error('FIREBASE_SERVICE_ACCOUNT_JSON is required for Firestore data storage only');
  admin.initializeApp({credential:admin.credential.cert(JSON.parse(raw))});
}
const db=admin.firestore();
const auth=async(req,res,next)=>{
  try {
    const token=(req.headers.authorization||'').replace(/^Bearer\\s+/,'');
    const [head,payload,signature]=token.split('.');
    if(!head||!payload||!signature) return res.status(401).json({error:'Authentication required'});
    const expected=crypto.createHmac('sha256',process.env.DEMO_AUTH_SECRET).update(head+'.'+payload).digest('base64url');
    const a=Buffer.from(expected),b=Buffer.from(signature);
    if(a.length!==b.length||!crypto.timingSafeEqual(a,b)) return res.status(401).json({error:'Invalid session'});
    const claims=JSON.parse(Buffer.from(payload,'base64url').toString('utf8'));
    if(!claims.sub||claims.exp<Date.now()/1000) return res.status(401).json({error:'Session expired'});
    req.user={uid:claims.sub,phone:claims.phone}; next();
  } catch { return res.status(401).json({error:'Invalid session'}); }
};
const razorpay=()=>new Razorpay({key_id:process.env.RAZORPAY_KEY_ID,key_secret:process.env.RAZORPAY_KEY_SECRET});
let shiprocketToken=null,shiprocketExpires=0;
async function shiprocket(){
  if(shiprocketToken&&Date.now()<shiprocketExpires) return shiprocketToken;
  const {data}=await axios.post('https://apiv2.shiprocket.in/v1/external/auth/login',{email:process.env.SHIPROCKET_EMAIL,password:process.env.SHIPROCKET_PASSWORD});
  shiprocketToken=data.token; shiprocketExpires=Date.now()+9*24*60*60*1000; return shiprocketToken;
}
const sr=async(method,path,data)=>{const token=await shiprocket(); return axios({method,url:'https://apiv2.shiprocket.in/v1/external'+path,data,headers:{Authorization:'Bearer '+token}});};

app.post('/v1/auth/demo-login',(req,res)=>{
  const phone=String(req.body?.phone||'').replace(/\\D/g,'').slice(-10);
  const otp=String(req.body?.otp||'');
  if(!/^\\d{10}$/.test(phone)||!/^\\d{4,8}$/.test(otp)) return res.status(400).json({error:'Valid phone and demo OTP are required'});
  const header=Buffer.from(JSON.stringify({alg:'HS256',typ:'JWT'})).toString('base64url');
  const payload=Buffer.from(JSON.stringify({sub:'phone:'+phone,phone,iat:Math.floor(Date.now()/1000),exp:Math.floor(Date.now()/1000)+30*24*60*60})).toString('base64url');
  const signature=crypto.createHmac('sha256',process.env.DEMO_AUTH_SECRET).update(header+'.'+payload).digest('base64url');
  res.json({token:header+'.'+payload+'.'+signature,phone,mode:'demo'});
});
app.get('/health',(req,res)=>res.json({ok:true,service:'GRAM SETU Marketplace API'}));
app.get('/v1/products',async(req,res)=>{
  try{const snap=await db.collection('products').where('active','==',true).limit(300).get(); res.json({products:snap.docs.map(d=>({id:d.id,...d.data()}))});}
  catch(e){res.status(503).json({error:'Product catalogue unavailable'});}
});
app.get('/v1/categories',async(req,res)=>{
  try{const snap=await db.collection('categories').where('active','==',true).orderBy('sortOrder').get();res.json({categories:snap.docs.map(d=>({id:d.id,...d.data()}))});}
  catch{res.status(503).json({error:'Categories unavailable'});}
});
app.post('/v1/delivery/quote',auth,async(req,res)=>{
  try{
    const {deliveryPostcode,weightKg=Number(process.env.SHIPROCKET_DEFAULT_WEIGHT_KG||0.5),subtotal=0,mode='auto'}=req.body||{};
    if(!/^\d{6}$/.test(String(deliveryPostcode||''))) return res.status(400).json({error:'Valid 6-digit delivery PIN is required'});
    const local=await db.collection('local_inventory').where('pincode','==',String(deliveryPostcode)).where('active','==',true).limit(1).get();
    if(mode!=='intercity'&&!local.empty) return res.json({mode:'quick',eta:'30-60 minutes',deliveryPartner:'Local fulfilment',serviceable:true});
    const pickup=process.env.SHIPROCKET_PICKUP_POSTCODE;
    if(!pickup) return res.status(503).json({error:'Intercity pickup warehouse is not configured'});
    const response=await axios.get('https://apiv2.shiprocket.in/v1/external/courier/serviceability/',{params:{pickup_postcode:pickup,delivery_postcode:String(deliveryPostcode),weight:weightKg,cod:0},headers:{Authorization:'Bearer '+await shiprocket()}});
    const couriers=response.data?.data?.available_courier_companies||[];
    if(!couriers.length) return res.json({serviceable:false,mode:'intercity',message:'No courier service available for this PIN code'});
    const cheapest=couriers.sort((a,b)=>a.rate-b.rate)[0];
    res.json({serviceable:true,mode:'intercity',eta:'Next-day estimate subject to courier confirmation',courier:cheapest.courier_name,shippingFee:cheapest.rate,estimatedDays:cheapest.etd});
  }catch(e){res.status(502).json({error:'Could not verify courier serviceability',detail:e.response?.data?.message||e.message});}
});
app.post('/v1/orders',auth,async(req,res)=>{
  try{
    const {items,address,deliveryMode='auto',paymentMethod='online'}=req.body||{};
    if(!Array.isArray(items)||!items.length||!address?.fullName||!/^\d{6}$/.test(String(address.pincode||''))) return res.status(400).json({error:'Cart and complete verified delivery address are required'});
    const orderRef=db.collection('orders').doc();
    const result=await db.runTransaction(async tx=>{
      let subtotal=0;const verified=[];
      for(const item of items){
        const ref=db.collection('products').doc(String(item.productId));const snap=await tx.get(ref);
        if(!snap.exists||snap.data().active!==true) throw new Error('PRODUCT_UNAVAILABLE:'+item.productId);
        const p=snap.data(),qty=Math.max(1,Math.min(50,Number(item.quantity)||1));
        const price=Number(p.sellingPrice);if(!Number.isFinite(price)||price<0) throw new Error('INVALID_PRODUCT_PRICE');
        subtotal+=price*qty;verified.push({productId:ref.id,name:p.name,quantity:qty,unitPrice:price,fulfilmentType:p.fulfilmentType||'intercity',weightKg:Number(p.weightKg||0.5)});
      }
      const mode=deliveryMode==='quick'?'quick':'intercity';
      const data={userId:req.user.uid,items:verified,address,subtotal,deliveryMode:mode,paymentMethod,status:paymentMethod==='cod'?'confirmed':'payment_pending',createdAt:admin.firestore.FieldValue.serverTimestamp(),updatedAt:admin.firestore.FieldValue.serverTimestamp()};
      tx.create(orderRef,data);return {orderId:orderRef.id,subtotal,status:data.status};
    });
    res.status(201).json(result);
  }catch(e){res.status(400).json({error:e.message.startsWith('PRODUCT_UNAVAILABLE')?'One or more products are unavailable':e.message});}
});
app.post('/v1/payments/create-order',auth,async(req,res)=>{
  try{
    const {orderId}=req.body||{};const ref=db.collection('orders').doc(String(orderId||''));const snap=await ref.get();
    if(!snap.exists||snap.data().userId!==req.user.uid) return res.status(404).json({error:'Order not found'});
    const order=snap.data();const amount=Math.round((order.subtotal+Number(order.shippingFee||0))*100);
    const payment=await razorpay().orders.create({amount,currency:'INR',receipt:ref.id,notes:{orderId:ref.id,userId:req.user.uid}});
    await ref.update({razorpayOrderId:payment.id,updatedAt:admin.firestore.FieldValue.serverTimestamp()});
    res.json({keyId:process.env.RAZORPAY_KEY_ID,razorpayOrderId:payment.id,amount:payment.amount,currency:payment.currency});
  }catch(e){res.status(502).json({error:'Payment order could not be created'});}
});
app.post('/v1/payments/verify',auth,async(req,res)=>{
  const {orderId,razorpay_order_id,razorpay_payment_id,razorpay_signature}=req.body||{};
  const ref=db.collection('orders').doc(String(orderId||''));const snap=await ref.get();
  if(!snap.exists||snap.data().userId!==req.user.uid||snap.data().razorpayOrderId!==razorpay_order_id) return res.status(404).json({error:'Order not found'});
  const expected=crypto.createHmac('sha256',process.env.RAZORPAY_KEY_SECRET).update(razorpay_order_id+'|'+razorpay_payment_id).digest('hex');
  if(!crypto.timingSafeEqual(Buffer.from(expected),Buffer.from(String(razorpay_signature||'')))) return res.status(400).json({error:'Payment signature verification failed'});
  await ref.update({status:'paid',razorpayPaymentId:razorpay_payment_id,updatedAt:admin.firestore.FieldValue.serverTimestamp()});
  res.json({verified:true,status:'paid'});
});
app.post('/v1/shipments/create',auth,async(req,res)=>{
  try{
    const {orderId}=req.body||{};const ref=db.collection('orders').doc(String(orderId||''));const snap=await ref.get();
    if(!snap.exists||snap.data().userId!==req.user.uid) return res.status(404).json({error:'Order not found'});
    const o=snap.data();if(o.status!=='paid'&&o.status!=='confirmed') return res.status(409).json({error:'Order must be paid or confirmed before dispatch'});
    if(o.deliveryMode!=='intercity') return res.status(409).json({error:'This order is assigned to local fulfilment'});
    const a=o.address;
    const payload={order_id:ref.id,order_date:new Date().toISOString().slice(0,10),pickup_location:process.env.SHIPROCKET_PICKUP_LOCATION||'Primary',billing_customer_name:a.fullName,billing_last_name:'',billing_address:a.line1,billing_address_2:a.line2||'',billing_city:a.city,billing_pincode:a.pincode,billing_state:a.state,billing_country:'India',billing_email:a.email||'',billing_phone:a.phone||'',shipping_is_billing:true,order_items:o.items.map(x=>({name:x.name,sku:x.productId,units:x.quantity,selling_price:x.unitPrice})),payment_method:o.paymentMethod==='cod'?'COD':'Prepaid',sub_total:o.subtotal,length:Number(process.env.SHIPROCKET_DEFAULT_LENGTH_CM||15),breadth:Number(process.env.SHIPROCKET_DEFAULT_BREADTH_CM||15),height:Number(process.env.SHIPROCKET_DEFAULT_HEIGHT_CM||10),weight:o.items.reduce((v,x)=>v+x.weightKg*x.quantity,0)};
    const {data}=await sr('post','/orders/create/adhoc',payload);
    await ref.update({shipmentId:data.shipment_id,shiprocketOrderId:data.order_id,status:'processing',updatedAt:admin.firestore.FieldValue.serverTimestamp()});
    res.json({shipmentId:data.shipment_id,shiprocketOrderId:data.order_id,status:'processing'});
  }catch(e){res.status(502).json({error:'Shipment creation failed',detail:e.response?.data?.message||e.message});}
});
app.get('/v1/orders/:id/tracking',auth,async(req,res)=>{
  try{
    const ref=db.collection('orders').doc(req.params.id);const snap=await ref.get();
    if(!snap.exists||snap.data().userId!==req.user.uid) return res.status(404).json({error:'Order not found'});
    const o=snap.data();if(!o.shipmentId) return res.json({status:o.status,deliveryMode:o.deliveryMode,tracking:null});
    const {data}=await sr('get','/courier/track/shipment/'+o.shipmentId,null);
    res.json({status:o.status,deliveryMode:o.deliveryMode,tracking:data});
  }catch(e){res.status(502).json({error:'Tracking is temporarily unavailable'});}
});
app.use((err,req,res,next)=>res.status(500).json({error:'Internal server error'}));
const port=Number(process.env.PORT||8080);app.listen(port,()=>console.log('GRAM SETU API listening on '+port));
