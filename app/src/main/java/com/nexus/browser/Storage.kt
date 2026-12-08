package com.nexus.browser
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
data class Bookmark(val title:String, val url:String, val time:Long=System.currentTimeMillis())
data class HistoryItem(val title:String, val url:String, val time:Long=System.currentTimeMillis())
object Storage {
 private val gson=Gson()
 fun getBookmarks(c:Context): MutableList<Bookmark> { val s=c.getSharedPreferences("nexus",Context.MODE_PRIVATE).getString("bookmarks","[]")!!; return gson.fromJson(s, object:TypeToken<MutableList<Bookmark>>(){}.type) ?: mutableListOf() }
 fun saveBookmarks(c:Context, l:List<Bookmark>){ c.getSharedPreferences("nexus",Context.MODE_PRIVATE).edit().putString("bookmarks", gson.toJson(l)).apply() }
 fun getHistory(c:Context): MutableList<HistoryItem> { val s=c.getSharedPreferences("nexus",Context.MODE_PRIVATE).getString("history","[]")!!; return gson.fromJson(s, object:TypeToken<MutableList<HistoryItem>>(){}.type) ?: mutableListOf() }
 fun addHistory(c:Context, item:HistoryItem){ if(item.url.startsWith("about:")) return; val l=getHistory(c); l.removeAll{it.url==item.url}; l.add(0,item); if(l.size>500) l.subList(500,l.size).clear(); c.getSharedPreferences("nexus",Context.MODE_PRIVATE).edit().putString("history", gson.toJson(l)).apply() }
 fun clearHistory(c:Context){ c.getSharedPreferences("nexus",Context.MODE_PRIVATE).edit().remove("history").apply() }
}
