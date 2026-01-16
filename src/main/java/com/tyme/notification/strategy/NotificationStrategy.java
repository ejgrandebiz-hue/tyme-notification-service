package com.tyme.notification.strategy;

import com.tyme.notification.model.NotificationChannel;
import com.tyme.notification.entity.User;

public interface NotificationStrategy {
    void send(User user, String message);
    NotificationChannel getChannel(); // Matches the Enum (EMAIL, SMS)
}