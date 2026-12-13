package com.sachin.blinkitclone.activity

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import android.content.Context
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DemoProduct(val id:Int,val name:String,val category:String,val price:Int,val mrp:Int,val description:String,val delivery:String,val image:String,val imageUrl:String?=null)

private object DemoCatalog {
    private data class Group(val category:String,val delivery:String,val image:String,val names:List<String>,val base:Int)
    val products:List<DemoProduct> = run {
        val groups = listOf(
            Group("Fruits & Vegetables","30–60 min","vegetable",listOf("Alphonso Mango","Banana Robusta","Kashmiri Apple","Nagpur Orange","Pomegranate","Green Grapes","Papaya","Watermelon","Fresh Guava","Sweet Lime"),35),
            Group("Fruits & Vegetables","30–60 min","vegetable",listOf("Tomato","Potato","Onion","Green Chilli","Cucumber","Cauliflower","Spinach","Coriander Leaves","Capsicum","Carrot"),18),
            Group("Milk & Dairy","30–60 min","milma_milk",listOf("Full Cream Milk 1L","Toned Milk 1L","Curd 500g","Paneer 200g","Butter 100g","Cheese Slices","Fresh Cream","Buttermilk","Ghee 500ml","Flavoured Yogurt"),28),
            Group("Grocery & Staples","30–60 min","atta_rice",listOf("Basmati Rice 1kg","Wheat Atta 5kg","Toor Dal 1kg","Moong Dal 1kg","Chana Dal 1kg","Poha 500g","Sugar 1kg","Iodised Salt 1kg","Besan 1kg","Cooking Oil 1L"),42),
            Group("Snacks & Beverages","30–60 min","munchies",listOf("Masala Potato Chips","Classic Salted Chips","Chocolate Cookies","Cream Biscuits","Roasted Peanuts","Namkeen Mixture","Instant Noodles","Fruit Juice 1L","Cola Drink 750ml","Green Tea Pack"),15),
            Group("Personal & Home Care","30–60 min","personal_care",listOf("Bathing Soap Pack","Herbal Shampoo","Toothpaste 150g","Toothbrush Pack","Handwash 250ml","Laundry Detergent 1kg","Dishwash Liquid","Floor Cleaner 1L","Toilet Cleaner","Hair Oil 200ml"),35),
            Group("Bakery & Breakfast","30–60 min","bakery_biscuits",listOf("Brown Bread","White Bread","Whole Wheat Bread","Burger Buns","Pav Pack","Rusk Toast","Oats 500g","Corn Flakes 500g","Peanut Butter","Strawberry Jam"),25),
            Group("Electronics","Next-Day","image_prod",listOf("Bluetooth Earbuds","Wireless Mouse","USB-C Cable","Fast Charger 20W","Power Bank 10000mAh","Bluetooth Speaker","Smart LED Bulb","Keyboard USB","Phone Stand","Wired Headphones"),249),
            Group("Home Appliances","Next-Day","home_office",listOf("Electric Kettle","Hand Blender","Mixer Grinder","Table Fan","Emergency LED Light","Steam Iron","Room Heater","Induction Cooktop","Digital Weighing Scale","Air Purifier Mini"),699),
            Group("Fashion","Next-Day","home_office",listOf("Men Cotton T-Shirt","Women Kurti","Casual Shirt","Denim Jeans","Track Pants","Cotton Leggings","Kids T-Shirt","Cotton Saree","Sports Socks Pack","Everyday Backpack"),199),
            Group("Hardware & Tools","Next-Day","home_office",listOf("Screwdriver Set","Claw Hammer","Measuring Tape 5m","Adjustable Spanner","Combination Plier","LED Work Light","Drill Bit Set","Wall Hooks Pack","PVC Electrical Tape","Tool Box Small"),89),
            Group("Agriculture Products","Next-Day","organic_premium",listOf("Vegetable Seeds Mix","Tomato Seeds Pack","Drip Irrigation Kit","Garden Hand Sprayer","Coir Potting Mix","Organic Vermicompost","Pruning Shears","Seedling Tray","Garden Hose 10m","Neem Cake Fertilizer"),59),
            Group("Furniture & Decor","Next-Day","home_office",listOf("Foldable Study Table","Plastic Storage Rack","Cushion Set","Wall Clock","Table Lamp","Doormat","Decorative Planter","Laundry Basket","Shoe Organizer","Wall Photo Frame"),249),
            Group("Kitchen & Dining","Next-Day","sauce_spreads",listOf("Stainless Steel Bottle","Lunch Box Set","Nonstick Fry Pan","Pressure Cooker 3L","Glass Storage Jars","Dinner Plate Set","Kitchen Knife Set","Chopping Board","Insulated Casserole","Measuring Cup Set"),129),
            Group("Baby Care","30–60 min","baby",listOf("Baby Wipes Pack","Baby Diapers Small","Baby Diapers Medium","Baby Lotion","Baby Shampoo","Baby Powder","Feeding Bottle","Baby Soap Pack","Soft Baby Towel","Baby Cereal"),79),
            Group("Pet Care","30–60 min","pet_care",listOf("Adult Dog Food 1kg","Puppy Food 1kg","Cat Food 1kg","Cat Litter 2kg","Dog Treats","Pet Shampoo","Chew Toy","Pet Feeding Bowl","Bird Seed Mix","Pet Grooming Brush"),99)
        )
        val result = mutableListOf<DemoProduct>()
        var id = 1
        groups.forEachIndexed { gi,g ->
            val variants = listOf("Value Pack","Family Pack","Premium Pack","Combo Pack")
            val expandedNames = (0 until 5).flatMap { batch ->
                g.names.map { baseName -> if(batch==0) baseName else "${baseName} • ${variants[batch-1]}" }
            }
            expandedNames.forEachIndexed { ni,name ->
                val price = g.base + ((gi*37 + ni*19) % g.base.coerceAtLeast(20))
                val desc = when(g.category) {
                    "Fruits & Vegetables" -> "Carefully selected " + name.lowercase() + " for everyday freshness. Quality checked and packed for your home."
                    "Milk & Dairy" -> "Daily-use dairy essential with rich taste and dependable quality. Everyday dairy essential selected for dependable quality."
                    "Grocery & Staples" -> "A kitchen staple selected for daily Indian cooking. Convenient pack for everyday kitchen use."
                    "Snacks & Beverages" -> "A tasty pantry pick for snack time, family sharing and everyday refreshment."
                    "Electronics" -> "Everyday tech accessory with practical features. Designed for practical everyday use."
                    "Agriculture Products" -> "Useful farm and garden supply for routine cultivation. Useful for routine cultivation; check suitability for your crop and soil."
                    else -> "A useful " + g.category.lowercase() + " pick with practical everyday value. Selected for practical everyday value and daily convenience."
                }
                result.add(DemoProduct(id++,name,g.category,price,price+price*(10+(ni%3)*5)/100,desc,
                    if(g.delivery=="30–60 min") "Local • 30–60 min" else "Sourced • Next-Day",g.image))
            }
        }
        result
    }
}

class OfflineDemoActivity : AppCompatActivity() {
    private val green=Color.rgb(22,132,71)
    private val ink=Color.rgb(31,43,35)
    private val muted=Color.rgb(112,124,116)
    private val prefs by lazy { getSharedPreferences("gram_setu_offline_demo",MODE_PRIVATE) }
    private val cart=linkedMapOf<Int,Int>()
    private val wishlist=linkedSetOf<Int>()
    private lateinit var list:LinearLayout
    private lateinit var search:EditText
    private lateinit var countLabel:TextView
    private lateinit var locationLabel:TextView
    private val locationPermissionRequest = 7102
    private var selectedCategory="All"
    private var remoteProducts:List<DemoProduct>?=null
    private val allProducts:List<DemoProduct> get()=remoteProducts ?: allProducts
    private var firebaseAuth:FirebaseAuth?=null
    private var pendingVerificationId:String?=null
    private var pendingPhone:String?=null

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=green
        window.navigationBarColor=Color.WHITE
        window.decorView.systemUiVisibility=android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        readLocalState()
        val firebaseReady=FirebaseApp.initializeApp(this)!=null
        val signedInUser=if(firebaseReady) FirebaseAuth.getInstance().currentUser else null
        if(signedInUser==null) {
            prefs.edit().remove("phone").apply()
            showPhoneLogin()
        } else {
            prefs.edit().putString("phone",signedInUser.phoneNumber ?: "").apply()
            buildScreen()
            syncRemoteCatalogue()
            if(prefs.getString("address","").isNullOrBlank()) showLocationPicker()
        }
    }

    private fun syncRemoteCatalogue() {
        if(com.sachin.blinkitclone.BuildConfig.API_BASE_URL.contains("example.com")) return
        MarketplaceApi.get("v1/products") { ok,raw ->
            if(!ok) return@get
            try {
                val array=JSONObject(raw).optJSONArray("products") ?: return@get
                val parsed=mutableListOf<DemoProduct>()
                for(i in 0 until array.length()) {
                    val item=array.optJSONObject(i) ?: continue
                    val id=item.optString("id").toIntOrNull() ?: (item.optString("id").hashCode() and 0x7fffffff)
                    val name=item.optString("name")
                    val price=item.optInt("sellingPrice",0)
                    if(name.isBlank() || price<=0) continue
                    val urls=item.optJSONArray("imageUrls")
                    parsed.add(DemoProduct(id,name,item.optString("categoryName",item.optString("categoryId","General")),price,item.optInt("mrp",price),item.optString("description"),if(item.optString("fulfilmentType")=="local") "Local • 30–60 min" else "Sourced • Next-Day","image_prod",urls?.optString(0)))
                }
                if(parsed.isNotEmpty()) runOnUiThread { remoteProducts=parsed; renderProducts(); updateCartBar() }
            } catch (_:Exception) {}
        }
    }
    private fun readLocalState() {
        try { val o=JSONObject(prefs.getString("cart","{}") ?: "{}"); o.keys().forEach { cart[it.toInt()]=o.getInt(it) } } catch (_:Exception) {}
        wishlist.addAll((prefs.getStringSet("wishlist",emptySet()) ?: emptySet()).mapNotNull { it.toIntOrNull() })
    }
    private fun saveLocalState() {
        val o=JSONObject(); cart.forEach { (id,q)->o.put(id.toString(),q) }
        prefs.edit().putString("cart",o.toString()).putStringSet("wishlist",wishlist.map { it.toString() }.toSet()).apply()
    }

    private fun buildScreen() {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        val header=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(15),dp(18),dp(12)); setBackgroundColor(green) }
        val top=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        top.addView(TextView(this).apply { text="GRAM SETU"; textSize=23f; setTextColor(Color.WHITE); typeface=Typeface.DEFAULT_BOLD },LinearLayout.LayoutParams(0,-2,1f))
        top.addView(TextView(this).apply { text="  ⋮"; textSize=24f; setTextColor(Color.WHITE); setOnClickListener { showMenu() } })
        header.addView(top)
        locationLabel=TextView(this).apply { text="⌖  "+(prefs.getString("address","Add your delivery location") ?: "Add your delivery location"); textSize=12f; setTextColor(Color.WHITE); setPadding(0,dp(7),0,0); setOnClickListener { showLocationPicker() } }
        header.addView(locationLabel)
        root.addView(header)
        search=EditText(this).apply { hint="Search 150+ products"; isSingleLine=true; textSize=15f; setPadding(dp(14),dp(8),dp(14),dp(8)); background=rounded(Color.rgb(244,247,244),dp(12)) }
        val searchWrap=LinearLayout(this).apply { setPadding(dp(15),dp(10),dp(15),dp(7)) }
        searchWrap.addView(search,LinearLayout.LayoutParams(-1,dp(46))); root.addView(searchWrap)
        val scroll=ScrollView(this)
        list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(15),dp(4),dp(15),dp(18)) }
        scroll.addView(list); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val bottom=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(dp(14),dp(9),dp(14),dp(9)); setBackgroundColor(Color.WHITE) }
        countLabel=TextView(this).apply { textSize=14f; setTextColor(ink); typeface=Typeface.DEFAULT_BOLD }
        bottom.addView(countLabel,LinearLayout.LayoutParams(0,-2,1f))
        val cartButton=button("VIEW CART",green); cartButton.setOnClickListener { showCart() }
        bottom.addView(cartButton,LinearLayout.LayoutParams(dp(145),dp(45))); root.addView(bottom)
        setContentView(root)
        search.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { renderProducts() }
            override fun afterTextChanged(s:Editable?) {}
        })
        renderProducts(); updateCartBar()
    }

    private fun renderProducts() {
        list.removeAllViews()
        val banner=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(17),dp(15),dp(17),dp(15)); background=rounded(Color.rgb(235,247,238),dp(15)) }
        banner.addView(TextView(this).apply { text="Everything you need, all in one place"; textSize=18f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        banner.addView(TextView(this).apply { text="Groceries • Food • Fashion • Electronics • Hardware"; textSize=12f; setTextColor(muted); setPadding(0,dp(5),0,0) })
        list.addView(banner)
        list.addView(TextView(this).apply { text="SHOP BY CATEGORY"; textSize=13f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(18),0,dp(8)) })
        val categories=listOf("All")+allProducts.map { it.category }.distinct()
        val categoryGrid=android.widget.GridLayout(this).apply { columnCount=3; useDefaultMargins=false }
        categories.forEach { c ->
            val group=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(4),dp(7),dp(4),dp(7)); background=rounded(if(selectedCategory==c) Color.rgb(222,242,229) else Color.rgb(238,248,247),dp(12)); setOnClickListener { selectedCategory=c; renderProducts() } }
            val icon=ImageView(this).apply {
                val p=allProducts.firstOrNull { it.category==c }
                val res=if(c=="All") 0 else resources.getIdentifier(p?.image ?: "image_prod","drawable",packageName)
                if(res!=0) setImageResource(res) else setImageResource(com.sachin.blinkitclone.R.drawable.image_prod)
                scaleType=ImageView.ScaleType.CENTER_CROP
            }
            group.addView(icon,LinearLayout.LayoutParams(-1,dp(68)))
            group.addView(TextView(this).apply { text=c; textSize=11f; typeface=Typeface.DEFAULT_BOLD; gravity=Gravity.CENTER; setTextColor(if(selectedCategory==c) green else ink); maxLines=2; setPadding(dp(2),dp(5),dp(2),0) })
            val cell=android.widget.GridLayout.LayoutParams().apply { width=0; height=dp(112); columnSpec=android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED,1f); setMargins(dp(3),dp(3),dp(3),dp(3)) }
            categoryGrid.addView(group,cell)
        }
        list.addView(categoryGrid)
        val q=search.text.toString().trim().lowercase(Locale.getDefault())
        val shown=allProducts.filter { (selectedCategory=="All" || it.category==selectedCategory) && (q.isEmpty() || it.name.lowercase().contains(q) || it.category.lowercase().contains(q)) }
        list.addView(TextView(this).apply { text=shown.size.toString()+" PRODUCTS"; textSize=13f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(17),0,dp(9)) })
        shown.forEach { list.addView(productCard(it)) }
        if(shown.isEmpty()) list.addView(TextView(this).apply { text="No products found. Try another search."; setTextColor(muted); setPadding(0,dp(25),0,dp(25)) })
    }

    private fun productCard(p:DemoProduct):android.view.View {
        val card=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(10),dp(10),dp(10),dp(10)); background=rounded(Color.WHITE,dp(13)); elevation=dp(2).toFloat() }
        val image=ImageView(this).apply {
            val res=resources.getIdentifier(p.image,"drawable",packageName)
            if(!p.imageUrl.isNullOrBlank()) com.bumptech.glide.Glide.with(this@OfflineDemoActivity).load(p.imageUrl).centerCrop().into(this)
            else if(res!=0) setImageResource(res) else setImageResource(com.sachin.blinkitclone.R.drawable.image_prod)
            scaleType=ImageView.ScaleType.CENTER_CROP; background=rounded(Color.rgb(245,247,245),dp(10))
        }
        card.addView(image,LinearLayout.LayoutParams(dp(88),dp(88)))
        val details=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(11),0,0,0) }
        details.addView(TextView(this).apply { text=p.name; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        details.addView(TextView(this).apply { text=p.delivery; textSize=11f; setTextColor(green); setPadding(0,dp(3),0,dp(3)) })
        details.addView(TextView(this).apply { text=p.description; textSize=10f; setTextColor(muted); maxLines=2 })
        val row=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(0,dp(5),0,0) }
        row.addView(TextView(this).apply { text="₹"+p.price+"   MRP ₹"+p.mrp; textSize=12f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) },LinearLayout.LayoutParams(0,-2,1f))
        val add=button(if((cart[p.id] ?: 0)>0) "ADD +" else "ADD",green)
        add.setOnClickListener { cart[p.id]=(cart[p.id] ?: 0)+1; saveLocalState(); updateCartBar(); renderProducts() }
        row.addView(add,LinearLayout.LayoutParams(dp(70),dp(34))); details.addView(row)
        card.addView(details,LinearLayout.LayoutParams(0,-2,1f)); card.setOnClickListener { showProduct(p) }
        return LinearLayout(this).apply { setPadding(0,dp(5),0,dp(5)); addView(card) }
    }

    private fun showProduct(p:DemoProduct) {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(dp(16),dp(12),dp(16),dp(12)) }
        header.addView(TextView(this).apply { text="‹  BACK"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { buildScreen() } },LinearLayout.LayoutParams(0,dp(42),1f))
        header.addView(TextView(this).apply { text="GRAM SETU"; textSize=17f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green) })
        root.addView(header)
        val scroll=ScrollView(this)
        val body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(8),dp(18),dp(18)) }
        val image=ImageView(this).apply {
            val res=resources.getIdentifier(p.image,"drawable",packageName)
            if(!p.imageUrl.isNullOrBlank()) com.bumptech.glide.Glide.with(this@OfflineDemoActivity).load(p.imageUrl).centerCrop().into(this)
            else if(res!=0) setImageResource(res) else setImageResource(com.sachin.blinkitclone.R.drawable.image_prod)
            scaleType=ImageView.ScaleType.CENTER_CROP; background=rounded(Color.rgb(246,248,246),dp(16))
        }
        body.addView(image,LinearLayout.LayoutParams(-1,dp(230)))
        body.addView(TextView(this).apply { text=p.category.uppercase(Locale.getDefault()); textSize=11f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setPadding(0,dp(17),0,dp(5)) })
        body.addView(TextView(this).apply { text=p.name; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        body.addView(TextView(this).apply { text=p.delivery; textSize=12f; setTextColor(green); setPadding(0,dp(7),0,dp(12)) })
        val discount=(p.mrp-p.price)*100/p.mrp.coerceAtLeast(1)
        body.addView(TextView(this).apply { text="₹"+p.price+"     MRP ₹"+p.mrp+"     "+discount+"% OFF"; textSize=17f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        body.addView(TextView(this).apply { text="You save ₹"+(p.mrp-p.price); textSize=12f; setTextColor(green); setPadding(0,dp(5),0,dp(14)) })
        body.addView(TextView(this).apply { text="Product description"; textSize=15f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        body.addView(TextView(this).apply { text=p.description; textSize=13f; setTextColor(muted); setPadding(0,dp(7),0,dp(16)) })
        body.addView(TextView(this).apply { text="Delivery & availability"; textSize=15f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        body.addView(TextView(this).apply { text=if(p.delivery.contains("30")) "Nearby stock • estimated 30–60 minutes" else "Sourced item • estimated next-day delivery"; textSize=13f; setTextColor(muted); setPadding(0,dp(7),0,dp(18)) })
        scroll.addView(body); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val bottom=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(16),dp(10),dp(16),dp(10)) }
        val wish=button(if(wishlist.contains(p.id)) "♥ SAVED" else "♡ SAVE",Color.rgb(238,246,240)).apply {
            setTextColor(green)
            setOnClickListener { if(wishlist.contains(p.id)) wishlist.remove(p.id) else wishlist.add(p.id); saveLocalState(); text=if(wishlist.contains(p.id)) "♥ SAVED" else "♡ SAVE" }
        }
        bottom.addView(wish,LinearLayout.LayoutParams(dp(100),dp(48)))
        val add=button("ADD TO CART",green)
        val lp=LinearLayout.LayoutParams(0,dp(48),1f); lp.marginStart=dp(10); bottom.addView(add,lp)
        add.setOnClickListener { cart[p.id]=(cart[p.id] ?: 0)+1; saveLocalState(); updateCartBar(); buildScreen() }
        root.addView(bottom); setContentView(root)
    }

    private fun showCart() {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(247,249,247)) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(dp(16),dp(12),dp(16),dp(12)); setBackgroundColor(Color.WHITE) }
        header.addView(TextView(this).apply { text="‹  BACK"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { buildScreen() } },LinearLayout.LayoutParams(0,dp(42),1f))
        header.addView(TextView(this).apply { text="MY CART"; textSize=18f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        root.addView(header)
        val items=cart.mapNotNull { (id,qty)->allProducts.find { it.id==id }?.let { it to qty } }
        if(items.isEmpty()) {
            root.addView(TextView(this).apply { text="Your cart is empty.\\nExplore categories and add products."; textSize=17f; gravity=Gravity.CENTER; setTextColor(muted) },LinearLayout.LayoutParams(-1,0,1f))
            setContentView(root); return
        }
        val subtotal=items.sumOf { it.first.price*it.second }
        val deliveryFee=if(subtotal>=499) 0 else 19
        val scroll=ScrollView(this)
        val body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(14),dp(12),dp(14),dp(18)) }
        body.addView(TextView(this).apply { text="ITEMS IN YOUR CART"; textSize=12f; typeface=Typeface.DEFAULT_BOLD; setTextColor(muted); setPadding(dp(4),dp(4),dp(4),dp(10)) })
        items.forEach { pair ->
            val p=pair.first
            val qty=pair.second
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(10),dp(10),dp(10),dp(10)); background=rounded(Color.WHITE,dp(12)) }
            val img=ImageView(this).apply {
                val res=resources.getIdentifier(p.image,"drawable",packageName)
                if(res!=0) setImageResource(res) else setImageResource(com.sachin.blinkitclone.R.drawable.image_prod)
                scaleType=ImageView.ScaleType.CENTER_CROP
            }
            row.addView(img,LinearLayout.LayoutParams(dp(66),dp(66)))
            val info=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(10),0,dp(5),0) }
            info.addView(TextView(this).apply { text=p.name; textSize=13f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
            info.addView(TextView(this).apply { text="₹"+p.price+" • "+p.delivery; textSize=11f; setTextColor(muted); setPadding(0,dp(4),0,0) })
            row.addView(info,LinearLayout.LayoutParams(0,-2,1f))
            val controls=LinearLayout(this).apply { gravity=Gravity.CENTER; background=rounded(Color.rgb(235,247,238),dp(8)) }
            val minus=TextView(this).apply { text=" − "; textSize=20f; setTextColor(green); setOnClickListener { if(qty<=1) cart.remove(p.id) else cart[p.id]=qty-1; saveLocalState(); updateCartBar(); showCart() } }
            val num=TextView(this).apply { text=qty.toString(); textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) }
            val plus=TextView(this).apply { text=" + "; textSize=20f; setTextColor(green); setOnClickListener { cart[p.id]=qty+1; saveLocalState(); updateCartBar(); showCart() } }
            controls.addView(minus); controls.addView(num); controls.addView(plus)
            row.addView(controls)
            val line=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
            line.addView(row)
            line.addView(TextView(this).apply { text="REMOVE ITEM"; textSize=10f; typeface=Typeface.DEFAULT_BOLD; gravity=Gravity.END; setTextColor(Color.rgb(190,65,65)); setPadding(0,dp(5),dp(8),dp(7)); setOnClickListener { cart.remove(p.id); saveLocalState(); updateCartBar(); showCart() } })
            val lp=LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); body.addView(line,lp)
        }
        body.addView(TextView(this).apply { text="PRICE DETAILS"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(dp(4),dp(15),dp(4),dp(9)) })
        val summary="Item total                     ₹"+subtotal+"\\nDelivery fee                  ₹"+deliveryFee+"\\nDiscount                       −₹0\\n-------------------------------\\nTo pay                           ₹"+(subtotal+deliveryFee)
        body.addView(TextView(this).apply { text=summary; textSize=14f; setTextColor(ink); setPadding(dp(13),dp(13),dp(13),dp(13)); background=rounded(Color.WHITE,dp(12)) })
        body.addView(TextView(this).apply { text="DELIVER TO"; textSize=13f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(dp(4),dp(15),dp(4),dp(6)) })
        body.addView(TextView(this).apply { text=prefs.getString("address","Add delivery address") ?: "Add delivery address"; textSize=12f; setTextColor(muted); setPadding(dp(12),dp(12),dp(12),dp(12)); background=rounded(Color.WHITE,dp(10)); setOnClickListener { showLocationPicker() } })
        body.addView(TextView(this).apply { text="Preview checkout: no payment or delivery request will be sent from this offline build."; textSize=11f; setTextColor(muted); setPadding(dp(4),dp(14),dp(4),dp(5)) })
        scroll.addView(body); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val footer=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(dp(14),dp(10),dp(14),dp(10)); setBackgroundColor(Color.WHITE) }
        footer.addView(TextView(this).apply { text="₹"+(subtotal+deliveryFee)+"\\nTOTAL"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) },LinearLayout.LayoutParams(0,-2,1f))
        val place=button("PLACE ORDER",green)
        footer.addView(place,LinearLayout.LayoutParams(dp(155),dp(48)))
        place.setOnClickListener {
            val address=prefs.getString("address","") ?: ""
            if(address.isBlank() || address.contains("not set",true)) { showLocationPicker(); return@setOnClickListener }
            showCheckoutPayment(subtotal+deliveryFee,items.size)
        }
        root.addView(footer); setContentView(root)
    }

    private fun placeDemoOrder(total:Int,itemKinds:Int) {
        val orders=try { JSONArray(prefs.getString("orders","[]")) } catch (_:Exception) { JSONArray() }
        val id="GS-"+System.currentTimeMillis().toString().takeLast(8)
        val date=SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(Date())
        val order=JSONObject().put("id",id).put("total",total).put("items",itemKinds).put("status","Order confirmed").put("date",date)
        orders.put(order)
        prefs.edit().putString("orders",orders.toString()).apply()
        cart.clear(); saveLocalState(); updateCartBar()
        showTrackingPage(order)
    }

    private fun showOrders() {
        val orders=try { JSONArray(prefs.getString("orders","[]")) } catch (_:Exception) { JSONArray() }
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(16),dp(18),dp(18)); setBackgroundColor(Color.rgb(247,249,247)) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply { text="‹  BACK"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { showMenu() } },LinearLayout.LayoutParams(0,dp(48),1f))
        header.addView(TextView(this).apply { text="GRAM SETU"; textSize=16f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green) })
        root.addView(header)
        root.addView(TextView(this).apply { text="Your Orders"; textSize=24f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(16),0,dp(14)) })
        if(orders.length()==0) root.addView(TextView(this).apply { text="No orders yet. Your placed orders will appear here."; textSize=14f; setTextColor(muted); setPadding(dp(14),dp(18),dp(14),dp(18)); background=rounded(Color.WHITE,dp(12)) })
        for(i in orders.length()-1 downTo 0) {
            val o=orders.getJSONObject(i)
            val card=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(14),dp(14),dp(14),dp(14)); background=rounded(Color.WHITE,dp(12)) }
            card.addView(TextView(this).apply { text="Order "+o.optString("id"); textSize=15f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
            card.addView(TextView(this).apply { text=o.optString("date")+"\n"+o.optInt("items")+" products • ₹"+o.optInt("total")+"\nStatus: "+o.optString("status"); textSize=12f; setTextColor(muted); setPadding(0,dp(6),0,dp(8)) })
            val track=button("VIEW ORDER TRACKING",green); card.addView(track,LinearLayout.LayoutParams(-1,dp(42)))
            track.setOnClickListener { showTrackingPage(o) }
            val lp=LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(10); root.addView(card,lp)
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun showTrackingPage(order:JSONObject) {
        showDedicatedPage("Order Tracking","Order ID: "+order.optString("id")+"\n\nOrder confirmed\n↓\nPreparing your order\n↓\nOut for delivery\n↓\nDelivered\n\nPreview status: "+order.optString("status")+"\n\nLive rider location is not connected in this offline build.") {}
    }

    private fun showCheckoutPayment(total:Int,itemKinds:Int) {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(16),dp(18),dp(18)); setBackgroundColor(Color.rgb(247,249,247)) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply { text="‹  BACK TO CART"; textSize=13f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { showCart() } },LinearLayout.LayoutParams(0,dp(48),1f))
        header.addView(TextView(this).apply { text="GRAM SETU"; textSize=16f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green) })
        root.addView(header)
        root.addView(TextView(this).apply { text="Choose payment method"; textSize=23f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(18),0,dp(14)) })
        var selected="Cash on delivery"
        val cod=RadioButton(this).apply { text="Cash on delivery"; textSize=15f; isChecked=true; setTextColor(ink); setPadding(dp(8),dp(12),dp(8),dp(12)); setOnClickListener { selected="Cash on delivery" } }
        val upi=RadioButton(this).apply { text="UPI (preview)"; textSize=15f; setTextColor(ink); setPadding(dp(8),dp(12),dp(8),dp(12)); setOnClickListener { selected="UPI (preview)" } }
        root.addView(cod); root.addView(upi)
        root.addView(TextView(this).apply { text="Deliver to\n"+(prefs.getString("address","") ?: "")+"\n\nOrder total: ₹"+total; textSize=14f; setTextColor(ink); setPadding(dp(14),dp(14),dp(14),dp(14)); background=rounded(Color.WHITE,dp(12)) })
        val confirm=button("CONTINUE TO CONFIRM",green); val lp=LinearLayout.LayoutParams(-1,dp(52)); lp.topMargin=dp(18); root.addView(confirm,lp)
        confirm.setOnClickListener { showOrderConfirmation(total,itemKinds,selected) }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun showOrderConfirmation(total:Int,itemKinds:Int,payment:String) {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL; setPadding(dp(22),dp(28),dp(22),dp(22)); setBackgroundColor(Color.WHITE) }
        root.addView(TextView(this).apply { text="ORDER REVIEW"; textSize=12f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); gravity=Gravity.CENTER })
        root.addView(TextView(this).apply { text="Confirm your order"; textSize=24f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); gravity=Gravity.CENTER; setPadding(0,dp(12),0,dp(14)) })
        root.addView(TextView(this).apply { text=itemKinds.toString()+" product types\nAmount payable: ₹"+total+"\nPayment: "+payment+"\n\nDelivery address:\n"+(prefs.getString("address","") ?: ""); textSize=15f; setTextColor(ink); gravity=Gravity.CENTER; setPadding(dp(16),dp(20),dp(16),dp(20)); background=rounded(Color.rgb(247,249,247),dp(12)) })
        root.addView(TextView(this).apply { text="Order confirmation and tracking shown here are saved locally for preview."; textSize=12f; setTextColor(muted); gravity=Gravity.CENTER; setPadding(0,dp(14),0,dp(14)) })
        val confirm=button("PLACE ORDER",green); val lp=LinearLayout.LayoutParams(-1,dp(52)); lp.topMargin=dp(10); root.addView(confirm,lp)
        confirm.setOnClickListener { placeDemoOrder(total,itemKinds) }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun showMenu() {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(247,249,247)); setPadding(dp(18),dp(18),dp(18),dp(18)) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply { text="‹  BACK"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { buildScreen() } },LinearLayout.LayoutParams(0,dp(48),1f))
        header.addView(TextView(this).apply { text="GRAM SETU"; textSize=18f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green) })
        root.addView(header)
        root.addView(TextView(this).apply { text="Your account & services"; textSize=22f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(16),0,dp(16)) })
        val options=listOf("My Profile","My Orders","Shop by Categories","My Wishlist","Delivery Address","Delivery Information","About GRAM SETU","Log Out")
        val actions=listOf<()->Unit>(
            { showAccountPage() }, { showOrders() }, { showCategoriesPage() }, { showWishlistPage() },
            { showLocationPicker() }, { showDeliveryInfoPage() }, { showAboutPage() },
            { FirebaseAuth.getInstance().signOut(); prefs.edit().remove("phone").apply(); showPhoneLogin() }
        )
        options.forEachIndexed { index,label ->
            val item=TextView(this).apply { text=label+"     ›"; textSize=16f; setTextColor(ink); setPadding(dp(16),dp(17),dp(12),dp(17)); background=rounded(Color.WHITE,dp(12)); setOnClickListener { actions[index]() } }
            val lp=LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(9); root.addView(item,lp)
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun showAccountPage() {
        showDedicatedPage("My Profile","Mobile number\n+91 "+(prefs.getString("phone","Not added") ?: "Not added")+"\n\nDelivery address\n"+(prefs.getString("address","Not added") ?: "Not added")) {
            addPageButton(it,"EDIT DELIVERY ADDRESS") { showLocationPicker() }
            addPageButton(it,"MY ORDERS") { showOrders() }
        }
    }

    private fun showCategoriesPage() {
        val cats=allProducts.map { it.category }.distinct()
        showDedicatedPage("All Categories",cats.joinToString("\n\n") { "•  "+it }) {
            cats.forEach { category -> addPageButton(it,category.uppercase(Locale.getDefault())) { selectedCategory=category; buildScreen() } }
        }
    }

    private fun showWishlistPage() {
        val items=wishlist.mapNotNull { id -> allProducts.find { it.id==id } }
        showDedicatedPage("My Wishlist",if(items.isEmpty()) "Your wishlist is empty." else items.joinToString("\n\n") { it.name+" • ₹"+it.price }) {
            items.forEach { p -> addPageButton(it,"ADD "+p.name+" TO CART") { cart[p.id]=(cart[p.id] ?: 0)+1; saveLocalState(); updateCartBar(); showCart() } }
        }
    }

    private fun showDeliveryInfoPage() {
        showDedicatedPage("Delivery Information","Nearby-stock products: estimated 30–60 minutes.\nSourced products: estimated next-day delivery.\n\nThese are catalogue estimates; live stock and rider dispatch are not connected in this offline build.") {}
    }

    private fun showAboutPage() {
        showDedicatedPage("About GRAM SETU","GRAM SETU\nA neighbourhood marketplace for groceries, food, fashion, electronics, hardware, home essentials and more.\n\nProudly Made in India.") {}
    }

    private fun showDedicatedPage(title:String,message:String,extra:(LinearLayout)->Unit) {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(16),dp(18),dp(18)); setBackgroundColor(Color.rgb(247,249,247)) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply { text="‹  BACK"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { showMenu() } },LinearLayout.LayoutParams(0,dp(48),1f))
        header.addView(TextView(this).apply { text="GRAM SETU"; textSize=16f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green) })
        root.addView(header)
        root.addView(TextView(this).apply { text=title; textSize=23f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(16),0,dp(14)) })
        root.addView(TextView(this).apply { text=message; textSize=15f; setTextColor(ink); setPadding(dp(15),dp(16),dp(15),dp(16)); background=rounded(Color.WHITE,dp(12)) })
        extra(root); setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun addPageButton(parent:LinearLayout,label:String,action:()->Unit) {
        val b=button(label,green); val lp=LinearLayout.LayoutParams(-1,dp(48)); lp.topMargin=dp(10); parent.addView(b,lp); b.setOnClickListener { action() }
    }


    private fun authShell(title:String, subtitle:String):LinearLayout {
        val root=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(24),dp(34),dp(24),dp(24))
        }
        root.addView(TextView(this).apply {
            text="GRAM SETU"; textSize=28f; typeface=Typeface.DEFAULT_BOLD
            setTextColor(green); gravity=Gravity.CENTER
        },LinearLayout.LayoutParams(-1,dp(62)))
        root.addView(TextView(this).apply {
            text="ग्राम सेतु  •  Proudly Made in India"; textSize=12f
            setTextColor(muted); gravity=Gravity.CENTER
        },LinearLayout.LayoutParams(-1,dp(30)))
        root.addView(android.view.View(this),LinearLayout.LayoutParams(1,0,1f))
        root.addView(TextView(this).apply {
            text=title; textSize=25f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink)
        })
        root.addView(TextView(this).apply {
            text=subtitle; textSize=14f; setTextColor(muted); setPadding(0,dp(9),0,dp(20))
        })
        return root
    }

    private fun showPhoneLogin() {
        val root=authShell("Login or create account","Enter your mobile number to get started.")
        root.addView(TextView(this).apply { text="Mobile number"; textSize=13f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink) })
        val phone=EditText(this).apply { hint="+91 10-digit mobile number"; inputType=android.text.InputType.TYPE_CLASS_PHONE; setSingleLine(true); textSize=18f; setPadding(dp(14),dp(12),dp(14),dp(12)); background=rounded(Color.rgb(245,247,245),dp(10)) }
        root.addView(phone,LinearLayout.LayoutParams(-1,dp(54)))
        root.addView(TextView(this).apply { text="A real verification code will be sent by SMS."; textSize=11f; setTextColor(muted); setPadding(0,dp(14),0,dp(14)) })
        val go=button("CONTINUE",green); root.addView(go,LinearLayout.LayoutParams(-1,dp(52)))
        go.setOnClickListener {
            val number=phone.text.toString().filter { it.isDigit() }.takeLast(10)
            if(number.length!=10) { phone.error="Enter a valid 10-digit number"; return@setOnClickListener }
            beginPhoneVerification(number)
        }
        root.addView(android.view.View(this),LinearLayout.LayoutParams(1,0,1f))
        root.addView(TextView(this).apply { text="Proudly Made in India"; textSize=12f; setTextColor(muted); gravity=Gravity.CENTER },LinearLayout.LayoutParams(-1,dp(34)))
        setContentView(root)
    }

    private fun beginPhoneVerification(number:String) {
        if(FirebaseApp.initializeApp(this)==null) {
            AlertDialog.Builder(this).setTitle("Online login setup pending")
                .setMessage("Firebase Android configuration is required. Add app/google-services.json and enable Phone Authentication.")
                .setPositiveButton("OK",null).show()
            return
        }
        val auth=FirebaseAuth.getInstance()
        firebaseAuth=auth
        pendingPhone=number
        val callbacks=object:PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential:PhoneAuthCredential) { finishPhoneSignIn(credential) }
            override fun onVerificationFailed(error:FirebaseException) {
                AlertDialog.Builder(this@OfflineDemoActivity).setTitle("OTP not sent")
                    .setMessage(error.localizedMessage ?: "Please check the number and try again.")
                    .setPositiveButton("OK",null).show()
            }
            override fun onCodeSent(id:String,token:PhoneAuthProvider.ForceResendingToken) {
                pendingVerificationId=id
                showOtpEntry(number)
            }
        }
        val options=PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber("+91"+number)
            .setTimeout(60L,TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
        Toast.makeText(this,"Sending OTP…",Toast.LENGTH_SHORT).show()
    }

    private fun showOtpEntry(number:String) {
        val root=authShell("Verify your number","Enter the code sent to +91 "+number)
        val code=EditText(this).apply { hint="6-digit OTP"; inputType=android.text.InputType.TYPE_CLASS_NUMBER; setSingleLine(true); textSize=22f; setPadding(dp(14),dp(12),dp(14),dp(12)); background=rounded(Color.rgb(245,247,245),dp(10)) }
        root.addView(code,LinearLayout.LayoutParams(-1,dp(56)))
        val verify=button("VERIFY & CONTINUE",green)
        val lp=LinearLayout.LayoutParams(-1,dp(52)); lp.topMargin=dp(15); root.addView(verify,lp)
        verify.setOnClickListener {
            val value=code.text.toString().trim()
            val id=pendingVerificationId
            if(value.length!=6) { code.error="Enter 6 digits"; return@setOnClickListener }
            if(id.isNullOrBlank()) { code.error="Request another OTP"; return@setOnClickListener }
            finishPhoneSignIn(PhoneAuthProvider.getCredential(id,value))
        }
        val resend=button("RESEND OTP",Color.rgb(238,246,240)).apply { setTextColor(green) }
        val rp=LinearLayout.LayoutParams(-1,dp(48)); rp.topMargin=dp(9); root.addView(resend,rp)
        resend.setOnClickListener { beginPhoneVerification(number) }
        val back=button("CHANGE NUMBER",Color.rgb(238,246,240)).apply { setTextColor(green) }
        val bp=LinearLayout.LayoutParams(-1,dp(48)); bp.topMargin=dp(8); root.addView(back,bp)
        back.setOnClickListener { showPhoneLogin() }
        root.addView(android.view.View(this),LinearLayout.LayoutParams(1,0,1f))
        setContentView(root)
    }

    private fun finishPhoneSignIn(credential:PhoneAuthCredential) {
        val auth=firebaseAuth ?: FirebaseAuth.getInstance()
        auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if(task.isSuccessful) {
                val number=task.result?.user?.phoneNumber ?: pendingPhone ?: ""
                prefs.edit().putString("phone",number).apply()
                buildScreen()
                if(prefs.getString("address","").isNullOrBlank()) showLocationPicker()
            } else {
                AlertDialog.Builder(this).setTitle("OTP verification failed")
                    .setMessage(task.exception?.localizedMessage ?: "Invalid or expired OTP.")
                    .setPositiveButton("OK",null).show()
            }
        }
    }

    private fun showLocationPicker() {
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(18),dp(20),dp(18)); setBackgroundColor(Color.rgb(247,249,247)) }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply { text="‹  BACK"; textSize=14f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green); setOnClickListener { buildScreen() } },LinearLayout.LayoutParams(0,dp(48),1f))
        header.addView(TextView(this).apply { text="GRAM SETU"; textSize=16f; typeface=Typeface.DEFAULT_BOLD; setTextColor(green) })
        root.addView(header)
        root.addView(TextView(this).apply { text="Where should we deliver?"; textSize=24f; typeface=Typeface.DEFAULT_BOLD; setTextColor(ink); setPadding(0,dp(18),0,dp(8)) })
        root.addView(TextView(this).apply { text="Add your complete address with house number, street, area and PIN code."; textSize=13f; setTextColor(muted); setPadding(0,0,0,dp(15)) })
        val address=EditText(this).apply { hint="House / flat, street, landmark, area, city, PIN"; minLines=3; maxLines=5; textSize=15f; setPadding(dp(13),dp(12),dp(13),dp(12)); background=rounded(Color.WHITE,dp(12)); setText(prefs.getString("address","") ?: "") }
        root.addView(address,LinearLayout.LayoutParams(-1,dp(112)))
        val gps=button("USE CURRENT PHONE LOCATION",Color.rgb(235,247,238)).apply { setTextColor(green) }
        val glp=LinearLayout.LayoutParams(-1,dp(50)); glp.topMargin=dp(12); root.addView(gps,glp)
        gps.setOnClickListener { requestCurrentLocation(address) }
        val save=button("SAVE DELIVERY ADDRESS",green)
        val slp=LinearLayout.LayoutParams(-1,dp(52)); slp.topMargin=dp(12); root.addView(save,slp)
        save.setOnClickListener {
            val value=address.text.toString().trim()
            val pin=Regex(".*[0-9]{6}.*").matches(value)
            if(value.length<12 || !pin) { address.error="Enter full address with 6-digit PIN code"; return@setOnClickListener }
            prefs.edit().putString("address",value).apply(); updateLocationLabel()
            Toast.makeText(this,"Delivery address saved on this device.",Toast.LENGTH_SHORT).show()
            if(cart.isNotEmpty()) showCart() else buildScreen()
        }
        root.addView(android.view.View(this),LinearLayout.LayoutParams(1,0,1f))
        root.addView(TextView(this).apply { text="Proudly Made in India"; textSize=12f; gravity=Gravity.CENTER; setTextColor(muted) },LinearLayout.LayoutParams(-1,dp(32)))
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun requestCurrentLocation(address:EditText) {
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION),locationPermissionRequest)
            Toast.makeText(this,"Allow location access, then tap Use Current Phone Location again.",Toast.LENGTH_LONG).show()
            return
        }
        try {
            val manager=getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers=manager.getProviders(true)
            val location=providers.asSequence().mapNotNull { provider ->
                try { manager.getLastKnownLocation(provider) } catch (_:SecurityException) { null }
            }.maxByOrNull { it.time }
            if(location!=null) {
                address.setText("Current location • %.5f, %.5f".format(Locale.US,location.latitude,location.longitude))
            } else {
                Toast.makeText(this,"No recent location fix. Turn on phone location or enter address manually.",Toast.LENGTH_LONG).show()
                try { startActivity(android.content.Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) } catch (_:Exception) {}
            }
        } catch (_:Exception) {
            Toast.makeText(this,"Could not read phone location. Please enter address manually.",Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults)
        if(requestCode==locationPermissionRequest) {
            if(grantResults.any { it==PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this,"Location permission granted. Tap Use Current Phone Location again.",Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this,"Location permission not granted. You can type your address.",Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateLocationLabel() {
        if(::locationLabel.isInitialized) locationLabel.text="⌖  "+(prefs.getString("address","Add delivery location") ?: "Add delivery location")
    }

    private fun updateCartBar() {
        val qty=cart.values.sum()
        val amount=cart.entries.sumOf { (id,q)->(allProducts.find { it.id==id }?.price ?: 0)*q }
        countLabel.text=qty.toString()+" items in cart  •  ₹"+amount
    }
    private fun button(label:String,color:Int)=TextView(this).apply {
        text=label; textSize=12f; typeface=Typeface.DEFAULT_BOLD; gravity=Gravity.CENTER; setTextColor(Color.WHITE); background=rounded(color,dp(9)); isClickable=true; isFocusable=true
    }
    private fun rounded(color:Int,radius:Int)=GradientDrawable().apply { setColor(color); cornerRadius=radius.toFloat() }
    private fun dp(value:Int)=(value*resources.displayMetrics.density).toInt()
}
