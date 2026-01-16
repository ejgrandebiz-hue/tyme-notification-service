package com.tyme.notification.strategy;

import com.tyme.notification.entity.User;
import com.tyme.notification.exception.NotificationException;
import com.tyme.notification.model.NotificationChannel;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationStrategy implements NotificationStrategy {

    @Override
    public void send(User user, String message) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new NotificationException("User " + user.getId() + " has no email address configured.");
        }

        System.out.println("[Email Provider] Sending to: " + user.getEmail());
        System.out.println("Message Content: " + message);
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }
}