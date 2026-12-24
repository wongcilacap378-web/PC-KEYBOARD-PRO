package id.pctouch.keyboard;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

/** System-wide gesture and cursor service used by the PC TOUCH touchpad. */
public class PcTouchAccessibilityService extends AccessibilityService {
    public static volatile PcTouchAccessibilityService active;
    private WindowManager wm;
    private TextView cursor;
    private WindowManager.LayoutParams cursorParams;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int screenW, screenH, x=180, y=300;
    private boolean dragMode=false;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        active=this;
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        android.util.DisplayMetrics dm=new android.util.DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm); screenW=dm.widthPixels; screenH=dm.heightPixels;
        cursor=new TextView(this); cursor.setText("●"); cursor.setTextSize(25); cursor.setTextColor(Color.rgb(255,165,40));
        cursor.setShadowLayer(4,1,1,Color.BLACK); cursor.setGravity(Gravity.CENTER);
        cursorParams=new WindowManager.LayoutParams(40,40,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        cursorParams.gravity=Gravity.TOP|Gravity.LEFT; cursorParams.x=x; cursorParams.y=y;
        try { wm.addView(cursor,cursorParams); } catch(Exception ignored) {}
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() {
        active=null;
        if(wm!=null && cursor!=null) try { wm.removeView(cursor); } catch(Exception ignored) {}
        super.onDestroy();
    }
    public void setDragMode(boolean enabled){dragMode=enabled;}
    public void moveBy(float dx,float dy) {
        if(cursor==null)return;
        x=Math.max(0,Math.min(screenW-30,x+Math.round(dx)));
        y=Math.max(0,Math.min(screenH-50,y+Math.round(dy)));
        cursorParams.x=x; cursorParams.y=y;
        try { wm.updateViewLayout(cursor,cursorParams); } catch(Exception ignored) {}
    }
    public void click(boolean right) {
        int tx=Math.max(1,Math.min(screenW-1,x+18)), ty=Math.max(1,Math.min(screenH-1,y+18));
        Path path=new Path(); path.moveTo(tx,ty);
        GestureDescription.StrokeDescription stroke=new GestureDescription.StrokeDescription(path,0, right?90:55);
        dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(),null,null);
    }
    public void swipe(float dx,float dy,long duration) {
        int sx=Math.max(1,Math.min(screenW-1,x+18)), sy=Math.max(1,Math.min(screenH-1,y+18));
        int ex=Math.max(1,Math.min(screenW-1,sx+Math.round(dx))), ey=Math.max(1,Math.min(screenH-1,sy+Math.round(dy)));
        Path p=new Path(); p.moveTo(sx,sy); p.lineTo(ex,ey);
        dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,Math.max(80,duration))).build(),null,null);
        moveBy(dx,dy);
    }
    public boolean isDragMode(){return dragMode;}
}