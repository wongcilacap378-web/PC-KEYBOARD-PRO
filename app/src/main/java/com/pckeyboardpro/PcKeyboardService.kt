package com.pckeyboardpro

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.graphics.Color
import android.graphics.Typeface
import android.view.inputmethod.EditorInfo

class PcKeyboardService : InputMethodService() {
 private var shiftOn=false; private var ctrlOn=false; private var altOn=false; private var capsOn=false
 private val buttons=mutableMapOf<String,Button>()
 override fun onCreateInputView(): View {
  buttons.clear()
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(3,4,3,4); setBackgroundColor(Color.rgb(28,31,38)) }
  val pages=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  val qwerty=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  val tools=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; visibility=View.GONE }
  fun makeButton(label:String, weight:Float=1f, height:Int=48, target:LinearLayout) {
   val b=Button(this).apply { text=label; textSize=if(label.length>5) 10f else 13f; isAllCaps=false; setPadding(1,0,1,0); minWidth=0; minimumWidth=0; minHeight=0; minimumHeight=0; setTextColor(Color.WHITE); setBackgroundColor(if(label in listOf("Shift","Ctrl","Alt","Caps")) Color.rgb(62,91,130) else Color.rgb(63,68,78)); typeface=Typeface.DEFAULT_BOLD }
   val lp=LinearLayout.LayoutParams(0,dp(height),weight); lp.setMargins(2,2,2,2); target.addView(b,lp); buttons[label]=b; b.setOnClickListener { handleKey(label) }
  }
  fun row(target:LinearLayout, vararg keys:String) {
   val line=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
   target.addView(line)
   keys.forEach { key -> val weight=when(key){"Space"->5f;"Backspace","Enter","Shift","Caps","Tab"->1.7f;else->1f}; makeButton(key,weight,50,line) }
  }
  val switch=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  fun tab(label:String, showQ:Boolean) {
   val b=Button(this).apply { text=label; textSize=13f; isAllCaps=false; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(62,91,130)) }
   val lp=LinearLayout.LayoutParams(0,dp(38),1f); lp.setMargins(2,2,2,4); switch.addView(b,lp)
   b.setOnClickListener { qwerty.visibility=if(showQ)View.VISIBLE else View.GONE; tools.visibility=if(showQ)View.GONE else View.VISIBLE }
  }
  tab("QWERTY",true); tab("TOMBOL PC",false); root.addView(switch); root.addView(pages); pages.addView(qwerty); pages.addView(tools)
  row(qwerty,"1","2","3","4","5","6","7","8","9","0")
  row(qwerty,"q","w","e","r","t","y","u","i","o","p")
  row(qwerty,"a","s","d","f","g","h","j","k","l")
  row(qwerty,"Shift","z","x","c","v","b","n","m","Backspace")
  row(qwerty,"Caps","Tab",",",".","Enter")
  row(qwerty,"Ctrl","Alt","Space","Alt","←","↑","↓","→")
  row(tools,"Esc","F1","F2","F3","F4","F5","F6")
  row(tools,"F7","F8","F9","F10","F11","F12")
  row(tools,"`","-","=","[","]","\\",";","'","/ ")
  row(tools,"Home","End","Ins","Del","PgUp","PgDn")
  row(tools,"PrtSc","ScrLk","Pause","Num")
  row(tools,"7","8","9","4","5","6","1","2","3","0",".")
  return root
 }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun handleKey(k:String) {
  val ic=currentInputConnection ?: return
  when(k) {
   "Shift"->{shiftOn=!shiftOn; update("Shift",shiftOn);return}
   "Ctrl"->{ctrlOn=!ctrlOn;update("Ctrl",ctrlOn);return}
   "Alt"->{altOn=!altOn;update("Alt",altOn);return}
   "Caps"->{capsOn=!capsOn;update("Caps",capsOn);return}
   "Space"->{ic.commitText(" ",1);consume();return}
   "Backspace"->send(KeyEvent.KEYCODE_DEL)
   "Enter"->{val a=currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)?:EditorInfo.IME_ACTION_NONE;if(a!=EditorInfo.IME_ACTION_NONE&&a!=EditorInfo.IME_ACTION_UNSPECIFIED)ic.performEditorAction(a) else send(KeyEvent.KEYCODE_ENTER)}
   "Tab"->send(KeyEvent.KEYCODE_TAB); "Esc"->send(KeyEvent.KEYCODE_ESCAPE)
   "←"->send(KeyEvent.KEYCODE_DPAD_LEFT); "→"->send(KeyEvent.KEYCODE_DPAD_RIGHT); "↑"->send(KeyEvent.KEYCODE_DPAD_UP); "↓"->send(KeyEvent.KEYCODE_DPAD_DOWN)
   "Home"->moveToLineStart(); "End"->moveToLineEnd(); "Ins"->send(KeyEvent.KEYCODE_INSERT); "Del"->deleteForward()
   "PgUp"->send(KeyEvent.KEYCODE_PAGE_UP); "PgDn"->send(KeyEvent.KEYCODE_PAGE_DOWN)
   "F1"->send(KeyEvent.KEYCODE_F1); "F2"->send(KeyEvent.KEYCODE_F2); "F3"->send(KeyEvent.KEYCODE_F3); "F4"->send(KeyEvent.KEYCODE_F4)
   "F5"->send(KeyEvent.KEYCODE_F5); "F6"->send(KeyEvent.KEYCODE_F6); "F7"->send(KeyEvent.KEYCODE_F7); "F8"->send(KeyEvent.KEYCODE_F8)
   "F9"->send(KeyEvent.KEYCODE_F9); "F10"->send(KeyEvent.KEYCODE_F10); "F11"->send(KeyEvent.KEYCODE_F11); "F12"->send(KeyEvent.KEYCODE_F12)
   "PrtSc"->send(KeyEvent.KEYCODE_SYSRQ); "ScrLk"->send(KeyEvent.KEYCODE_SCROLL_LOCK); "Pause"->send(KeyEvent.KEYCODE_BREAK)
   else->{val t=when { k.length==1&&k[0].isLetter()->if(shiftOn.xor(capsOn))k.uppercase() else k.lowercase(); shiftOn->shifted(k);else->k }; if(ctrlOn||altOn){val code=keyCode(k);if(code!=0)send(code) else ic.commitText(t,1)}else ic.commitText(t,1);consume()}
  }
 }
 private fun shifted(s:String)=mapOf("1" to "!","2" to "@","3" to "#","4" to "$","5" to "%","6" to "^","7" to "&","8" to "*","9" to "(","0" to ")","-" to "_","=" to "+","[" to "{","]" to "}","\\" to "|",";" to ":","'" to "\"","," to "<","." to ">","/" to "?").getOrDefault(s,s.uppercase())
 private fun keyCode(s:String):Int {if(s.length!=1)return 0;val c=s.uppercase()[0];return when(c){in 'A'..'Z'->KeyEvent.KEYCODE_A+(c-'A');in '0'..'9'->KeyEvent.KEYCODE_0+(c-'0');else->0}}
 private fun send(code:Int){val meta=(if(shiftOn)KeyEvent.META_SHIFT_ON else 0) or (if(ctrlOn)KeyEvent.META_CTRL_ON else 0) or (if(altOn)KeyEvent.META_ALT_ON else 0);val ic=currentInputConnection?:return;val n=android.os.SystemClock.uptimeMillis();ic.sendKeyEvent(KeyEvent(n,n,KeyEvent.ACTION_DOWN,code,0,meta));ic.sendKeyEvent(KeyEvent(n,n,KeyEvent.ACTION_UP,code,0,meta));consume()}
 private fun deleteForward(){
  val ic=currentInputConnection?:return
  val selected=ic.getSelectedText(0)
  if(!selected.isNullOrEmpty()) ic.commitText("",1)
  else ic.deleteSurroundingText(0,1)
  consume()
 }
 private fun moveToLineStart(){
  val ic=currentInputConnection?:return
  val before=ic.getTextBeforeCursor(10000,0)?.toString()?:return
  val count=before.length-(before.lastIndexOf('\n')+1)
  repeat(count){sendRaw(KeyEvent.KEYCODE_DPAD_LEFT)}
  consume()
 }
 private fun moveToLineEnd(){
  val ic=currentInputConnection?:return
  val after=ic.getTextAfterCursor(10000,0)?.toString()?:return
  val newline=after.indexOf('\n')
  val count=if(newline<0)after.length else newline
  repeat(count){sendRaw(KeyEvent.KEYCODE_DPAD_RIGHT)}
  consume()
 }
 private fun sendRaw(code:Int){
  val ic=currentInputConnection?:return
  val n=android.os.SystemClock.uptimeMillis()
  ic.sendKeyEvent(KeyEvent(n,n,KeyEvent.ACTION_DOWN,code,0,0))
  ic.sendKeyEvent(KeyEvent(n,n,KeyEvent.ACTION_UP,code,0,0))
 }
 private fun consume(){shiftOn=false;ctrlOn=false;altOn=false;listOf("Shift","Ctrl","Alt").forEach{update(it,false)}}
 private fun update(k:String,v:Boolean){buttons[k]?.alpha=if(v)0.55f else 1f}
}