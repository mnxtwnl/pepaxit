package com.pepaxit.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingPanelService extends Service {
    private WindowManager wm;
    private View bubble;
    private View quickPanel;
    private WindowManager.LayoutParams bubbleParams;
    private WindowManager.LayoutParams panelParams;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        createBubble();
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(100);
        d.setStroke(3, stroke); return d;
    }

    private TextView item(String label, Runnable action) {
        TextView t = new TextView(this);
        t.setText(label); t.setTextColor(Color.WHITE); t.setTextSize(14);
        t.setPadding(18, 13, 18, 13); t.setOnClickListener(v -> action.run());
        return t;
    }

    private void createBubble() {
        TextView b = new TextView(this);
        b.setText("🐷"); b.setTextSize(23); b.setGravity(Gravity.CENTER);
        b.setBackground(shape(Color.rgb(25,55,30), Color.rgb(57,255,20)));
        bubbleParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.END;
        bubbleParams.x = 18; bubbleParams.y = 240;
        b.setPadding(16, 12, 16, 12);
        b.setOnClickListener(v -> togglePanel());
        b.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY; float downX, downY; boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = bubbleParams.x; startY = bubbleParams.y;
                    downX = e.getRawX(); downY = e.getRawY(); moved = false; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    int dx = (int)(downX - e.getRawX()), dy = (int)(e.getRawY() - downY);
                    if (Math.abs(dx) > 8 || Math.abs(dy) > 8) moved = true;
                    bubbleParams.x = Math.max(0, startX + dx);
                    bubbleParams.y = Math.max(0, startY + dy);
                    wm.updateViewLayout(bubble, bubbleParams); return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    if (!moved) togglePanel(); return true;
                }
                return true;
            }
        });
        bubble = b;
        wm.addView(bubble, bubbleParams);
    }

    private void togglePanel() {
        if (quickPanel != null) { removePanel(); return; }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(12, 10, 12, 10);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(12,18,13)); bg.setCornerRadius(24);
        bg.setStroke(3, Color.rgb(57,255,20)); box.setBackground(bg);
        TextView title = item("🐷 PEPA XIT  •  PANEL", () -> openApp());
        title.setTextColor(Color.rgb(255,126,180)); box.addView(title);
        box.addView(item("ABRIR APLICACIÓN", () -> openApp()));
        box.addView(item("CERRAR PANEL", this::removePanel));
        box.addView(item("QUITAR BOTÓN FLOTANTE", () -> stopSelf()));
        quickPanel = box;
        panelParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.END;
        panelParams.x = 16; panelParams.y = 310;
        wm.addView(quickPanel, panelParams);
    }

    private void openApp() {
        removePanel();
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    private void removePanel() {
        if (quickPanel != null) {
            try { wm.removeView(quickPanel); } catch (Exception ignored) {}
            quickPanel = null;
        }
    }

    @Override public void onDestroy() {
        removePanel();
        if (bubble != null) {
            try { wm.removeView(bubble); } catch (Exception ignored) {}
            bubble = null;
        }
        super.onDestroy();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_NOT_STICKY; }
    @Override public IBinder onBind(Intent intent) { return null; }
}
