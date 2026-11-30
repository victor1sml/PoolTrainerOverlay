package com.pooltrainer.overlay;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PathEffect;
import android.graphics.DashPathEffect;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.graphics.Typeface;

public class OverlayService extends Service {
    private WindowManager wm;
    private AimView aimView;
    private LinearLayout panel;
    private WindowManager.LayoutParams aimParams, panelParams;
    private boolean lineVisible = true;
    private int angle = 0, length = 55;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        int type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        aimView = new AimView();
        aimParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        aimParams.gravity = Gravity.TOP | Gravity.START;
        wm.addView(aimView, aimParams);
        buildPanel(type);
    }

    private void buildPanel(int type) {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(12, 10, 12, 10);
        panel.setBackgroundColor(Color.argb(238, 16, 34, 29));

        TextView head = new TextView(this);
        head.setText("POOL • LINHAS  ⠿");
        head.setTextColor(Color.WHITE);
        head.setTextSize(14);
        head.setTypeface(null, Typeface.BOLD);
        head.setPadding(8, 8, 8, 12);
        panel.addView(head);
        head.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX=e.getRawX(); downY=e.getRawY();
                    startX=panelParams.x; startY=panelParams.y; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    panelParams.x=startX+(int)(e.getRawX()-downX);
                    panelParams.y=startY+(int)(e.getRawY()-downY);
                    wm.updateViewLayout(panel,panelParams); return true;
                }
                return true;
            }
        });

        TextView angleLabel = label("Ângulo: 0°");
        panel.addView(angleLabel);
        SeekBar angleBar = new SeekBar(this);
        angleBar.setMax(160); angleBar.setProgress(80);
        panel.addView(angleBar);
        angleBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b,int p,boolean u) {
                angle=p-80; angleLabel.setText("Ângulo: "+angle+"°"); aimView.invalidate();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });

        TextView lengthLabel = label("Comprimento: 55%");
        panel.addView(lengthLabel);
        SeekBar lengthBar = new SeekBar(this);
        lengthBar.setMax(100); lengthBar.setProgress(55);
        panel.addView(lengthBar);
        lengthBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b,int p,boolean u) {
                length=p; lengthLabel.setText("Comprimento: "+length+"%"); aimView.invalidate();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });

        Button toggle = new Button(this);
        toggle.setText("Ocultar linha");
        panel.addView(toggle);
        toggle.setOnClickListener(v -> {
            lineVisible=!lineVisible;
            toggle.setText(lineVisible ? "Ocultar linha" : "Mostrar linha");
            aimView.invalidate();
        });

        Button close = new Button(this);
        close.setText("Fechar painel");
        panel.addView(close);
        close.setOnClickListener(v -> stopSelf());

        panelParams = new WindowManager.LayoutParams(
                dp(230), WindowManager.LayoutParams.WRAP_CONTENT, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.RIGHT;
        panelParams.x=dp(10); panelParams.y=dp(100);
        wm.addView(panel,panelParams);
    }

    private TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextColor(Color.WHITE); t.setTextSize(12);
        return t;
    }
    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }

    private class AimView extends View {
        Paint p = new Paint(3);
        AimView() { super(OverlayService.this); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            if (!lineVisible) return;
            float w=getWidth(), h=getHeight();
            float cx=w*0.50f, cy=h*0.57f;
            double rad=Math.toRadians(angle);
            float len=Math.min(w,h)*(length/100f);
            float ex=cx+(float)Math.cos(rad)*len;
            float ey=cy+(float)Math.sin(rad)*len;
            p.setColor(Color.rgb(91,255,202)); p.setStrokeWidth(dp(2));
            p.setStyle(Paint.Style.STROKE);
            p.setPathEffect(new DashPathEffect(new float[]{dp(9),dp(6)},0));
            c.drawLine(cx,cy,ex,ey,p);
            p.setPathEffect(null);
            p.setColor(Color.argb(220,255,209,102)); p.setStrokeWidth(dp(2));
            c.drawCircle(ex,ey,dp(7),p);
        }
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId) { return START_STICKY; }
    @Override public void onDestroy() {
        if (wm!=null) {
            if (panel!=null) try { wm.removeView(panel); } catch(Exception ignored) {}
            if (aimView!=null) try { wm.removeView(aimView); } catch(Exception ignored) {}
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
