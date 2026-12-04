package com.olgun.tv
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import android.view.View
import android.text.TextWatcher
import android.text.Editable
class MainActivity:Activity(){
 data class Channel(val name:String,val category:String,val url:String,val country:String="TR")
 private val channels=listOf(
 Channel("TRT Haber","Haber","https://www.trthaber.com/canli-yayin-izle.html"),
 Channel("NTV","Haber","https://www.ntv.com.tr/canli-yayin"),
 Channel("CNN Türk","Haber","https://www.cnnturk.com/canli-yayin"),
 Channel("A Haber","Haber","https://www.ahaber.com.tr/canli-yayin"),
 Channel("TV100","Haber","https://www.tv100.com/canli-yayin"),
 Channel("Halk TV","Haber","https://halktv.com.tr/canli-yayin"),
 Channel("TRT 1","Ulusal","https://www.trt1.com.tr/canli-izle"),
 Channel("ATV","Ulusal","https://www.atv.com.tr/canli-yayin"),
 Channel("Kanal D","Ulusal","https://www.kanald.com.tr/canli-yayin"),
 Channel("Show TV","Ulusal","https://www.showtv.com.tr/canli-yayin"),
 Channel("Star TV","Ulusal","https://www.startv.com.tr/canli-yayin"),
 Channel("NOW","Ulusal","https://www.nowtv.com.tr/canli-yayin"),
 Channel("TRT 2","Film","https://www.trt2.com.tr/"),
 Channel("TRT Belgesel","Belgesel","https://www.trtbelgesel.com.tr/"),
 Channel("TED","Eğitim","https://www.ted.com/talks","US"),
 Channel("NASA+","Belgesel","https://plus.nasa.gov/","US"),
 Channel("France 24","Haber","https://www.france24.com/en/live","FR"),
 Channel("DW","Haber","https://www.dw.com/en/live-tv/s-100825","DE"),
 Channel("Akit TV","Haber","https://www.akittv.com.tr/canli-yayin"),
 Channel("TGRT Haber","Haber","https://www.tgrthaber.com/canli-yayin"),
 Channel("Ülke TV","Haber","https://www.ulketv.com.tr/canli-yayin"),
 Channel("24 TV","Haber","https://www.yirmidort.tv/canli-yayin"),
 Channel("Haber Global","Haber","https://haberglobal.com.tr/canli-yayin"),
 Channel("TRT World","Haber","https://www.trtworld.com/live","GB"),
 Channel("Kanal 7","Ulusal","https://www.kanal7.com/canli-izle"),
 Channel("TV8","Ulusal","https://www.tv8.com.tr/canli-yayin"),
 Channel("Beyaz TV","Ulusal","https://www.beyaztv.com.tr/canli-yayin"),
 Channel("Al Jazeera English","Haber","https://www.aljazeera.com/live","QA"),
 Channel("NHK World","Haber","https://www3.nhk.or.jp/nhkworld/en/live/","JP"),
 Channel("CNA","Haber","https://www.channelnewsasia.com/watch","SG"),
 Channel("Sky News","Haber","https://news.sky.com/watch-live","GB"),
 Channel("ABC News","Haber","https://abcnews.com/Live","US"),
 Channel("Bloomberg","Haber","https://www.bloomberg.com/live/us","US"),
 Channel("Euronews","Haber","https://www.euronews.com/live","FR"),
 Channel("Tele1","Haber","https://tele1.com.tr/canli-yayin"),
 Channel("Sözcü TV","Haber","https://www.sozcu.com.tr/canli-yayin"),
 Channel("Flash Haber","Haber","https://flashhabertv.com.tr/canli-yayin"),
 Channel("KRT","Haber","https://www.krttv.com.tr/canli-yayin"),
 Channel("Ulusal Kanal","Haber","https://www.ulusal.com.tr/canli-yayin"),
 Channel("TRT Avaz","Ulusal","https://www.trtavaz.com.tr/canli-yayin"),
 Channel("TRT Türk","Ulusal","https://www.trtturk.com.tr/canli-yayin"),
 Channel("TV4","Ulusal","https://www.tv4.com.tr/canli-yayin"),
 Channel("360","Ulusal","https://www.tv360.com.tr/canli-yayin"),
 Channel("Diyanet TV","Eğitim","https://www.diyanet.tv/canli-yayin"),
 Channel("DMAX","Belgesel","https://www.dmax.com.tr/canli-yayin"),
 Channel("TLC","Ulusal","https://www.tlctv.com.tr/canli-yayin"),
 Channel("TRT Çocuk","Eğitim","https://www.trtcocuk.net.tr/canli-yayin"),
 Channel("CGTN","Haber","https://www.cgtn.com/tv","CN"),
 Channel("Arirang","Ulusal","https://www.arirang.com/live","KR"),
 Channel("TRT Arabi","Haber","https://www.trtarabi.com/live","TR"),
 Channel("Al Jazeera Arabic","Haber","https://www.aljazeera.net/live","QA"),
 Channel("France 24 Français","Haber","https://www.france24.com/fr/direct","FR"),
 Channel("France 24 Arabic","Haber","https://www.france24.com/ar/live","FR"),
 Channel("France 24 Español","Haber","https://www.france24.com/es/en-vivo","FR"),
 Channel("DW Deutsch","Haber","https://www.dw.com/de/live-tv/s-100817","DE"),
 Channel("CBS News","Haber","https://www.cbsnews.com/live/","US"),
 Channel("NBC News NOW","Haber","https://www.nbcnews.com/now","US"),
 Channel("PBS News","Haber","https://www.pbs.org/newshour/","US"),
 Channel("UN Web TV","Eğitim","https://webtv.un.org/en","US"),
 Channel("C-SPAN","Haber","https://www.c-span.org/networks/","US"),
 Channel("TV5Monde","Ulusal","https://www.tv5monde.com/","FR"),
 Channel("Rai News 24","Haber","https://www.rainews.it/notiziari/rainews24","IT"),
 Channel("RTVE Canal 24h","Haber","https://www.rtve.es/play/videos/directo/canales-lineales/24h/","ES"),
 Channel("Al Arabiya","Haber","https://www.alarabiya.net/live-stream","SA"),
 Channel("Asharq News","Haber","https://asharq.com/live/","SA"),
 Channel("WION","Haber","https://www.wionews.com/live-tv","IN"),
 Channel("NDTV 24x7","Haber","https://www.ndtv.com/video/live/channel/ndtv24x7","IN"),
 Channel("India Today","Haber","https://www.indiatoday.in/livetv","IN"),
 Channel("ABC Australia","Haber","https://www.abc.net.au/news/live","AU"),
 Channel("CBC News","Haber","https://www.cbc.ca/news","CA"),
 Channel("KBS World","Ulusal","https://world.kbs.co.kr/","KR"),
 Channel("TVP World","Haber","https://tvpworld.com/","PL"),
 Channel("RÚV","Ulusal","https://www.ruv.is/sjonvarp/beint","IS"),
 Channel("NRK1","Ulusal","https://tv.nrk.no/direkte/nrk1","NO"),
 Channel("SVT1","Ulusal","https://www.svtplay.se/kanaler/svt1","SE"),
 Channel("ZDF","Ulusal","https://www.zdf.de/live-tv","DE"),
 Channel("Das Erste","Ulusal","https://www.ardmediathek.de/live","DE"),
 Channel("Phoenix","Haber","https://www.phoenix.de/livestream.html","DE"),
 Channel("3sat","Belgesel","https://www.3sat.de/programm/live","DE"),
 Channel("KiKA","Eğitim","https://www.kika.de/livestream","DE"),
 Channel("ARTE","Belgesel","https://www.arte.tv/en/live/","FR"),
 Channel("Kanal 3","Ulusal","https://www.kanal3.com.tr/canli-yayin"),
 Channel("Kanal 42","Ulusal","https://www.kanal42.com.tr/canli-yayin"),
 Channel("Kon TV","Ulusal","https://www.kontv.com.tr/canli-yayin"),
 Channel("Çay TV","Ulusal","https://www.caytvhaber.com/canli-yayin"),
 Channel("Kanal 23","Ulusal","https://www.kanal23.com/canli-yayin"),
 Channel("Kanal 26","Ulusal","https://www.kanal26.tv/canli-yayin"),
 Channel("Kanal 15","Ulusal","https://www.kanal15.com.tr/canli-yayin"),
 Channel("Kanal 32","Ulusal","https://www.kanal32.com.tr/canli-yayin"),
 Channel("BBC News","Haber","https://www.bbc.com/news/live","GB"),
 Channel("CNN","Haber","https://www.cnn.com/videos/live","US"),
 Channel("A2","Dizi","https://www.a2tv.com.tr/canli-yayin"),
 Channel("Teve2","Dizi","https://www.teve2.com.tr/canli-yayin"),
 Channel("A Para","Haber","https://www.apara.com.tr/canli-yayin"),
 Channel("Bloomberg HT","Haber","https://www.bloomberght.com/tv"),
 Channel("Medi1 TV","Haber","https://www.medi1tv.com/","MA"),
 Channel("Kanal B","Eğitim","https://www.kanalb.com.tr/canli-yayin"),
 Channel("Ekol TV","Haber","https://www.ekoltv.com.tr/canli-yayin"),
 Channel("TVNET","Haber","https://www.tvnet.com.tr/canli-yayin"),
 Channel("A Spor","Ulusal","https://www.aspor.com.tr/canli-yayin"),
 Channel("TRT Spor","Ulusal","https://www.trtspor.com.tr/canli-yayin-izle"),
 Channel("TRT Spor Yıldız","Ulusal","https://www.trtspor.com.tr/canli-yayin-izle/trt-spor-yildiz"),
 Channel("Kanal Avrupa","Ulusal","https://www.kanalavrupa.tv/canli-yayin","DE"),
 Channel("BRT 1","Ulusal","https://brtk.net/canli-yayin/","CY"),
 Channel("Al Mayadeen","Haber","https://www.almayadeen.net/live","LB"),
 Channel("i24NEWS","Haber","https://www.i24news.tv/en/live","IL"),
 Channel("SABC News","Haber","https://www.sabcnews.com/sabcnews/","ZA"),
 Channel("ABC7 New York","Haber","https://abc7ny.com/watch/live/","US"),
 Channel("ABC7 Los Angeles","Haber","https://abc7.com/watch/live/","US"),
 Channel("ABC7 Chicago","Haber","https://abc7chicago.com/watch/live/","US"),
 Channel("ABC7 San Francisco","Haber","https://abc7news.com/watch/live/","US"),
 Channel("ABC13 Houston","Haber","https://abc13.com/watch/live/","US"),
 Channel("ABC11 Raleigh","Haber","https://abc11.com/watch/live/","US"),
 Channel("ABC30 Fresno","Haber","https://abc30.com/watch/live/","US"),
 Channel("6ABC Philadelphia","Haber","https://6abc.com/watch/live/","US"),
 Channel("Fox 5 New York","Haber","https://www.fox5ny.com/live","US"),
 Channel("Fox 11 Los Angeles","Haber","https://www.foxla.com/live","US"),
 Channel("Fox 32 Chicago","Haber","https://www.fox32chicago.com/live","US"),
 Channel("Fox 4 Dallas","Haber","https://www.fox4news.com/live","US"),
 Channel("Fox 26 Houston","Haber","https://www.fox26houston.com/live","US"),
 Channel("Fox 13 Seattle","Haber","https://www.fox13seattle.com/live","US"),
 Channel("Fox 2 Detroit","Haber","https://www.fox2detroit.com/live","US"),
 Channel("Fox 9 Minneapolis","Haber","https://www.fox9.com/live","US"),
 Channel("Fox 10 Phoenix","Haber","https://www.fox10phoenix.com/live","US"),
 Channel("Fox 13 Tampa","Haber","https://www.fox13news.com/live","US"),
 Channel("Fox 35 Orlando","Haber","https://www.fox35orlando.com/live","US"),
 Channel("Fox 5 Atlanta","Haber","https://www.fox5atlanta.com/live","US"),
 Channel("Fox 29 Philadelphia","Haber","https://www.fox29.com/live","US"),
 Channel("Fox 5 Washington","Haber","https://www.fox5dc.com/live","US"),
 Channel("KTVU","Haber","https://www.ktvu.com/live","US"),
 Channel("Fox 7 Austin","Haber","https://www.fox7austin.com/live","US"),
 Channel("CBS New York","Haber","https://www.cbsnews.com/newyork/live/","US"),
 Channel("CBS Los Angeles","Haber","https://www.cbsnews.com/losangeles/live/","US"),
 Channel("CBS Chicago","Haber","https://www.cbsnews.com/chicago/live/","US"),
 Channel("CBS Boston","Haber","https://www.cbsnews.com/boston/live/","US"),
 Channel("CBS Philadelphia","Haber","https://www.cbsnews.com/philadelphia/live/","US"),
 Channel("CBS Miami","Haber","https://www.cbsnews.com/miami/live/","US"),
 Channel("CBS Texas","Haber","https://www.cbsnews.com/texas/live/","US"),
 Channel("CBS Colorado","Haber","https://www.cbsnews.com/colorado/live/","US"),
 Channel("CBS Minnesota","Haber","https://www.cbsnews.com/minnesota/live/","US"),
 Channel("CBS Pittsburgh","Haber","https://www.cbsnews.com/pittsburgh/live/","US"),
 Channel("CBS Sacramento","Haber","https://www.cbsnews.com/sacramento/live/","US"),
 Channel("CBS Bay Area","Haber","https://www.cbsnews.com/sanfrancisco/live/","US")
 )
 private val order=listOf("Ulusal","Haber","Film","Dizi","Belgesel","Eğitim")
 private lateinit var list:LinearLayout
 private lateinit var search:EditText
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 override fun onCreate(savedInstanceState:Bundle?){
 super.onCreate(savedInstanceState)
 val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(248,250,252))}
 setContentView(root)
 root.setOnApplyWindowInsetsListener{v,i->v.setPadding(dp(10),i.systemWindowInsetTop+dp(8),dp(10),i.systemWindowInsetBottom);i}
 root.addView(TextView(this).apply{text="TV";textSize=30f;setTypeface(null,android.graphics.Typeface.BOLD);setTextColor(Color.WHITE);background=GradientDrawable().apply{setColor(Color.BLACK);cornerRadius=dp(16).toFloat()};gravity=Gravity.CENTER;setPadding(0,dp(12),0,dp(12))})
 search=EditText(this).apply{hint="Kanal ara";setSingleLine(true);setPadding(dp(16),dp(12),dp(16),dp(12));background=GradientDrawable().apply{setColor(Color.WHITE);cornerRadius=dp(14).toFloat();setStroke(dp(1),Color.rgb(226,232,240))}}
 root.addView(search)
 val scroll=ScrollView(this);list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 root.addView(TextView(this).apply{text="Muhammed Yusuf OLGUN";gravity=Gravity.CENTER;textSize=12f;setTextColor(Color.rgb(160,160,160));setPadding(0,dp(8),0,dp(8))})
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?) {}})
 refresh()
 }
 private fun refresh(){
 list.removeAllViews()
 var channelNumber=0
 val groups=listOf(true to "Ulusal",true to "Haber",true to "Film",false to "Film",true to "Dizi",false to "Dizi",true to "Belgesel",true to "Eğitim",false to "Belgesel",false to "Haber",false to "Ulusal",false to "Eğitim")
 for((domestic,cat) in groups){
 val idx=order.indexOf(cat)
 val items=channels.filter{(it.country=="TR")==domestic&&it.category==cat&&it.name.contains(search.text.toString(),true)}.sortedWith(compareBy<Channel>{val rank=listOf("TRT Haber","NTV","CNN Türk","A Haber","Haber Global","Halk TV","TV100","TRT 1","ATV","Kanal D","Show TV","NOW","Star TV","TV8","Kanal 7","TRT 2","TRT Belgesel","BBC News","CNN","Al Jazeera English","DW","France 24").indexOf(it.name);if(rank<0)999 else rank}.thenBy{it.name})
 if(items.isEmpty())continue
 val color=Color.parseColor(listOf("#1D4ED8","#B91C1C","#7C3AED","#BE185D","#047857","#0369A1")[idx])
 list.addView(TextView(this).apply{text=(if(domestic)"Yerli" else "Yabancı")+" • "+cat;textSize=13f;setTypeface(null,android.graphics.Typeface.BOLD);setTextColor(color);setPadding(0,dp(12),0,dp(6))})
 for(c in items){
 channelNumber++
 val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(12),dp(8),dp(12),dp(8));setBackgroundColor(Color.WHITE);setOnClickListener{try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(c.url)).addCategory(Intent.CATEGORY_BROWSABLE))}catch(e:Exception){Toast.makeText(this@MainActivity,"Tarayıcı bulunamadı",Toast.LENGTH_LONG).show()}}}
 row.addView(TextView(this).apply{text=channelNumber.toString();textSize=14f;gravity=Gravity.CENTER;setTypeface(null,android.graphics.Typeface.BOLD);setTextColor(Color.rgb(100,116,139))},LinearLayout.LayoutParams(dp(36),-2))
 row.addView(TextView(this).apply{text=c.name;textSize=16f;setTextColor(Color.rgb(15,23,42));setSingleLine(true);ellipsize=android.text.TextUtils.TruncateAt.END;setPadding(dp(12),0,dp(8),0)},LinearLayout.LayoutParams(0,-2,1f))
 row.addView(TextView(this).apply{text="›";textSize=25f;setTextColor(Color.GRAY)})
 list.addView(row,LinearLayout.LayoutParams(-1,dp(54)))
 list.addView(View(this).apply{setBackgroundColor(Color.rgb(190,200,210))},LinearLayout.LayoutParams(-1,dp(1)))

 }
 }
 }
}

