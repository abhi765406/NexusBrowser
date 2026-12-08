package com.nexus.browser
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.*
import android.graphics.Bitmap
import android.net.Uri
import android.os.*
import android.view.*
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import java.net.URL
class MainActivity : AppCompatActivity() {
 private lateinit var webView: WebView
 private lateinit var urlBar: EditText
 private lateinit var progress: ProgressBar
 private lateinit var swipe: SwipeRefreshLayout
 private lateinit var prefs: SharedPreferences
 private var isIncognito = false
 private var desktopMode = false
 private val tabs = mutableListOf<String>()
 private var currentTab = 0
 private val homeHtml = "<html><head><meta name='viewport' content='width=device-width'><style>body{font-family:sans-serif;background:#0f172a;color:white;text-align:center;padding:40px}input{width:90%;padding:14px;border-radius:25px;border:none;font-size:16px}.grid{display:grid;grid-template-columns:1fr 1fr 1fr;gap:14px;margin-top:30px}.card{background:#1e293b;padding:18px;border-radius:16px}a{color:white;text-decoration:none}</style></head><body><h1>Nexus Browser</h1><p>Fast - Private - Free Premium Browser</p><input placeholder='Search or type URL' onkeydown='if(event.key==\"Enter\") location.href=\"https://duckduckgo.com/?q=\"+encodeURIComponent(this.value)'><div class='grid'><div class='card'><a href='https://youtube.com'>YouTube</a></div><div class='card'><a href='https://google.com'>Google</a></div><div class='card'><a href='https://wikipedia.org'>Wikipedia</a></div><div class='card'><a href='https://github.com'>GitHub</a></div><div class='card'><a href='https://news.google.com'>News</a></div><div class='card'><a href='https://openai.com'>AI</a></div></div><p>Ad-block ON - Tracker protection ON - No account needed</p></body></html>"
 @SuppressLint("SetJavaScriptEnabled")
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  prefs = getSharedPreferences("nexus", MODE_PRIVATE)
  setContentView(R.layout.activity_main)
  webView = findViewById(R.id.webView); urlBar = findViewById(R.id.urlBar); progress = findViewById(R.id.progress); swipe = findViewById(R.id.swipe)
  setupWebView()
  findViewById<ImageButton>(R.id.btnBack).setOnClickListener { if(webView.canGoBack()) webView.goBack() }
  findViewById<ImageButton>(R.id.btnForward).setOnClickListener { if(webView.canGoForward()) webView.goForward() }
  findViewById<ImageButton>(R.id.btnHome).setOnClickListener { loadHome() }
  findViewById<ImageButton>(R.id.btnTabs).setOnClickListener { showTabs() }
  findViewById<ImageButton>(R.id.btnMenu).setOnClickListener { showMenu() }
  findViewById<ImageButton>(R.id.btnReload).setOnClickListener { webView.reload() }
  swipe.setOnRefreshListener { webView.reload(); swipe.isRefreshing=false }
  urlBar.setOnEditorActionListener { _,_,_ -> loadUrlSmart(urlBar.text.toString()); true }
  tabs.add("home"); loadHome()
  intent?.data?.toString()?.let { if(it.startsWith("http")) webView.loadUrl(it) }
 }
 @SuppressLint("SetJavaScriptEnabled")
 private fun setupWebView(){
  val s = webView.settings; s.javaScriptEnabled=true; s.domStorageEnabled=true; s.databaseEnabled=true; s.mediaPlaybackRequiresUserGesture=false; s.loadWithOverviewMode=true; s.useWideViewPort=true; s.builtInZoomControls=true; s.displayZoomControls=false; s.mixedContentMode=WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
  CookieManager.getInstance().setAcceptCookie(true)
  webView.webViewClient = object: WebViewClient(){
   override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? { val u=request?.url?.toString() ?: ""; if(AdBlocker.isEnabled(prefs) && AdBlocker.shouldBlock(u)) return WebResourceResponse("text/plain","utf-8", null); return super.shouldInterceptRequest(view, request) }
   override fun onPageStarted(v: WebView?, url: String?, fav: Bitmap?) { progress.visibility=View.VISIBLE; urlBar.setText(url ?: "") }
   override fun onPageFinished(v: WebView?, url: String?) { progress.visibility=View.GONE; if(url!=null && !isIncognito) Storage.addHistory(this@MainActivity, HistoryItem(v?.title?:"", url)) }
  }
  webView.webChromeClient = object: WebChromeClient(){ override fun onProgressChanged(v: WebView?, p:Int){ progress.progress=p; if(p==100) progress.visibility=View.GONE } }
  webView.setDownloadListener { url,ua,cd,mime,_ -> try{ val req=DownloadManager.Request(Uri.parse(url)); req.setMimeType(mime); req.addRequestHeader("User-Agent",ua); req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED); req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url,cd,mime)); (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(req); Toast.makeText(this,"Downloading...",Toast.LENGTH_SHORT).show() }catch(e:Exception){ Toast.makeText(this,"Download failed",Toast.LENGTH_SHORT).show() } }
 }
 private fun loadHome(){ webView.loadDataWithBaseURL("https://nexus.home", homeHtml, "text/html","UTF-8",null); urlBar.setText("") }
 private fun loadUrlSmart(input:String){ var q=input.trim(); if(q.isEmpty()) return; val url=when{ q.startsWith("http")->q; q.contains(".") && !q.contains(" ")->"https://"+q; else->{ val e=prefs.getString("engine","DuckDuckGo"); when(e){ "Google"->"https://www.google.com/search?q="+Uri.encode(q); "Bing"->"https://www.bing.com/search?q="+Uri.encode(q); else->"https://duckduckgo.com/?q="+Uri.encode(q) } } }; webView.loadUrl(url) }
 private fun showTabs(){ val items=tabs.mapIndexed{i,t->"Tab "+(i+1)+": "+t.take(40)}.toMutableList(); items.add("+ New Tab"); items.add("+ New Incognito Tab"); AlertDialog.Builder(this).setTitle("Tabs ("+tabs.size+")").setItems(items.toTypedArray()){_,which-> when{ which==items.size-2->{tabs.add("home"); currentTab=tabs.size-1; isIncognito=false; loadHome()}; which==items.size-1->{tabs.add("home"); currentTab=tabs.size-1; isIncognito=true; Toast.makeText(this,"Incognito: history not saved",Toast.LENGTH_SHORT).show(); loadHome()}; else->{currentTab=which; val u=tabs[which]; if(u=="home") loadHome() else webView.loadUrl(u)} } }.show() }
 private fun showMenu(){ val opts=arrayOf("Bookmark this page","Bookmarks","History","Find in page","Toggle Desktop site","Reader mode","Share","Print / PDF","Clear data","Search Engine","About Nexus"); AlertDialog.Builder(this).setTitle("Nexus Menu").setItems(opts){_,which-> when(which){ 0->{ val b=Storage.getBookmarks(this); b.add(0,Bookmark(webView.title?:"", webView.url?:"")); Storage.saveBookmarks(this,b); Toast.makeText(this,"Bookmarked!",Toast.LENGTH_SHORT).show() }; 1->{ val b=Storage.getBookmarks(this); AlertDialog.Builder(this).setTitle("Bookmarks").setItems(b.map{it.title+" - "+it.url}.toTypedArray()){_,i-> webView.loadUrl(b[i].url)}.show() }; 2->{ val h=Storage.getHistory(this); AlertDialog.Builder(this).setTitle("History").setItems(h.map{it.title+" - "+it.url}.toTypedArray()){_,i-> webView.loadUrl(h[i].url)}.setPositiveButton("Clear All"){_,_-> Storage.clearHistory(this)}.show() }; 3->{ val e=EditText(this); AlertDialog.Builder(this).setTitle("Find in page").setView(e).setPositiveButton("Find"){_,_-> webView.findAllAsync(e.text.toString())}.show() }; 4->{ desktopMode=!desktopMode; webView.settings.userAgentString=if(desktopMode) "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36" else WebSettings.getDefaultUserAgent(this); webView.reload() }; 5->{ webView.evaluateJavascript("document.body.style.fontSize='20px'; document.body.style.lineHeight='1.8'; document.body.style.background='#fff'; document.body.style.color='#111';",null); Toast.makeText(this,"Reader mode applied",Toast.LENGTH_SHORT).show() }; 6->{ val i=Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, webView.url?:""); startActivity(Intent.createChooser(i,"Share via")) }; 7->{ val pm=getSystemService(PRINT_SERVICE) as android.print.PrintManager; pm.print("Nexus - "+webView.title, webView.createPrintDocumentAdapter("Nexus"), null) }; 8->{ WebStorage.getInstance().deleteAllData(); CookieManager.getInstance().removeAllCookies(null); webView.clearCache(true); Storage.clearHistory(this); Toast.makeText(this,"All data cleared",Toast.LENGTH_SHORT).show() }; 9->{ AlertDialog.Builder(this).setTitle("Search Engine").setItems(arrayOf("DuckDuckGo","Google","Bing")){_,i-> prefs.edit().putString("engine", arrayOf("DuckDuckGo","Google","Bing")[i]).apply()}.show() }; 10->{ AlertDialog.Builder(this).setTitle("Nexus Browser v1.0").setMessage("Free premium browser. Tabs, Incognito, Ad-block, Downloads, Bookmarks, History, Desktop mode, Reader mode, Privacy first.").setPositiveButton("OK",null).show() } } }.show() }
 override fun onBackPressed(){ if(webView.canGoBack()) webView.goBack() else super.onBackPressed() }
}