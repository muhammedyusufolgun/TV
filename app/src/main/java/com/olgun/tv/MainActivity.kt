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
 data class Channel(val name:String,val category:String,val url:String,val direct:Boolean=false)
 private val channels=listOf(
 Channel("Star TV","Ulusal TV","https://www.startv.com.tr/canli-yayin"),
 Channel("NOW","Ulusal TV","https://www.nowtv.com.tr/canli-yayin"),
 Channel("ARTE","Sinema","https://www.arte.tv/en/"),
 Channel("TEDx Talks","TED, eğitim ve bilim","https://www.youtube.com/@TEDx"),
 Channel("Crash Course","TED, eğitim ve bilim","https://www.youtube.com/@crashcourse"),
 Channel("Computerphile","TED, eğitim ve bilim","https://www.youtube.com/@Computerphile"),
 Channel("CNN Türk","Haber","https://www.cnnturk.com/canli-yayin"),
 Channel("TRT World","Haber","https://www.trtworld.com/"),
 Channel("TRT 1","Ulusal TV","https://tv-trt1.medya.trt.com.tr/master.m3u8",true),
 Channel("Kanal D","Ulusal TV","https://www.kanald.com.tr/canli-yayin"),
 Channel("ATV","Ulusal TV","https://www.atv.com.tr/canli-yayin"),
 Channel("Show TV","Ulusal TV","https://www.showtv.com.tr/canli-yayin"),
 Channel("TRT 2","Sinema","https://tv-trt2.medya.trt.com.tr/master.m3u8",true),
 Channel("TRT Belgesel","Belgesel","https://tv-trtbelgesel.medya.trt.com.tr/master.m3u8",true),
 Channel("NASA+","Belgesel","https://plus.nasa.gov/"),
 Channel("DW Documentary","Belgesel","https://www.youtube.com/@DWDocumentary"),
 Channel("TED","TED, eğitim ve bilim","https://www.ted.com/talks"),
 Channel("TED-Ed","TED, eğitim ve bilim","https://ed.ted.com/"),
 Channel("Khan Academy","TED, eğitim ve bilim","https://www.khanacademy.org/"),
 Channel("MIT OpenCourseWare","TED, eğitim ve bilim","https://ocw.mit.edu/"),
 Channel("BBC Learning English","TED, eğitim ve bilim","https://www.bbc.co.uk/learningenglish"),
 Channel("TRT Haber","Haber","https://tv-trthaber.medya.trt.com.tr/master.m3u8",true),
 Channel("NTV","Haber","https://www.ntv.com.tr/canli-yayin"),
 Channel("France 24","Haber","https://www.france24.com/en/live"),
 Channel("DW","Haber","https://www.dw.com/en/live-tv/s-100825"))
 private lateinit var player:ExoPlayer
 private lateinit var video:PlayerView
 private lateinit var web:WebView
 private lateinit var rootLayout:LinearLayout
 private var fullscreen=false
 private var active:Channel?=null
 private val order=listOf("Haber","Ulusal TV","Sinema","Belgesel","TED, eğitim ve bilim")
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
 root.setOnApplyWindowInsetsListener { v, insets -> v.setPadding(dp(12),insets.systemWindowInsetTop+dp(12),dp(12),insets.systemWindowInsetBottom+dp(8)); insets }
 root.addView(TextView(this).apply{text="TV  •  Canlı yayın ve eğitim";textSize=22f;setTextColor(Color.rgb(15,23,42))})
 player=ExoPlayer.Builder(this).build()
 player.addListener(object:androidx.media3.common.Player.Listener{override fun onPlayerError(error:androidx.media3.common.PlaybackException){status.text="Yayın açılamadı: "+(active?.name?:"");Toast.makeText(this@MainActivity,"Yayın şu anda erişilemiyor.",Toast.LENGTH_LONG).show()}})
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
 }
 private fun refresh(){
 list.removeAllViews()
 val colors=listOf("#DC2626","#2563EB","#7C3AED","#059669","#D97706")
 val symbols=listOf("📰","📺","🎬","🌍","🎓")
 order.forEachIndexed{index,cat->
 val items=channels.filter{it.category==cat&&(category=="Tümü"||category==cat||(category=="Favoriler"&&it.name in favorites))&&it.name.contains(search.text.toString(),true)}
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
 status.text=c.name
 web.stopLoading();web.visibility=View.GONE;player.stop();video.visibility=View.GONE;active=null
 if(!c.direct){status.text=c.name+" — Doğrudan izinli yayın adresi henüz mevcut değil.";return}
 active=c;video.visibility=View.VISIBLE;player.setMediaItem(MediaItem.fromUri(c.url));player.prepare();player.play()
 }
 private fun toggleFull(){
 fullscreen=!fullscreen
 requestedOrientation=if(fullscreen)android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
 for(i in 0 until rootLayout.childCount){val child=rootLayout.getChildAt(i);if(child!=video)child.visibility=if(fullscreen||child==web)View.GONE else View.VISIBLE}
 video.layoutParams=if(fullscreen)LinearLayout.LayoutParams(-1,0,1f) else LinearLayout.LayoutParams(-1,dp(200))
 window.decorView.systemUiVisibility=if(fullscreen)5894 else 0
 }
 override fun onBackPressed(){if(fullscreen)toggleFull() else super.onBackPressed()}
 override fun onStop(){super.onStop();player.pause();web.onPause()}
 override fun onResume(){super.onResume();if(::web.isInitialized)web.onResume()}
 override fun onDestroy(){player.release();web.destroy();super.onDestroy()}
}
