package com.null.rejointool;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;

public class RejoinService extends Service {
    private WindowManager windowManager;
    private boolean isAutoRejoinOn = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        
        Notification notification = new NotificationCompat.Builder(this, "rejoin_channel")
                .setContentTitle("Null Rejoin Tool")
                .setContentText("Đang chạy ngầm...")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
        startForeground(1, notification);

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 30, 30, 30);

        GradientDrawable bgShape = new GradientDrawable();
        bgShape.setColor(Color.parseColor("#CC2a1b4d"));
        bgShape.setCornerRadius(30f);
        layout.setBackground(bgShape);

        TextView title = new TextView(this);
        title.setText("⚙️ NULL // TOOL PANEL");
        title.setTextColor(Color.WHITE);
        title.setTextSize(16f);
        layout.addView(title);

        Button btnFreeform = new Button(this);
        btnFreeform.setText("Mở Game (Freeform)");
        btnFreeform.setBackgroundColor(Color.parseColor("#9933cc"));
        btnFreeform.setTextColor(Color.WHITE);
        layout.addView(btnFreeform);

        Button btnToggle = new Button(this);
        btnToggle.setText("Bật Auto Rejoin");
        btnToggle.setBackgroundColor(Color.parseColor("#4444FF"));
        btnToggle.setTextColor(Color.WHITE);
        layout.addView(btnToggle);

        int layoutFlag;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutFlag = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutFlag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 50;
        params.y = 200;

        windowManager.addView(layout, params);

        btnFreeform.setOnClickListener(v -> {
            try {
                Runtime.getRuntime().exec("settings put global enable_freeform_support 1");
                Runtime.getRuntime().exec("settings put global force_resizable_activities 1");
                Runtime.getRuntime().exec("am start --windowingMode 5 -n com.roblox.client/com.roblox.client.ActivityMain");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        btnToggle.setOnClickListener(v -> {
            isAutoRejoinOn = !isAutoRejoinOn;
            btnToggle.setText(isAutoRejoinOn ? "TẮT Auto Rejoin" : "Bật Auto Rejoin");
            btnToggle.setBackgroundColor(isAutoRejoinOn ? Color.RED : Color.parseColor("#4444FF"));
            if (isAutoRejoinOn) {
                startRejoinLoop();
            }
        });
    }

    private void startRejoinLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isAutoRejoinOn) {
                    checkAndRejoin();
                    handler.postDelayed(this, 10000);
                }
            }
        }, 10000);
    }

    private void checkAndRejoin() {
        try {
            Process p = Runtime.getRuntime().exec("pidof com.roblox.client");
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
            String pid = reader.readLine();

            if (pid == null || pid.isEmpty()) {
                Runtime.getRuntime().exec("am start --windowingMode 5 -n com.roblox.client/com.roblox.client.ActivityMain");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    "rejoin_channel", "Foreground Service Channel", NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
