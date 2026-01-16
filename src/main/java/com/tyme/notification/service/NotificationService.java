package com.tyme.notification.service;

import com.tyme.notification.exception.NotificationException;
import com.tyme.notification.exception.UserNotFoundException;
import com.tyme.notification.model.NotificationChannel;
import com.tyme.notification.entity.User;
import com.tyme.notification.repository.UserRepository;
import com.tyme.notification.strategy.NotificationStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final UserRepository userRepository;
    private final Map<NotificationChannel, NotificationStrategy> strategies;

    public NotificationService(UserRepository userRepository, List<NotificationStrategy> strategyList) {
        this.userRepository = userRepository;
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(NotificationStrategy::getChannel, s -> s));
    }

    public void processNotification(UUID userId, String message) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        NotificationChannel preference = user.getPreferredChannel();
        NotificationStrategy strategy = strategies.get(preference);

        if (strategy == null) {
            throw new NotificationException("No notification provider configured for: " + preference);
        }

        strategy.send(user, message);
    }
}