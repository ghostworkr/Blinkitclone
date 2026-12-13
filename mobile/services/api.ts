import AsyncStorage from '@react-native-async-storage/async-storage';
import { Product, Category, Cart, Order, Wishlist, Banner, ProductFilter, Review } from '../types';

const response = <T>(data: T) => ({ data });
const PRODUCT_IMAGES = [
  'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=900',
  'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=900',
  'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900',
  'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=900',
  'https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=900',
  'https://images.unsplash.com/photo-1585386959984-a4155224a1ad?w=900',
  'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=900',
  'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=900'
];
// Curated local catalogue: no server or account setup required.
const products: Product[] = [
 {id:'p1',name:'Classic Analog Watch',price:1499,originalPrice:2499,categoryId:'fashion',subCategoryId:'watches',category:'Fashion',subCategory:'Watches',images:[PRODUCT_IMAGES[0]],inStock:true,stockQuantity:25,rating:4.5,ratingCount:1240,brand:'TIME',isDeal:true,isBestseller:true,description:'Everyday classic watch with a clean dial and comfortable strap.'},
 {id:'p2',name:'Wireless Bluetooth Headphones',price:1999,originalPrice:2999,categoryId:'electronics',subCategoryId:'audio',category:'Electronics',subCategory:'Audio',images:[PRODUCT_IMAGES[3]],inStock:true,stockQuantity:18,rating:4.4,ratingCount:860,brand:'SoundPro',isDeal:true,isBestseller:true,description:'Wireless headphones for music, calls and everyday listening.'},
 {id:'p3',name:'Running Sneakers',price:2299,originalPrice:3499,categoryId:'fashion',subCategoryId:'shoes',category:'Fashion',subCategory:'Shoes',images:[PRODUCT_IMAGES[2]],inStock:true,stockQuantity:30,rating:4.3,ratingCount:520,brand:'Stride',isDeal:true,isBestseller:false,description:'Lightweight everyday running shoes.'},
 {id:'p4',name:'Smart Watch',price:2799,originalPrice:3999,categoryId:'electronics',subCategoryId:'wearables',category:'Electronics',subCategory:'Wearables',images:[PRODUCT_IMAGES[4]],inStock:true,stockQuantity:14,rating:4.2,ratingCount:410,brand:'TechFit',isDeal:false,isBestseller:true,description:'Smart watch with activity and notification features.'},
 {id:'p5',name:'Premium Fragrance',price:899,originalPrice:1299,categoryId:'beauty',subCategoryId:'fragrance',category:'Beauty',subCategory:'Fragrance',images:[PRODUCT_IMAGES[5]],inStock:true,stockQuantity:40,rating:4.1,ratingCount:310,brand:'Aura',isDeal:true,isBestseller:false,description:'Fresh everyday fragrance.'},
 {id:'p6',name:'Notebook Set',price:399,originalPrice:599,categoryId:'books',subCategoryId:'stationery',category:'Books',subCategory:'Stationery',images:[PRODUCT_IMAGES[6]],inStock:true,stockQuantity:70,rating:4.6,ratingCount:230,brand:'PaperCo',isDeal:false,isBestseller:false,description:'Set of notebooks for notes and planning.'},
 {id:'p7',name:'Laptop Computer',price:52999,originalPrice:59999,categoryId:'electronics',subCategoryId:'computers',category:'Electronics',subCategory:'Computers',images:[PRODUCT_IMAGES[7]],inStock:true,stockQuantity:8,rating:4.5,ratingCount:190,brand:'Compute',isDeal:true,isBestseller:true,description:'Versatile laptop for work, study and entertainment.'},
 {id:'p8',name:'Everyday Sunglasses',price:799,originalPrice:1199,categoryId:'fashion',subCategoryId:'accessories',category:'Fashion',subCategory:'Accessories',images:[PRODUCT_IMAGES[1]],inStock:true,stockQuantity:22,rating:4.0,ratingCount:150,brand:'Vista',isDeal:false,isBestseller:false,description:'Lightweight sunglasses for daily use.'}
];
const categories: Category[] = [
 {id:'electronics',name:'Electronics',image:PRODUCT_IMAGES[3],order:1},
 {id:'fashion',name:'Fashion',image:PRODUCT_IMAGES[2],order:2},
 {id:'beauty',name:'Beauty',image:PRODUCT_IMAGES[5],order:3},
 {id:'books',name:'Books',image:PRODUCT_IMAGES[6],order:4}
];
const banners: Banner[] = [
 {id:'b1',image:PRODUCT_IMAGES[7],title:'Discover great technology',link:'/'},
 {id:'b2',image:PRODUCT_IMAGES[2],title:'Everyday style, better value',link:'/'}
];
const read = async <T,>(key:string, fallback:T):Promise<T> => { try { const v=await AsyncStorage.getItem(key); return v ? JSON.parse(v) as T : fallback; } catch { return fallback; } };
const write = async (key:string,value:unknown) => AsyncStorage.setItem(key,JSON.stringify(value));

export const productAPI = {
 getAll: async () => response(products),
 getById: async (id:number|string) => { const p=products.find(x=>x.id===String(id)); if(!p) throw new Error('Product not found'); return response(p); },
 getByCategory: async (id:string) => response(products.filter(p=>p.categoryId===id)),
 getCategories: async () => response(categories),
 getBanners: async () => response(banners),
 getByFilter: async (f:ProductFilter) => { let list=[...products]; if(f.categoryId) list=list.filter(p=>p.categoryId===f.categoryId); if(f.subCategoryId) list=list.filter(p=>p.subCategoryId===f.subCategoryId); if(f.brand) list=list.filter(p=>p.brand===f.brand); if(f.isDeal) list=list.filter(p=>p.isDeal); if(f.minPrice!==undefined) list=list.filter(p=>p.price>=f.minPrice!); if(f.maxPrice!==undefined) list=list.filter(p=>p.price<=f.maxPrice!); if(f.minRating!==undefined) list=list.filter(p=>p.rating>=f.minRating!); if(f.query) list=list.filter(p=>(p.name+' '+p.brand+' '+p.category).toLowerCase().includes(f.query!.toLowerCase())); if(f.sortOrder==='price_asc') list.sort((a,b)=>a.price-b.price); if(f.sortOrder==='price_desc') list.sort((a,b)=>b.price-a.price); if(f.sortOrder==='rating_desc') list.sort((a,b)=>b.rating-a.rating); return response(list); },
 getBrands: async () => response(Array.from(new Set(products.map(p=>p.brand))).sort())
};
export const cartAPI = {
 getCart: async (userId:string) => response((await read<Cart[]>('@demo_carts',[])).filter(x=>x.userId===userId)),
 addToCart: async (data:any) => { const all=await read<Cart[]>('@demo_carts',[]); const item={id:'cart-'+Date.now(),...data}; await write('@demo_carts',[...all,item]); return response(item); },
 updateCart: async (id:string,data:any) => { const all=await read<Cart[]>('@demo_carts',[]); await write('@demo_carts',all.map(x=>x.id===id?{...x,...data}:x)); return response(data); }
};
export const orderAPI = {
 create: async (data:any) => { const all=await read<Order[]>('@demo_orders',[]); const item={id:'order-'+Date.now(),...data}; await write('@demo_orders',[item,...all]); return response(item); },
 getByUser: async (userId:string) => response((await read<Order[]>('@demo_orders',[])).filter(x=>x.userId===userId)),
 getById: async (id:number|string) => { const item=(await read<Order[]>('@demo_orders',[])).find(x=>x.id===String(id)); if(!item) throw new Error('Order not found'); return response(item); }
};
export const wishlistAPI = {
 getByUser: async (userId:string) => response((await read<Wishlist[]>('@demo_wishlist',[])).filter(x=>x.userId===userId)),
 create: async (data:any) => { const all=await read<Wishlist[]>('@demo_wishlist',[]); const item={id:'wish-'+Date.now(),...data}; await write('@demo_wishlist',[...all,item]); return response(item); },
 update: async (id:string,data:any) => { const all=await read<Wishlist[]>('@demo_wishlist',[]); await write('@demo_wishlist',all.map(x=>x.id===id?{...x,...data}:x)); return response(data); }
};
export const reviewAPI = {
 getByProduct: async (id:string) => response((await read<Review[]>('@demo_reviews',[])).filter(x=>x.productId===id)),
 create: async (data:any) => { const all=await read<Review[]>('@demo_reviews',[]); const item={id:'review-'+Date.now(),...data,createdAt:new Date().toISOString()}; await write('@demo_reviews',[item,...all]); return response(item); }
};
const api = { get: async (url:string) => { if(url==='/banners') return response(banners); throw new Error('Unsupported demo endpoint: '+url); }, post: async (_url:string,_data:any) => { throw new Error('This demo action is unavailable'); }, patch: async (_url:string,_data:any) => { throw new Error('This demo action is unavailable'); } };
export default api;
