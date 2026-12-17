package com.cybersabvpn.sabdevz.wifi;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;


import com.cybersabvpn.sabdevz.R;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ProxyService extends Service {
    final String LOG_TAG = "myLogs";
    private ServerThreadTask serverThreadTask;

    public void onCreate() {
        super.onCreate();
    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        int port = intent.getIntExtra("port", 8080);
        Intent notificationIntent = new Intent(this, MainActivityWifi.class);
        int flag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0;
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, flag);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel notificationChannel = new NotificationChannel(getPackageName(),
                    "ProxyService", NotificationManager.IMPORTANCE_NONE);
            notificationChannel.setLightColor(Color.BLUE);
            notificationChannel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(notificationChannel);
            }
        }

        Notification notification = new NotificationCompat.Builder(this, getPackageName())
                .setOngoing(true)
                .setSmallIcon(R.drawable.ic_app_icon)
                .setContentTitle("Hotspot")
                .setContentText("Hotspot service is running")
                .setContentIntent(pendingIntent)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, notification);
        }

        serverThreadTask = new ServerThreadTask(port);
        serverThreadTask.setDaemon(true);
        serverThreadTask.start();
        return START_STICKY;
    }

    public void onDestroy() {
        if (serverThreadTask != null) {
            serverThreadTask.interrupt();
        }
        super.onDestroy();
    }

    public IBinder onBind(Intent intent) {
        return null;
    }

    static class ServerThreadTask extends Thread {
        private final int port;

        public ServerThreadTask(int port) {
            this.port = port;
        }

        @Override
        public void run() {
            try {
                ServerSocket httpSocket = new ServerSocket(port);
                while (!interrupted()) {
                    Socket clientSocket = httpSocket.accept();
                    new ClientSocketHandler(clientSocket).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
