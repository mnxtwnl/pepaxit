package com.pepaxit.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

final class IntentFilterHelper {
    private IntentFilterHelper() {}
    static void showBattery(Context context) {
        Intent battery = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) {
            new AlertDialog.Builder(context).setMessage("No se pudo leer la información de batería.").setPositiveButton("Cerrar", null).show();
            return;
        }
        int raw = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
        String value = raw < 0 ? "No disponible" : String.format(java.util.Locale.US, "%.1f °C", raw / 10.0);
        new AlertDialog.Builder(context).setTitle("Temperatura de batería")
                .setMessage("Lectura reportada por Android: " + value +
                        "\nPuede diferir de la temperatura interna del procesador.")
                .setPositiveButton("Cerrar", null).show();
    }
}
