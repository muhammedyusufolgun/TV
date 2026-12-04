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
 Channel("Euronews","Haber","https://www.euronews.com/live","FR")
 )
 private val order=listOf("Haber","Ulusal","Film","Dizi","Belgesel","Eğitim")
 private lateinit var list:LinearLayout
 private lateinit var search:EditText
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 override fun onCreate(savedInstanceState:Bundle?){
 super.onCreate(savedInstanceState)
 val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(248,250,252))}
 setContentView(root)
 root.setOnApplyWindowInsetsListener{v,i->v.setPadding(dp(10),i.systemWindowInsetTop+dp(8),dp(10),i.systemWindowInsetBottom);i}
 root.addView(TextView(this).apply{text="TV";textSize=30f;setTypeface(null,android.graphics.Typeface.BOLD);setTextColor(Color.rgb(15,23,42))})
 search=EditText(this).apply{hint="Kanal ara";setSingleLine(true);setPadding(dp(16),dp(12),dp(16),dp(12));background=GradientDrawable().apply{setColor(Color.WHITE);cornerRadius=dp(14).toFloat();setStroke(dp(1),Color.rgb(226,232,240))}}
 root.addView(search)
 val scroll=ScrollView(this);list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};scroll.addView(list);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refresh()};override fun afterTextChanged(s:Editable?) {}})
 refresh()
 }
 private fun refresh(){
 list.removeAllViews()
 for(domestic in listOf(true,false))for((idx,cat) in order.withIndex()){
 val items=channels.filter{(it.country=="TR")==domestic&&it.category==cat&&it.name.contains(search.text.toString(),true)}.sortedBy{it.name.lowercase(java.util.Locale.forLanguageTag("tr"))}
 if(items.isEmpty())continue
 val color=Color.parseColor(listOf("#B91C1C","#1D4ED8","#7C3AED","#BE185D","#047857","#0369A1")[idx])
 list.addView(TextView(this).apply{text=(if(domestic)"Yerli" else "Yabancı")+" • "+cat;textSize=13f;setTypeface(null,android.graphics.Typeface.BOLD);setTextColor(color);setPadding(0,dp(12),0,dp(6))})
 for(c in items){
 val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(12),dp(8),dp(12),dp(8));setBackgroundColor(Color.WHITE);setOnClickListener{try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(c.url)).addCategory(Intent.CATEGORY_BROWSABLE))}catch(e:Exception){Toast.makeText(this@MainActivity,"Tarayıcı bulunamadı",Toast.LENGTH_LONG).show()}}}
 row.addView(TextView(this).apply{text=c.name;textSize=16f;setTextColor(Color.rgb(15,23,42));setSingleLine(true);ellipsize=android.text.TextUtils.TruncateAt.END;setPadding(dp(12),0,dp(8),0)},LinearLayout.LayoutParams(0,-2,1f))
 row.addView(TextView(this).apply{text="›";textSize=25f;setTextColor(Color.GRAY)})
 list.addView(row,LinearLayout.LayoutParams(-1,dp(54)))
 list.addView(View(this).apply{setBackgroundColor(Color.rgb(226,232,240))},LinearLayout.LayoutParams(-1,dp(1)))

 }
 }
 }
}

