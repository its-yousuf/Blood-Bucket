package com.example.bloodbucket.models;

public class PushNotificationModel {
    private String to;
    private NotificationModel notification;

    public PushNotificationModel(String to, NotificationModel notification) {
        this.to = to;
        this.notification = notification;
    }
}
