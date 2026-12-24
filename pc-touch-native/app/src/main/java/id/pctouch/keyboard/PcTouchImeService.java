package id.pctouch.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.inputmethod.InputConnection;
import java.util.ArrayList;
import java.util.List;

public class PcTouchImeService extends InputMethodService {
    private LinearLayout root, keys;
    private String page = "ABC";
    private boolean shifted = false, caps = false, ctrl = false, alt = false, fn = false;
    private int bg = 0xff101820, keyBg = 0xff263746, accent = 0xffffa43a;
    private int keyHeight() { return getResources().getDisplayMetrics().heightPixels < getResources().getDisplayMetrics().widthPixels ? 54 : 48; }

    @Override public View onCreateInputView() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(5,5,5,6); root.setBackgroundColor(bg);
        LinearLayout bar = row();
        addBar(bar, "ABC", () -> showPage("ABC"));
        addBar(bar, "123", () -> showPage("123"));
        addBar(bar, "#+=", () -> showPage("SYM"));
        addBar(bar, "MOUSE", () -> showPage("MOUSE"));
        addBar(bar, "⚙", () -> showPage("PC"));
        root.addView(bar, new LinearLayout.LayoutParams(-1, 42));
        keys = new LinearLayout(this); keys.setOrientation(LinearLayout.VERTICAL);
        root.addView(keys, new LinearLayout.LayoutParams(-1, 0, 1));
        showPage(page);
        return root;
    }
    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER); return r;
    }
    private void addBar(LinearLayout r, String label, Runnable action) {
        Button b = key(label, 13, accent, Color.BLACK); b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1); p.setMargins(2,1,2,1); r.addView(b,p);
    }
    private Button key(String label, int size, int color, int textColor) {
        Button b = new Button(this); b.setText(label); b.setTextSize(size); b.setTextColor(textColor);
        b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setPadding(1,0,1,0);
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(10); d.setStroke(1,0xff405364); b.setBackground(d);
        return b;
    }
    private void addRow(String[] labels, float[] weights, int height) {
        LinearLayout r = row();
        for (int i=0;i<labels.length;i++) {
            final String label=labels[i];
            Button b=key(label, label.length()>3?12:17, keyBg, Color.WHITE);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,height,weights[i]); p.setMargins(2,3,2,3);
            r.addView(b,p); b.setOnClickListener(v -> press(label));
        }
        keys.addView(r,new LinearLayout.LayoutParams(-1,height+6));
    }
    private void addTextRow(String chars) {
        String[] a=chars.split(" "); float[] w=new float[a.length]; for(int i=0;i<w.length;i++)w[i]=1;
        addRow(a,w,keyHeight());
    }
    private void showPage(String p) {
        page=p; keys.removeAllViews();
        if ("ABC".equals(p)) {
            addRow(new String[]{"q","w","e","r","t","y","u","i","o","p"}, new float[]{1,1,1,1,1,1,1,1,1,1},keyHeight());
            addRow(new String[]{"a","s","d","f","g","h","j","k","l"}, new float[]{1,1,1,1,1,1,1,1,1},keyHeight());
            addRow(new String[]{"⇧","z","x","c","v","b","n","m","⌫"}, new float[]{1.4f,1,1,1,1,1,1,1,1.4f},keyHeight());
            addRow(new String[]{"Ctrl","Alt","?123",",","SPACE",".","↵"},new float[]{1.2f,1.1f,1.4f,0.8f,3.4f,0.8f,1.2f},keyHeight()+4);
            addRow(new String[]{"Esc","Tab","←","↓","↑","→","F1","F2","F3","F4"},new float[]{1,1,1,1,1,1,1,1,1,1},keyHeight()-5);
            addRow(new String[]{"F5","F6","F7","F8","F9","F10","F11","F12","Home","End"},new float[]{1,1,1,1,1,1,1,1,1,1},keyHeight()-5);
        } else if ("123".equals(p)) {
            addTextRow("1 2 3 4 5 6 7 8 9 0");
            addTextRow("@ # $ % & - + ( ) /");
            addRow(new String[]{"= < > [ ] { } \\ |"},new float[]{1},keyHeight());
            addRow(new String[]{"⇧","⌫","ABC","SPACE","↵"},new float[]{1.2f,1.2f,1.4f,3.5f,1.2f},keyHeight()+4);
        } else if ("SYM".equals(p)) {
            addTextRow("~ ` ! @ # $ % ^ & *");
            addTextRow("( ) - _ + = [ ] { }");
            addTextRow("\\ | ; : ' \" , . ? /");
            addRow(new String[]{"ABC","123","⌫","SPACE","↵"},new float[]{1.2f,1.2f,1.2f,3.5f,1.2f},keyHeight()+4);
        } else if ("PC".equals(p)) {
            addRow(new String[]{"Ctrl","Alt","Shift","Fn","Esc"},new float[]{1.2f,1.2f,1.4f,1,1},keyHeight()+5);
            addRow(new String[]{"F1","F2","F3","F4","F5","F6"},new float[]{1,1,1,1,1,1},keyHeight()+5);
            addRow(new String[]{"F7","F8","F9","F10","F11","F12"},new float[]{1,1,1,1,1,1},keyHeight()+5);
            addRow(new String[]{"Insert","Home","PgUp","Delete","End","PgDn"},new float[]{1,1,1,1,1,1},keyHeight()+5);
            addRow(new String[]{"←","↓","↑","→","ABC","123"},new float[]{1,1,1,1,1,1},keyHeight()+5);
        } else if ("MOUSE".equals(p)) {
            TextView hint=new TextView(this); hint.setText("MODE MOUSE\nPanel touchpad akan dihubungkan ke layanan aksesibilitas Android pada tahap berikutnya. Keyboard tetap bisa dipakai lewat tab ABC.");
            hint.setTextColor(Color.WHITE); hint.setTextSize(16); hint.setGravity(Gravity.CENTER); keys.addView(hint,new LinearLayout.LayoutParams(-1,-1));
            addRow(new String[]{"ABC","123","PC"},new float[]{1,1,1},keyHeight());
        }
    }
    private void press(String k) {
        if (k.equals("ABC")||k.equals("123")) {showPage(k);return;}
        if (k.equals("?123")) {showPage("123");return;}
        if (k.equals("⇧")) {shifted=!shifted;return;}
        if (k.equals("Ctrl")) {ctrl=!ctrl;return;}
        if (k.equals("Alt")) {alt=!alt;return;}
        if (k.equals("Fn")) {fn=!fn;return;}
        InputConnection ic=getCurrentInputConnection(); if(ic==null)return;
        if(k.equals("SPACE")){ic.commitText(" ",1);return;}
        if(k.equals("⌫")){ic.deleteSurroundingText(1,0);return;}
        if(k.equals("↵")){ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_ENTER));ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_ENTER));return;}
        if(k.equals("Tab")||k.equals("Esc")||k.equals("←")||k.equals("→")||k.equals("↑")||k.equals("↓")||k.startsWith("F")&&k.length()>1||k.equals("Home")||k.equals("End")||k.equals("Delete")||k.equals("Insert")||k.equals("PgUp")||k.equals("PgDn")){
            int code=keyCode(k); int meta=(shifted?KeyEvent.META_SHIFT_ON:0)|(ctrl?KeyEvent.META_CTRL_ON:0)|(alt?KeyEvent.META_ALT_ON:0);
            ic.sendKeyEvent(new KeyEvent(0,0,KeyEvent.ACTION_DOWN,code,0,meta)); ic.sendKeyEvent(new KeyEvent(0,0,KeyEvent.ACTION_UP,code,0,meta)); shifted=false;return;
        }
        String out=(shifted||caps)?k.toUpperCase():k.toLowerCase(); ic.commitText(out,1); shifted=false;
    }
    private int keyCode(String k) {
        switch(k){case "Esc":return 111;case "Tab":return 61;case "←":return 21;case "→":return 22;case "↑":return 19;case "↓":return 20;case "Home":return 122;case "End":return 123;case "Delete":return 112;case "Insert":return 124;case "PgUp":return 92;case "PgDn":return 93;default: if(k.matches("F[1-9]|F1[0-2]"))return 131+Integer.parseInt(k.substring(1));return 0;}
    }
}
