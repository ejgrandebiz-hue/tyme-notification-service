package com.tyme.notification.strategy;

import com.tyme.notification.entity.User;
import com.tyme.notification.exception.NotificationException;
import com.tyme.notification.model.NotificationChannel;
import org.springframework.stereotype.Service;

@Service
public class SmsNotificationStrategy implements NotificationStrategy {

    @Override
    public void send(User user, String message) {
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank()) {
            throw new NotificationException("User " + user.getId() + " has no phone number configured.");
        }

        System.out.println("[SMS Provider] Sending to: " + user.getPhoneNumber());
        System.out.println("Message Content: " + message);
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }
}