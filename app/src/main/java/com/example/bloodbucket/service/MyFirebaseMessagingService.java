package com.example.bloodbucket.service;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;
import java.util.Random;

@SuppressLint("LongLogTag")
public class MyFirebaseMessagingService extends FirebaseMessagingService {

    public static final String TAG = "MyFirebaseMessagingService";
//    public UtilityClass utilityClass;
    private String channelID = "BloodBucket";

//    @Override
//    public void onNewToken(@NonNull String token) {
//        super.onNewToken(token);
//        setToken(token);
//        Log.e(TAG, "onNewToken: FCM Token: " + token);
//    }
//
//    public void setToken(String token) {
//        if (utilityClass != null)
//            utilityClass.putValueInSharedPreference("token", token);
//
//    }
//
//    private String getToken() {
//        return getSharedPreferences("userDetails", MODE_PRIVATE).getString("token", null);
//    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, channelID)
                .setSmallIcon(R.drawable.app_logo_2)
                .setColor(getResources().getColor(R.color.colorPrimaryLight))
                .setContentTitle(remoteMessage.getNotification().getTitle())
                .setContentText(remoteMessage.getNotification().getBody())
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(remoteMessage.getNotification().getBody()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(new Random().nextInt(), notification);

        // 2nd approach "sending user FCM token and checking against that token to not generate notification
//        String token = remoteMessage.getData().get("token");
//        if (!token.equals(getToken())) {
//            createNotificationChannel();
//
//            Notification notification = new NotificationCompat.Builder(this, channelID)
//                    .setSmallIcon(R.drawable.app_logo_2)
//                    .setColor(getResources().getColor(R.color.colorPrimaryLight))
//                    .setContentTitle(remoteMessage.getNotification().getTitle())
//                    .setStyle(new NotificationCompat.BigTextStyle()
//                            .bigText(remoteMessage.getNotification().getBody()))
//                    .setPriority(NotificationCompat.PRIORITY_HIGH)
//                    .setAutoCancel(true)
//                    .build();
//            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
//            notificationManager.notify(new Random().nextInt(), notification);
//        }

    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Notification Channel Name";
            String description = "Notification Channel Description";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(channelID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
    
}
