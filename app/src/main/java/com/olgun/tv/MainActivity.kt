package com.olgun.tv
import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.net.Uri
import android.graphics.Color
import android.view.View
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {
 data class Channel(val name:String,val category:String,val url:String,val direct:Boolean=false,val country:String="TR")
 private val channels=mutableListOf(
 Channel("24 TV","Haber","https://turkmedya-live.ercdn.net/tv24/tv24.m3u8",true),
 Channel("TRT World","Haber","https://tv-trtworld.live.trt.com.tr/master_720.m3u8",true),
 Channel("360 TV","Ulusal TV","https://turkmedya-live.ercdn.net/tv360/tv360.m3u8",true),
 Channel("TV4","Ulusal TV","https://turkmedya-live.ercdn.net/tv4/tv4.m3u8",true),
 Channel("CNN Türk","Haber","https://live.duhnet.tv/S2/HLS_LIVE/cnnturknp/playlist.m3u8",true),
 Channel("Haber Global","Haber","https://haberglobal-live.daioncdn.net/haberglobal/haberglobal.m3u8",true),
 Channel("Halk TV","Haber","https://halktv.daioncdn.net/halktv/master.m3u8",true),
 Channel("Sözcü TV","Haber","https://szctv.daioncdn.net/szctv/master.m3u8",true),
 Channel("France 24","Haber","https://live.france24.com/hls/live/2037218/F24_EN_HI_HLS/master_2300.m3u8",true,"FR"),
 Channel("TRT 1","Ulusal TV","https://tv-trt1.medya.trt.com.tr/master.m3u8",true),
 Channel("TRT Avaz","Ulusal TV","https://tv-trtavaz.medya.trt.com.tr/master_720.m3u8",true),
 Channel("TRT 2","Sinema","https://tv-trt2.medya.trt.com.tr/master.m3u8",true),
 Channel("TRT Belgesel","Belgesel","https://trt.daioncdn.net/trt-belgesel/master.m3u8?app=web",true),
 Channel("DMAX","Belgesel","https://dogus-live.daioncdn.net/dmax/dmax_720p.m3u8",true))
 private lateinit var player:ExoPlayer
 private lateinit var video:PlayerView
 private lateinit var web:WebView
 private lateinit var rootLayout:LinearLayout
 private var fullscreen=false
 private var active:Channel?=null
 private var attempts=0
 private val unavailable=mutableSetOf<String>()
 private val handler=android.os.Handler(android.os.Looper.getMainLooper())
 private var generation=0
 private val order=listOf("Haber","Ulusal TV","Sinema","Belgesel","TED","Eğitim ve bilim")
 private lateinit var list:LinearLayout
 private lateinit var search:EditText
 private lateinit var status:TextView
 private var category="Tümü"
 private var favorites=mutableSetOf<String>()
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 override fun onCreate(savedInstanceState:Bundle?) {
 super.onCreate(savedInstanceState)
 favorites=getPreferences(0).getStringSet("favorites",emptySet())!!.toMutableSet()
 val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(12),dp(12),dp(8));setBackgroundColor(Color.rgb(248,250,252))}
 rootLayout=root
 setContentView(root)
 root.setOnApplyWindowInsetsListener { v, insets -> if(fullscreen)v.setPadding(0,0,0,0) else v.setPadding(dp(12),insets.systemWindowInsetTop+dp(12),dp(12),insets.systemWindowInsetBottom+dp(8)); insets }
 root.addView(TextView(this).apply{text="TV  •  Canlı yayın ve eğitim";textSize=22f;setTextColor(Color.rgb(15,23,42))})
 val http=androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setUserAgent("TV Android Media3")
 player=ExoPlayer.Builder(this).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(this).setDataSourceFactory(http)).build()
 player.addListener(object:androidx.media3.common.Player.Listener{
 override fun onPlaybackStateChanged(state:Int){if(state==androidx.media3.common.Player.STATE_READY){status.text=(active?.name?:"")+" • Canlı";attempts=0}}
 override fun onPlayerError(error:androidx.media3.common.PlaybackException){
 val c=active?:return
 val token=generation
 val code=(error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode
 if(attempts<2 && (code==null||code>=500) && error.errorCode in 2000..2002){
 attempts++;status.text=c.name+" • Yeniden bağlanılıyor ("+attempts+"/2)"
 handler.postDelayed({if(token==generation&&!isFinishing&&!isDestroyed){player.prepare();player.play()}},2000L*attempts)
 }else{if(code==403||code==404||code==410){unavailable.add(c.url);refresh()};status.text=c.name+" • "+(if(code==403)"Yayıncı erişime izin vermiyor (403)" else if(code==404)"Yayın adresi bulunamadı (404)" else if(code!=null)"HTTP "+code else error.errorCodeName);Toast.makeText(this@MainActivity,status.text,Toast.LENGTH_LONG).show()}
 }
 })
 video=PlayerView(this).apply{player=this@MainActivity.player;visibility=View.GONE}
 root.addView(video,LinearLayout.LayoutParams(-1,dp(200)))
 web=WebView(this).apply{visibility=View.GONE;settings.javaScriptEnabled=true;settings.domStorageEnabled=true;settings.allowFileAccess=false;settings.allowContentAccess=false;webViewClient=object:WebViewClient(){override fun shouldOverrideUrlLoading(view:WebView,request:android.webkit.WebResourceRequest):Boolean = request.url.scheme!="https"};webChromeClient=WebChromeClient()}
 root.addView(web,LinearLayout.LayoutParams(-1,dp(240)))
 status=TextView(this).apply{text="İzlemek için bir kanal seçin.";textSize=14f}
 root.addView(status)
 root.addView(Button(this).apply{text="Yatay tam ekran";setOnClickListener{if(active!=null)toggleFull()}})
 search=EditText(this).apply{hint="Kanal ara";setSingleLine(true)}
 root.addView(search)
 val categories=listOf("Tümü")+order+listOf("Favoriler")
 val spinner=Spinner(this)
 spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,categories)
 root.addView(spinner)
 val scroll=ScrollView(this);list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 spinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{override fun onNothingSelected(p:AdapterView<*>?){};override fun onItemSelected(p:AdapterView<*>?,v:View?,pos:Int,id:Long){category=categories[pos];refresh()}}
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?) {}})
 refresh()
 updateCatalog()
 checkStreams()
 }
 private fun checkStreams(){
 val snapshot=channels.toList()
 Thread{
 val failed=mutableSetOf<String>()
 snapshot.forEach{c->
 try{
 val conn=java.net.URL(c.url).openConnection() as javax.net.ssl.HttpsURLConnection
 conn.connectTimeout=5000;conn.readTimeout=5000;conn.setRequestProperty("User-Agent","TV Android Media3")
 try{if(conn.responseCode in listOf(403,404,410))failed.add(c.url)}finally{conn.disconnect()}
 }catch(_:Exception){}
 }
 runOnUiThread{if(!isDestroyed&&!isFinishing){unavailable.addAll(failed);refresh()}}
 }.start()
 }
 private fun updateCatalog(){
 fun merge(raw:String){
 val array=org.json.JSONArray(raw)
 for(i in 0 until array.length()){
 val item=array.getJSONObject(i)
 val name=item.optString("name").trim()
 val cat=item.optString("category")
 val url=item.optString("url")
 val country=item.optString("country")
 if(name.isBlank()||name.length>80||cat !in order||country.length!=2||!item.optBoolean("approved")||!item.optBoolean("familySafe")||!item.optBoolean("free")||item.optString("permission").isBlank())continue
 if(!url.startsWith("https://")||!android.net.Uri.parse(url).path.orEmpty().endsWith(".m3u8",true))continue
 val existing=channels.indexOfFirst{it.name.equals(name,true)}
 if(existing>=0)channels[existing]=Channel(name,cat,url,true,country) else if(channels.none{it.url==url})channels.add(Channel(name,cat,url,true,country))
 }
 }
 try{merge(getPreferences(0).getString("catalog","[]")?:"[]")}catch(_:Exception){}
 refresh()
 Thread{
 try{
 val conn=java.net.URL("https://raw.githubusercontent.com/muhammedyusufolgun/TV/main/catalog.json").openConnection() as javax.net.ssl.HttpsURLConnection
 conn.connectTimeout=5000;conn.readTimeout=5000;conn.instanceFollowRedirects=false
 val raw=try{conn.inputStream.bufferedReader().use{it.readText()}}finally{conn.disconnect()}
 if(raw.length>250000)return@Thread
 org.json.JSONArray(raw)
 runOnUiThread{if(!isFinishing&&!isDestroyed){try{merge(raw);getPreferences(0).edit().putString("catalog",raw).apply();refresh()}catch(_:Exception){}}}
 }catch(_:Exception){}
 }.start()
 }
 private fun refresh(){
 list.removeAllViews()
 val colors=listOf("#DC2626","#2563EB","#7C3AED","#059669","#D97706","#0369A1")
 val symbols=listOf("📰","📺","🎬","🌍","🎓","🔬")
 order.forEachIndexed{index,cat->
 val items=channels.filter{it.url !in unavailable&&it.category==cat&&(category=="Tümü"||category==cat||(category=="Favoriler"&&it.name in favorites))&&it.name.contains(search.text.toString(),true)}.sortedBy{if(it.country=="TR")0 else 1}
 if(items.isNotEmpty()){
 list.addView(TextView(this).apply{text=cat;textSize=19f;setTextColor(Color.parseColor(colors[index]));setPadding(0,dp(12),0,dp(6))})
 items.chunked(3).forEach{chunk->
 val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
 chunk.forEach{c->
 val tile=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(dp(4),dp(6),dp(4),dp(4));background=GradientDrawable().apply{setColor(Color.WHITE);cornerRadius=dp(10).toFloat();setStroke(dp(1),Color.LTGRAY)};setOnClickListener{open(c)}}
 val emblem=TextView(this).apply{text=symbols[index]+"\n"+c.name;gravity=Gravity.CENTER;textSize=15f;setTextColor(Color.WHITE);background=GradientDrawable().apply{setColor(Color.parseColor(colors[index]));cornerRadius=dp(8).toFloat()}}
 tile.addView(emblem,LinearLayout.LayoutParams(-1,dp(74)))
 tile.addView(TextView(this).apply{text=if(c.name in favorites)"★" else "☆";gravity=Gravity.CENTER;textSize=22f;setOnClickListener{if(!favorites.add(c.name))favorites.remove(c.name);getPreferences(0).edit().putStringSet("favorites",favorites.toSet()).apply();refresh()}},LinearLayout.LayoutParams(-1,dp(32)))
 row.addView(tile,LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(3),dp(3),dp(3),dp(3))})
 }
 repeat(3-chunk.size){row.addView(View(this),LinearLayout.LayoutParams(0,1,1f))}
 list.addView(row)
 }
 }
 }
 }
 private fun open(c:Channel){
 generation++;attempts=0
 status.text=c.name+" • Bağlanıyor…"
 web.stopLoading();web.visibility=View.GONE;player.stop();video.visibility=View.GONE;active=null
 if(!c.direct){status.text=c.name+" — Doğrudan izinli yayın adresi henüz mevcut değil.";return}
 active=c;video.visibility=View.VISIBLE;player.setMediaItem(MediaItem.Builder().setUri(c.url).setMimeType(androidx.media3.common.MimeTypes.APPLICATION_M3U8).build());player.prepare();player.play()
 }
 private fun toggleFull(){
 fullscreen=!fullscreen
 requestedOrientation=if(fullscreen)android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
 for(i in 0 until rootLayout.childCount){val child=rootLayout.getChildAt(i);if(child!=video)child.visibility=if(fullscreen||child==web)View.GONE else View.VISIBLE}
 rootLayout.setPadding(if(fullscreen)0 else dp(12),0,if(fullscreen)0 else dp(12),0)
 video.resizeMode=if(fullscreen)androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM else androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
 video.layoutParams=if(fullscreen)LinearLayout.LayoutParams(-1,0,1f) else LinearLayout.LayoutParams(-1,dp(200))
 window.decorView.systemUiVisibility=if(fullscreen)5894 else 0
 rootLayout.requestApplyInsets()
 }
 override fun onBackPressed(){if(fullscreen)toggleFull() else super.onBackPressed()}
 override fun onStop(){super.onStop();player.pause();web.onPause()}
 override fun onResume(){super.onResume();if(::web.isInitialized)web.onResume()}
 override fun onDestroy(){handler.removeCallbacksAndMessages(null);player.release();web.destroy();super.onDestroy()}
}
