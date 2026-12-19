package com.pepaxit.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    static final int BG = Color.rgb(9, 13, 10);
    static final int PANEL = Color.rgb(19, 28, 21);
    static final int GREEN = Color.rgb(57, 255, 20);
    static final int PINK = Color.rgb(255, 126, 180);
    static final int WHITE = Color.rgb(245, 245, 245);
    private SharedPreferences prefs;
    private LinearLayout content;
    private TextView status;
    private boolean streamer;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("pepaxit", MODE_PRIVATE);
        streamer = prefs.getBoolean("streamer", false);
        if (streamer) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showHome();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, 1);
        return t;
    }

    private LinearLayout page(String subtitle) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(18), dp(22), dp(18), dp(24));
        outer.setBackgroundColor(BG);
        outer.addView(text("🐷  PEPA XIT", 29, PINK, true));
        TextView sub = text(subtitle.toUpperCase() + "  •  V2.0", 11, GREEN, true);
        sub.setPadding(0, dp(3), 0, dp(18)); outer.addView(sub);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        outer.addView(content);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.addView(outer);
        setContentView(scroll);
        return content;
    }

    private void heading(String s) {
        TextView t = text(s, 13, GREEN, true);
        t.setPadding(0, dp(18), 0, dp(8)); content.addView(t);
    }

    private void info(String s) {
        TextView t = text(s, 13, Color.LTGRAY, false);
        t.setPadding(dp(13), dp(12), dp(13), dp(12));
        t.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(8); content.addView(t, p);
    }

    private void button(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setTextColor(WHITE); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(32, 57, 37)));
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(7); content.addView(b, p);
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    private void nav() {
        heading("NAVEGACIÓN");
        button("⌂  INICIO", this::showHome);
        button("◉  PANEL FLOTANTE", this::showFloating);
        button("▣  HERRAMIENTAS", this::showTools);
        button("⚙  CONFIGURACIÓN", this::showSettings);
    }

    private void showHome() {
        page("Panel principal");
        status = text("● SISTEMA LISTO", 13, GREEN, true);
        status.setPadding(dp(14), dp(14), dp(14), dp(14)); status.setBackgroundColor(PANEL);
        content.addView(status);
        heading("INICIAR JUEGO");
        button("ABRIR FREE FIRE", () -> launchGame("com.dts.freefireth"));
        button("ABRIR FREE FIRE MAX", () -> launchGame("com.dts.freefiremax"));
        heading("ACCESO RÁPIDO");
        button("ACTIVAR PANEL FLOTANTE", this::enableFloating);
        button(streamer ? "DESACTIVAR MODO STREAMER" : "ACTIVAR MODO STREAMER", this::toggleStreamer);
        heading("ESTADO");
        info("Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        info("Dispositivo: " + Build.MANUFACTURER + " " + Build.MODEL);
        info("Modo streamer: " + (streamer ? "ACTIVO" : "INACTIVO"));
        nav();
        footer();
    }

    private void showFloating() {
        page("Panel flotante");
        info("El botón flotante se puede mover por la pantalla. Tócalo para abrir accesos rápidos.");
        button("ACTIVAR BOTÓN FLOTANTE", this::enableFloating);
        button("DETENER BOTÓN FLOTANTE", () -> {
            stopService(new Intent(this, FloatingPanelService.class));
            Toast.makeText(this, "Panel flotante detenido", Toast.LENGTH_SHORT).show();
        });
        nav(); footer();
    }

    private void showTools() {
        page("Herramientas");
        heading("INFORMACIÓN DEL DISPOSITIVO");
        info("Modelo: " + Build.MANUFACTURER + " " + Build.MODEL);
        info("Versión Android: " + Build.VERSION.RELEASE);
        info("Frecuencia de pantalla reportada: " +
                getWindowManager().getDefaultDisplay().getRefreshRate() + " Hz");
        info("La frecuencia de pantalla no representa los FPS reales dentro del juego.");
        button("VER TEMPERATURA DE BATERÍA", () -> {
            IntentFilterHelper.showBattery(this);
        });
        button("ABRIR AJUSTES DE PANTALLA", () -> startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS)));
        nav(); footer();
    }

    private void showSettings() {
        page("Configuración");
        heading("PRIVACIDAD");
        button(streamer ? "MODO STREAMER: ACTIVADO" : "MODO STREAMER: DESACTIVADO", this::toggleStreamer);
        info("El modo streamer detiene el botón flotante y protege las ventanas de PEPA XIT con FLAG_SECURE. No puede ocultar controles de otras apps ni garantizar cómo Discord captura el juego.");
        heading("PERMISOS");
        button("GESTIONAR PERMISO DE VENTANA FLOTANTE", () -> {
            if (Build.VERSION.SDK_INT >= 23) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });
        button("RESTABLECER PREFERENCIAS", () -> new AlertDialog.Builder(this)
                .setTitle("Restablecer PEPA XIT")
                .setMessage("¿Quieres desactivar el modo streamer y detener el panel flotante?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Restablecer", (d,w) -> {
                    streamer = false; prefs.edit().putBoolean("streamer", false).apply();
                    stopService(new Intent(this, FloatingPanelService.class));
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                    showSettings();
                }).show());
        nav(); footer();
    }

    private void footer() {
        TextView f = text("PEPA XIT V2.0\nTODO FUE CREADO POR MANUXIT", 11, PINK, true);
        f.setGravity(Gravity.CENTER); f.setPadding(0, dp(22), 0, dp(5)); content.addView(f);
    }

    private void toggleStreamer() {
        streamer = !streamer;
        prefs.edit().putBoolean("streamer", streamer).apply();
        if (streamer) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            stopService(new Intent(this, FloatingPanelService.class));
            Toast.makeText(this, "Modo streamer activado: panel flotante detenido", Toast.LENGTH_LONG).show();
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            Toast.makeText(this, "Modo streamer desactivado", Toast.LENGTH_SHORT).show();
        }
        showHome();
    }

    private void enableFloating() {
        if (streamer) {
            Toast.makeText(this, "Desactiva primero el modo streamer", Toast.LENGTH_LONG).show(); return;
        }
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(i);
            Toast.makeText(this, "Activa el permiso de mostrar sobre otras apps y vuelve a PEPA XIT.", Toast.LENGTH_LONG).show();
            return;
        }
        startService(new Intent(this, FloatingPanelService.class));
        Toast.makeText(this, "Botón flotante activado", Toast.LENGTH_SHORT).show();
    }

    private void launchGame(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) {
            Toast.makeText(this, "Ese juego no está instalado.", Toast.LENGTH_LONG).show(); return;
        }
        startActivity(i);
    }
}
