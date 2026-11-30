package com.pooltrainer.overlay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;

public class MainActivity extends Activity {
    private static final int REQUEST_OVERLAY = 71;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(15, 30, 26));

        TextView title = new TextView(this);
        title.setText("POOL TRAINER OVERLAY");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView info = new TextView(this);
        info.setText("Sobreposição manual de linhas sobre outros aplicativos. Não detecta bolas nem controla tacadas.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(15);
        info.setPadding(0, 22, 0, 22);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));

        Button start = new Button(this);
        start.setText("ATIVAR PAINEL FLUTUANTE");
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(i, REQUEST_OVERLAY);
            } else {
                startOverlay();
            }
        });

        Button stop = new Button(this);
        stop.setText("DESATIVAR PAINEL");
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 12;
        root.addView(stop, sp);
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));

        setContentView(root);
    }

    private void startOverlay() {
        if (Settings.canDrawOverlays(this)) {
            startService(new Intent(this, OverlayService.class));
            finish();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OVERLAY) startOverlay();
    }
}
