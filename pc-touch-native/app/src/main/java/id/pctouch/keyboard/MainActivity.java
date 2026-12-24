package id.pctouch.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.content.ComponentName;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 36, 24, 24);
        root.setBackgroundColor(0xff101820);
        TextView title = new TextView(this);
        title.setText("PC TOUCH");
        title.setTextColor(0xffffffff);
        title.setTextSize(30);
        title.setPadding(0,0,0,16);
        root.addView(title);
        TextView info = new TextView(this);
        info.setText("Keyboard dan touchpad PC layar sentuh. Aktifkan keyboard, lalu aktifkan PC TOUCH Mouse di menu Aksesibilitas agar kursor dan klik bekerja di aplikasi lain.");
        info.setTextColor(0xffdce6ee);
        info.setTextSize(16);
        info.setPadding(0,0,0,24);
        root.addView(info);
        Button enable = button("1. Aktifkan PC TOUCH");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable);
        Button choose = button("2. Pilih PC TOUCH");
        choose.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        root.addView(choose);
        Button mouse = button("3. Aktifkan PC TOUCH Mouse");
        mouse.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(mouse);
        TextView note = new TextView(this);
        note.setText("Setelah dipilih, buka WhatsApp atau aplikasi lain dan keyboard PC TOUCH akan muncul saat kolom teks disentuh.");
        note.setTextColor(0xffaebdca);
        note.setTextSize(14);
        note.setPadding(0,24,0,0);
        root.addView(note);
        setContentView(root);
    }
    private Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setTextSize(16); b.setAllCaps(false); return b;
    }
}
