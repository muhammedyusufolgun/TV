package com.olgun.tv
import android.app.Activity
import android.os.Bundle
import android.content.Intent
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
 Channel("TRT 1","Ulusal TV","https://www.trt1.com.tr/canli-izle"),
 Channel("Kanal D","Ulusal TV","https://www.kanald.com.tr/canli-yayin"),
 Channel("ATV","Ulusal TV","https://www.atv.com.tr/canli-yayin"),
 Channel("Show TV","Ulusal TV","https://www.showtv.com.tr/canli-yayin"),
 Channel("TRT 2","Sinema","https://www.trt2.com.tr/"),
 Channel("TRT Belgesel","Belgesel","https://www.trtbelgesel.com.tr/"),
 Channel("NASA+","Belgesel","https://plus.nasa.gov/"),
 Channel("DW Documentary","Belgesel","https://www.youtube.com/@DWDocumentary"),
 Channel("TED","TED, eğitim ve bilim","https://www.ted.com/talks"),
 Channel("TED-Ed","TED, eğitim ve bilim","https://ed.ted.com/"),
 Channel("Khan Academy","TED, eğitim ve bilim","https://www.khanacademy.org/"),
 Channel("MIT OpenCourseWare","TED, eğitim ve bilim","https://ocw.mit.edu/"),
 Channel("BBC Learning English","TED, eğitim ve bilim","https://www.bbc.co.uk/learningenglish"),
 Channel("TRT Haber","Haber","https://www.trthaber.com/canli-yayin-izle.html"),
 Channel("NTV","Haber","https://www.ntv.com.tr/canli-yayin"),
 Channel("France 24","Haber","https://www.france24.com/en/live"),
 Channel("DW","Haber","https://www.dw.com/en/live-tv/s-100825"))
 private lateinit var player:ExoPlayer
 private lateinit var video:PlayerView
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
 setContentView(root)
 root.setOnApplyWindowInsetsListener { v, insets -> v.setPadding(dp(12),insets.systemWindowInsetTop+dp(12),dp(12),insets.systemWindowInsetBottom+dp(8)); insets }
 root.addView(TextView(this).apply{text="TV  •  Canlı yayın ve eğitim";textSize=22f;setTextColor(Color.rgb(15,23,42))})
 player=ExoPlayer.Builder(this).build()
 video=PlayerView(this).apply{player=this@MainActivity.player;visibility=View.GONE}
 root.addView(video,LinearLayout.LayoutParams(-1,dp(200)))
 status=TextView(this).apply{text="Bir kanal seçin. Resmi yayınlar tarayıcıda açılır.";textSize=14f}
 root.addView(status)
 search=EditText(this).apply{hint="Kanal ara";setSingleLine(true)}
 root.addView(search)
 val categories=listOf("Tümü","Ulusal TV","Sinema","Belgesel","TED, eğitim ve bilim","Haber","Favoriler")
 val spinner=Spinner(this)
 spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,categories)
 root.addView(spinner)
 val scroll=ScrollView(this);list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 spinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{override fun onNothingSelected(p:AdapterView<*>?){};override fun onItemSelected(p:AdapterView<*>?,v:View?,pos:Int,id:Long){category=categories[pos];refresh()}}
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?) {}})
 refresh()
 }
 private fun refresh(){list.removeAllViews();channels.filter{(category=="Tümü"||category==it.category||(category=="Favoriler"&&it.name in favorites))&&it.name.contains(search.text.toString(),true)}.forEach{c->
 val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setBackgroundColor(Color.WHITE)}
 val b=Button(this).apply{text=c.name;isAllCaps=false;setOnClickListener{open(c)}}
 row.addView(b,LinearLayout.LayoutParams(0,dp(56),1f))
 row.addView(Button(this).apply{text=if(c.name in favorites)"★" else "☆";setOnClickListener{if(!favorites.add(c.name))favorites.remove(c.name);getPreferences(0).edit().putStringSet("favorites",favorites.toSet()).apply();refresh()}},LinearLayout.LayoutParams(dp(64),dp(56)))
 list.addView(row)
 }}
 private fun open(c:Channel){status.text=c.name;if(c.direct){video.visibility=View.VISIBLE;player.setMediaItem(MediaItem.fromUri(c.url));player.prepare();player.play()}else{player.pause();video.visibility=View.GONE;try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(c.url)))}catch(e:Exception){status.text="Yayın açılamadı."}}}
 override fun onStop(){super.onStop();player.pause()}
 override fun onDestroy(){player.release();super.onDestroy()}
}
