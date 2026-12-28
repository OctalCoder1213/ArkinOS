package dev.arkinos.home

import android.app.*
import android.content.*
import android.content.pm.ResolveInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.text.*
import android.view.*
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("display", MODE_PRIVATE) }
    private val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
    private val wallpapers = listOf("Alpine dusk", "Blue silence", "Outer orbit", "Evergreen")
    private var apps = listOf<ResolveInfo>()
    private var selected = ""
    private lateinit var wallpaper: ImageView
    private lateinit var strip: LinearLayout
    private lateinit var heading: TextView
    private lateinit var manage: TextView
    private val constrained by lazy {
        val manager=getSystemService(ActivityManager::class.java)
        val info=ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        manager.isLowRamDevice || info.totalMem in 1L..(1280L * 1024 * 1024)
    }
    private val lite get()=prefs.getBoolean("lite",constrained)
    private var motion
        get() = !lite && prefs.getBoolean("motion",true)
        set(value) { prefs.edit().putBoolean("motion",value).apply() }
    private fun dp(n:Int) = (n*resources.displayMetrics.density).toInt()
    private fun color(hex:String) = Color.parseColor("#"+hex)
    private fun panel(fill:String, radius:Int=14, stroke:String="26FFFFFF",width:Int=1) =
        GradientDrawable().apply {
            setColor(color(fill)); cornerRadius=dp(radius).toFloat()
            setStroke(dp(width),color(stroke))
        }
    private fun label(s:String,size:Int,bold:Boolean=false) = TextView(this).apply {
        text=s; textSize=size.toFloat(); setTextColor(Color.WHITE)
        typeface=Typeface.create(if(bold) "sans-serif-medium" else "sans-serif",0)
        gravity=Gravity.CENTER_VERTICAL; isSingleLine=true; ellipsize=TextUtils.TruncateAt.END
    }
    private fun FrameLayout.place(v:View,x:Int,y:Int,w:Int,h:Int) {
        addView(v, FrameLayout.LayoutParams(dp(w),dp(h)).apply {
            leftMargin=dp(x); topMargin=dp(y)
        })
    }
    private fun View.action(radius:Int=14, scale:Float=1.03f, onFocus:()->Unit={}, click:()->Unit) {
        isFocusable=true
        setOnClickListener { click() }
        setOnFocusChangeListener { _,active ->
            val factor=if(active) scale else 1f
            animate().cancel()
            if(motion) animate().scaleX(factor).scaleY(factor).setDuration(150).start()
            else { scaleX=factor; scaleY=factor }
            if(this is FrameLayout) translationZ=if(active) dp(6).toFloat() else 0f
            foreground=if(active) panel("12FFFFFF",radius,if(this is FrameLayout) "86E9FF" else "FFFFFF",if(this is FrameLayout) 3 else 2) else null
            if(active) onFocus()
        }
    }
    private fun ResolveInfo.name() = loadLabel(packageManager).toString()
    private fun ResolveInfo.id() = activityInfo.packageName
    private fun pinned(app:ResolveInfo)=prefs.getBoolean("pin."+app.id(),false)
    private fun open(intent:Intent) {
        try { startActivity(intent) }
        catch(e:Exception) {
            if(e !is ActivityNotFoundException && e !is SecurityException) throw e
            Toast.makeText(this,"Unavailable on this TV",Toast.LENGTH_SHORT).show()
        }
    }
    private fun launch(app:ResolveInfo) {
        selected=app.id()
        open(Intent(query).setClassName(app.id(),app.activityInfo.name).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED))
    }
    private fun updateWallpaper() {
        val i=prefs.getInt("wall",0)
        val lowRam=lite
        wallpaper.animate().cancel()
        wallpaper.alpha=1f
        val bitmap=if(i==0) assets.open("alpine.jpg").use {
            BitmapFactory.decodeStream(it,null,BitmapFactory.Options().apply {
                inSampleSize=if(lowRam) 2 else 1
                if(lowRam) inPreferredConfig=Bitmap.Config.RGB_565
            })
        } else landscape(i,if(lowRam) 800 else 1440)
        wallpaper.setImageBitmap(bitmap)
        if(motion) { wallpaper.alpha=.45f; wallpaper.animate().alpha(1f).setDuration(320).start() }
    }
    private fun hidden(app:ResolveInfo)=prefs.getBoolean("hide."+app.id(),false)
    private fun move(app:ResolveInfo,delta:Int) {
        val group=apps.filter { !hidden(it) && pinned(it)==pinned(app) }.toMutableList()
        val index=group.indexOf(app)
        if(index<0 || index+delta !in group.indices) return
        java.util.Collections.swap(group,index,index+delta)
        val order=prefs.edit()
        group.forEachIndexed { i,a -> order.putInt("pos."+a.id(),i) }
        order.apply()
        selected=app.id()
        refresh()
    }
    private data class TileKey(val component:String, val apk:String, val name:String, val favourite:Boolean)
    private var rendered:List<TileKey>?=null
    private fun refresh() {
        val rank=listOf("com.google.android.youtube.tv","com.google.android.youtube.tvmusic",
            "com.android.vending","com.google.android.play.games","com.android.tv.settings")
        apps=packageManager.queryIntentActivities(query,0)
            .filter { it.id()!=packageName && it.activityInfo.exported }.distinctBy { it.id() }
            .sortedWith(compareBy<ResolveInfo>({ !pinned(it) },{prefs.getInt("pos."+it.id(),Int.MAX_VALUE)},{rank.indexOf(it.id()).let { n->if(n<0) 99 else n }},{it.name()}))
        val visible=apps.filterNot(::hidden)
        val keys=visible.map { TileKey(it.id()+"/"+it.activityInfo.name,
            it.activityInfo.applicationInfo.sourceDir,it.name(),pinned(it)) }
        if(keys==rendered) {
            strip.post { strip.findViewWithTag<View>(selected)?.requestFocusFromTouch() }
            return
        }
        rendered=keys
        strip.removeAllViews()
        heading.text=if(visible.any(::pinned)) "Favourites & apps" else "Your apps"
        if(visible.isEmpty()) {
            strip.addView(label("Use Manage to add or restore apps",16)); manage.requestFocus(); return
        }
        var first:View?=null
        for(app in visible) {
            val tile=FrameLayout(this).apply {
                tag=app.id()
                contentDescription=app.name()
                background=panel("BF292D40",15)
                clipToOutline=true
                val banner=app.activityInfo.loadBanner(packageManager) ?: app.activityInfo.applicationInfo.loadBanner(packageManager)
                if(banner!=null) {
                    addView(ImageView(context).apply { setImageDrawable(banner); scaleType=ImageView.ScaleType.CENTER_CROP },-1,-1)
                } else {
                    val box=LinearLayout(context).apply {
                        gravity=Gravity.CENTER; orientation=LinearLayout.VERTICAL
                        addView(ImageView(context).apply { setImageDrawable(app.loadIcon(packageManager)) },dp(42),dp(42))
                        addView(label(app.name(),14,true).apply {gravity=Gravity.CENTER},dp(144),dp(24))
                    }
                    addView(box,-1,-1)
                }
                if(pinned(app)) place(label("★",13).apply {gravity=Gravity.CENTER; background=panel("99000000",12)},7,6,22,22)
                action(15,1.075f,{ selected=app.id() }) { launch(app) }
                setOnLongClickListener { edit(app); true }
            }
            if(first==null || selected==app.id()) first=tile
            strip.addView(tile,LinearLayout.LayoutParams(dp(158),dp(89)).apply { rightMargin=dp(16) })
        }
        strip.post { first?.requestFocusFromTouch() }
    }

    private fun sheet(title:String, back:(()->Unit)?=null, build:LinearLayout.(Dialog)->Unit) {
        val dialog=Dialog(this,android.R.style.Theme_Material_NoActionBar_Fullscreen)
        val overlay=FrameLayout(this).apply { setBackgroundColor(color("55040B1A"));setOnClickListener { dialog.dismiss() } }
        val body=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; isClickable=true
            setPadding(dp(24),dp(30),dp(24),dp(30))
            addView(label(title,25,true),-1,dp(54))
        }
        val scroller=ScrollView(this).apply {
            isFillViewport=true; background=panel("F2151C2C",22,"50C8DEFF")
            addView(body)
        }
        overlay.place(scroller,562,12,386,516)
        body.build(dialog)
        if(back!=null) {
            dialog.setOnCancelListener { back() }
            body.row("‹   Back") { dialog.dismiss(); back() }
        }
        body.row("Close") { dialog.dismiss() }
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        dialog.setContentView(overlay); dialog.show()
        if(motion) { scroller.translationX=dp(30).toFloat(); scroller.alpha=0f
            scroller.animate().translationX(0f).alpha(1f).setDuration(175).start() }
        body.post { body.focusablesFirst() }
    }
    private fun LinearLayout.focusablesFirst() {
        for(i in 1 until childCount) if(getChildAt(i).isFocusable) {
            getChildAt(i).requestFocusFromTouch()
            break
        }
    }
    private fun LinearLayout.row(name:String, click:()->Unit) {
        val v=label(name,16).apply {
            setPadding(dp(16),0,dp(16),0); background=panel("12FFFFFF",12,"10FFFFFF")
            action(12,1.01f,click=click)
        }
        addView(v,LinearLayout.LayoutParams(-1,dp(43)).apply { topMargin=dp(6) })
    }
    private fun edit(app:ResolveInfo):Unit = sheet(app.name(), { manageApps() }) { dialog ->
        row(if(pinned(app)) "Remove from favourites" else "Add to favourites") {
            prefs.edit().putBoolean("pin."+app.id(),!pinned(app)).apply()
            selected=app.id(); dialog.dismiss(); refresh()
        }
        row(if(hidden(app)) "Show on Home" else "Hide from Home") {
            prefs.edit().putBoolean("hide."+app.id(),!hidden(app)).apply()
            dialog.dismiss(); refresh()
        }
        val group=apps.filter { !hidden(it) && pinned(it)==pinned(app) }
        val index=group.indexOf(app)
        if(index>0) row("Move left") { dialog.dismiss(); move(app,-1) }
        if(index>=0 && index<group.lastIndex) row("Move right") { dialog.dismiss(); move(app,1) }
        row("Open app") { dialog.dismiss(); launch(app) }
        if(apps.any { it.id()=="com.android.vending" } && app.id() !in listOf("com.android.tv.settings","com.android.vending")) {
            row("Check for updates in Play Store") {
                dialog.dismiss()
                open(Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id="+app.id())).setPackage("com.android.vending"))
            }
        }
        row("App info") { dialog.dismiss(); open(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+app.id()))) }
    }
    private fun manageApps():Unit = sheet("Manage apps") { d ->
        apps.find { it.id()=="com.android.vending" }?.let { store ->
            row("Get apps from Play Store") { d.dismiss(); launch(store) }
        }
        apps.forEach { a -> row((if(hidden(a)) "Hidden   ·   " else if(pinned(a)) "★   " else "")+a.name()) { d.dismiss(); edit(a) } }
    }
    private fun deviceInfo():Unit = sheet("Device info",::settings) { _ ->
        val ram = ActivityManager.MemoryInfo()
        getSystemService(ActivityManager::class.java).getMemoryInfo(ram)
        val disk = android.os.StatFs(filesDir.absolutePath)
        val display = resources.displayMetrics
        fun size(bytes:Long) = android.text.format.Formatter.formatFileSize(this@MainActivity,bytes)
        fun item(key:String,value:String) {
            val line=LinearLayout(context).apply {
                gravity=Gravity.CENTER_VERTICAL
                addView(label(key,14).apply { setTextColor(color("BBC5DA")) },dp(106),-2)
                addView(label(value,15,true).apply {
                    gravity=Gravity.END or Gravity.CENTER_VERTICAL
                    isSingleLine=false
                },LinearLayout.LayoutParams(0,-2,1f))
            }
            addView(line,-1,dp(39))
        }
        item("ArkinOS","0.9   ·   Preview")
        item("Model",Build.MODEL)
        item("Device",Build.DEVICE)
        item("Android",Build.VERSION.RELEASE+"   ·   API "+Build.VERSION.SDK_INT)
        item("CPU ABI",Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown")
        item("Display",display.widthPixels.toString()+" × "+display.heightPixels)
        item("Usable RAM",size(ram.totalMem))
        item("Data space",size(disk.availableBytes)+" free of "+size(disk.totalBytes))
    }
    private fun resourcesPanel():Unit = sheet("Storage & memory",::settings) { dialog ->
        val manager=getSystemService(ActivityManager::class.java)
        val memory=ActivityManager.MemoryInfo()
        val disk=android.os.StatFs(filesDir.absolutePath)
        fun size(n:Long)=android.text.format.Formatter.formatFileSize(this@MainActivity,n)
        fun meter(name:String,tint:String):(Long,Long)->Unit {
            val box=LinearLayout(context).apply {
                orientation=LinearLayout.VERTICAL
                background=panel("18FFFFFF",15)
                setPadding(dp(16),dp(9),dp(16),dp(10))
            }
            val caption=label("",16,true)
            val bar=ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal).apply {
                max=100; progressTintList=android.content.res.ColorStateList.valueOf(color(tint))
            }
            val detail=label("",14).apply { setTextColor(color("CED9EF")) }
            box.addView(caption,-1,dp(31)); box.addView(bar,-1,dp(15)); box.addView(detail,-1,dp(30))
            addView(box,LinearLayout.LayoutParams(-1,dp(100)).apply { topMargin=dp(9) })
            return { free,total ->
                val used=if(total>0) ((total-free)*100/total).toInt().coerceIn(0,100) else 0
                caption.text=name+"     ·     "+used+"% used"
                bar.progress=used
                detail.text=size(free)+" available of "+size(total)
            }
        }
        val storage=meter("App storage","83DFFF")
        val ram=meter("System RAM","9AE4C8")
        fun sample() {
            manager.getMemoryInfo(memory)
            disk.restat(filesDir.absolutePath)
            storage(disk.availableBytes,disk.totalBytes)
            ram(memory.availMem,memory.totalMem)
        }
        sample()
        row("Refresh") { sample() }
    }
    private lateinit var time:TextClock
    private lateinit var date:TextClock
    private val clockModes=listOf("System", "12-hour", "24-hour", "Hidden")
    private fun applyClock() {
        val mode=prefs.getInt("clock",0)
        time.format12Hour=if(mode==2) "HH:mm" else "h:mm"
        time.format24Hour=if(mode==1) "h:mm" else "HH:mm"
        time.visibility=if(mode==3) View.GONE else View.VISIBLE
        date.visibility=time.visibility
    }

    private fun settings():Unit = sheet("Settings") { d ->
        row("Wallpaper     ·     "+wallpapers[prefs.getInt("wall",0)]) {
            d.dismiss()
            sheet("Wallpaper",::settings) { chooser ->
                wallpapers.forEachIndexed { i,name ->
                    row(name+if(i==prefs.getInt("wall",0)) "    ✓" else "") {
                        prefs.edit().putInt("wall",i).apply(); chooser.dismiss(); updateWallpaper()
                    }
                }
            }
        }
        row("Clock     ·     "+clockModes[prefs.getInt("clock",0)]) {
            d.dismiss()
            sheet("Clock & date",::settings) { chooser ->
                clockModes.forEachIndexed { i,name ->
                    row(name+if(i==prefs.getInt("clock",0)) "    ✓" else "") {
                        prefs.edit().putInt("clock",i).apply()
                        applyClock()
                        chooser.dismiss()
                    }
                }
            }
        }
        row("Manage apps") { d.dismiss(); manageApps() }
        row("Lite mode     ·     "+if(lite) "On" else "Off") {
            prefs.edit().putBoolean("lite",!lite).apply()
            d.dismiss()
            updateWallpaper()
            Toast.makeText(this@MainActivity,if(lite) "Lite mode on • Smaller wallpapers and no animations" else "Lite mode off",Toast.LENGTH_SHORT).show()
        }
        if(!lite) row("Reduce motion     ·     "+if(motion) "Off" else "On") {
            motion=!motion; d.dismiss()
            Toast.makeText(this@MainActivity,if(motion) "Animations on" else "Motion reduced",Toast.LENGTH_SHORT).show()
        }
        row("Storage & memory") { d.dismiss(); resourcesPanel() }
        row("Device info") { d.dismiss(); deviceInfo() }
        row("Android TV settings") { d.dismiss(); open(Intent(android.provider.Settings.ACTION_SETTINGS)) }
    }
    private fun search() = sheet("Search apps") { d ->
        val field=EditText(context).apply {
            hint="Type an app name"; isSingleLine=true; textSize=17f
            imeOptions=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
        }
        addView(field,-1,dp(50))
        val results=LinearLayout(context).apply {orientation=LinearLayout.VERTICAL}
        addView(results)
        fun filter() {
            results.removeAllViews()
            val term=field.text.toString().trim()
            apps.filter { it.name().contains(term,true) }.forEach { a ->
                results.row(a.name()) { d.dismiss(); launch(a) }
            }
            if(results.childCount==0) results.addView(label("No matching apps",15),-1,dp(48))
        }
        field.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int) {}
            override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int) {}
            override fun afterTextChanged(s:Editable?) { filter() }
        })
        field.setOnEditorActionListener { _,_,_ ->
            if(results.childCount==1) results.getChildAt(0).performClick()
            else results.getChildAt(0)?.requestFocus()
            true
        }
        filter()
    }
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        val root=FrameLayout(this)
        wallpaper=ImageView(this).apply { scaleType=ImageView.ScaleType.CENTER_CROP }
        root.addView(wallpaper,-1,-1); updateWallpaper()
        root.addView(View(this).apply {
            background=GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(color("64071021"),color("16071021"),color("00071021"),color("58061121"),color("FA060B16")))
        },-1,-1)
        root.addView(View(this).apply {
            background=GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(color("4B09142B"),0,0))
        },-1,-1)
        val mark=object:View(this) {
            private val p=Paint(Paint.ANTI_ALIAS_FLAG).apply {color=Color.WHITE;strokeCap=Paint.Cap.ROUND}
            override fun onDraw(c:Canvas) {
                c.scale(width/30f,height/30f); p.strokeWidth=4f
                c.drawLine(3f,25f,15f,4f,p); c.drawLine(15f,4f,27f,25f,p)
                c.drawLine(13f,24f,17f,17f,p)
            }
        }
        root.place(mark,49,32,27,27)
        root.place(label("ArkinOS",21,true),84,26,162,39)
        fun tool(text:String,searchIcon:Boolean,fn:()->Unit)=LinearLayout(this).apply {
            gravity=Gravity.CENTER
            background=panel("54131B31",21,"42FFFFFF")
            contentDescription=text
            val icon=object:View(context) {
                private val pen=Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color=Color.WHITE; style=Paint.Style.STROKE; strokeWidth=2f; strokeCap=Paint.Cap.ROUND
                }
                override fun onDraw(c:Canvas) {
                    c.scale(width/24f,height/24f)
                    if(searchIcon) {
                        c.drawCircle(10f,10f,7f,pen)
                        c.drawLine(15f,15f,21f,21f,pen)
                    } else {
                        for(i in 0..2) {
                            val y=5f+7*i
                            val x=if(i==1) 15f else 9f
                            c.drawLine(2f,y,x-2.5f,y,pen)
                            c.drawCircle(x,y,2.5f,pen)
                            c.drawLine(x+2.5f,y,22f,y,pen)
                        }
                    }
                }
            }
            addView(icon,dp(18),dp(18))
            addView(label(text,15,true).apply { setPadding(dp(9),0,0,0) })
            action(21,click=fn)
        }
        root.place(tool("Search",true,::search),650,26,120,40)
        root.place(tool("Settings",false,::settings),780,26,131,40)
        time=TextClock(this).apply {
            format12Hour="h:mm";format24Hour="HH:mm"; textSize=82f; letterSpacing=-.045f
            typeface=Typeface.create("sans-serif-light",0);setTextColor(Color.WHITE);gravity=Gravity.CENTER_VERTICAL
        }
        root.place(time,46,128,332,105)
        date=TextClock(this).apply {
            format12Hour="EEEE, d MMMM";format24Hour=format12Hour
            textSize=19f;setTextColor(Color.WHITE);gravity=Gravity.CENTER_VERTICAL
        }
        root.place(date,53,227,420,32)
        heading=label("Your apps",21,true)
        root.place(heading,53,324,400,40)
        manage=label("Manage  ›",15,true).apply {
            gravity=Gravity.CENTER; background=panel("450D1525",16)
            action(16,click=::manageApps)
        }
        root.place(manage,818,328,89,32)
        strip=LinearLayout(this).apply {
            gravity=Gravity.CENTER_VERTICAL; setPadding(dp(10),0,dp(10),0)
        }
        val scroll=HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled=false; isFocusable=false; isHorizontalFadingEdgeEnabled=false; setFadingEdgeLength(0)
            addView(strip,ViewGroup.LayoutParams(-2,-1))
        }
        val dock=View(this).apply { background=panel("381B273C",24,"36FFFFFF") }
        root.place(dock,39,365,882,118)
        root.place(scroll,43,366,874,116)
        applyClock()
        setContentView(root)
        if(state==null && motion && android.animation.ValueAnimator.areAnimatorsEnabled()) {
            // Animate the existing logo and controls without blocking input.
            mark.translationX=dp(417).toFloat()
            mark.translationY=dp(224).toFloat()
            mark.scaleX=2.4f
            mark.scaleY=2.4f
            mark.animate().translationX(0f).translationY(0f).scaleX(1f).scaleY(1f)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .setStartDelay(100).setDuration(470).start()
            for (i in root.indexOfChild(mark)+1 until root.childCount) {
                val v=root.getChildAt(i)
                v.alpha=0f
                v.translationY=dp(10).toFloat()
                android.animation.ObjectAnimator.ofPropertyValuesHolder(v,
                    android.animation.PropertyValuesHolder.ofFloat(View.TRANSLATION_Y,0f),
                    android.animation.PropertyValuesHolder.ofFloat(View.ALPHA,1f)
                ).apply {
                    startDelay=if(v===scroll || v===dock) 330L else 250L
                    duration=280L
                    start()
                }
            }
        }
    }
    override fun onResume() {
        super.onResume()
        refresh()
    }
}
