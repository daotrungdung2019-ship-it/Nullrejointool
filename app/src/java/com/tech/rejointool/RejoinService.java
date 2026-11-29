package com.tech.rejointool;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class RejoinService extends Service {
    private WindowManager windowManager;
    private View floatingView;
    private LinearLayout containerTabs;
    private Switch switchAll;
    private EditText etPlaceId;
    
    private boolean isAutoRejoinAll = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private ArrayList<String> activeGameIds = new ArrayList<>();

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
        LayoutInflater inflater = LayoutInflater.from(this);
        floatingView = inflater.inflate(R.layout.panel_layout, null);

        containerTabs = floatingView.findViewById(R.id.container_tabs);
        switchAll = floatingView.findViewById(R.id.switch_auto_all);
        Button btnAddTab = floatingView.findViewById(R.id.btn_add_tab);
        etPlaceId = floatingView.findViewById(R.id.et_place_id);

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
        windowManager.addView(floatingView, params);

        switchAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isAutoRejoinAll = isChecked;
            if (isChecked) startRejoinLoop();
        });

        btnAddTab.setOnClickListener(v -> {
            String placeId = etPlaceId.getText().toString().trim();
            if (!placeId.isEmpty()) {
                addNewTab(placeId);
            }
        });
    }

    private void addNewTab(String placeId) {
        if (activeGameIds.contains(placeId)) return;
        activeGameIds.add(placeId);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 8, 0, 8);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtInfo = new TextView(this);
        txtInfo.setText("Game ID: " + placeId + " | Đang chạy");
        txtInfo.setTextColor(0xFFFFFFFF);
        txtInfo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(txtInfo);
        containerTabs.addView(row);

        launchRobloxFreeform(placeId);
    }

    private void launchRobloxFreeform(String placeId) {
        try {
            Runtime.getRuntime().exec("settings put global enable_freeform_support 1");
            Runtime.getRuntime().exec("settings put global force_resizable_activities 1");

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("roblox://placeId=" + placeId));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            intent.setPackage("com.roblox.client");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                android.app.ActivityOptions options = android.app.ActivityOptions.makeBasic();
                options.setLaunchWindowingMode(5);
                startActivity(intent, options.toBundle());
            } else {
                startActivity(intent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startRejoinLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isAutoRejoinAll) {
                    checkAndRejoin();
                    handler.postDelayed(this, 15000);
                }
            }
        }, 15000);
    }

    private void checkAndRejoin() {
        try {
            Process p = Runtime.getRuntime().exec("pidof com.roblox.client");
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String pid = reader.readLine();

            if (pid == null || pid.isEmpty()) {
                for (String placeId : activeGameIds) {
                    launchRobloxFreeform(placeId);
                }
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
