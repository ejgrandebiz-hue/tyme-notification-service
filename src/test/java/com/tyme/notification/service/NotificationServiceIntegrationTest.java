package com.tyme.notification.service;

import com.tyme.notification.BasePostgresIntegrationTest;
import com.tyme.notification.entity.User;
import com.tyme.notification.exception.NotificationException;
import com.tyme.notification.exception.UserNotFoundException;
import com.tyme.notification.model.NotificationChannel;
import com.tyme.notification.repository.UserRepository;
import com.tyme.notification.strategy.EmailNotificationStrategy;
import com.tyme.notification.strategy.SmsNotificationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Duration;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
class NotificationServiceIntegrationTest extends BasePostgresIntegrationTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @MockitoSpyBean
    private EmailNotificationStrategy emailStrategy;

    @MockitoSpyBean
    private SmsNotificationStrategy smsStrategy;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Nested
    @DisplayName("Positive Scenarios (Happy Path)")
    class SuccessTests {

        @Test
        @DisplayName("Should process Email notification and verify invocation")
        void testEmailSuccess() {
            User user = new User();
            user.setName("Alice");
            user.setEmail("alice@tyme.com");
            user.setPreferredChannel(NotificationChannel.EMAIL);
            User savedUser = userRepository.save(user);

            notificationService.processNotification(savedUser.getId(), "Welcome!");

            // Verify the specific strategy was called once
            await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
                verify(emailStrategy, times(1)).send(any(User.class), anyString());
            });
        }

        @Test
        @DisplayName("Should process SMS notification and verify invocation")
        void testSmsSuccess() {
            User user = new User();
            user.setName("Bob");
            user.setPhoneNumber("+639123456789");
            user.setPreferredChannel(NotificationChannel.SMS);
            User savedUser = userRepository.save(user);

            notificationService.processNotification(savedUser.getId(), "OTP: 8888");

            // Verify the specific strategy was called once
            await().atMost(Duration.ofSeconds(2)).untilAsserted(() -> {
                verify(smsStrategy, times(1)).send(any(User.class), anyString());
            });
        }
    }

    @Nested
    @DisplayName("Negative Scenarios (Exception Handling)")
    class FailureTests {

        @Test
        @DisplayName("Should throw UserNotFoundException when UUID does not exist")
        void testUserNotFound() {
            UUID randomId = UUID.randomUUID();
            assertThrows(UserNotFoundException.class, () ->
                    notificationService.processNotification(randomId, "Hello")
            );
        }

        @Test
        @DisplayName("Should throw NotificationException when Email is missing")
        void testMissingEmail() {
            User user = new User();
            user.setName("Charlie");
            user.setEmail(null);
            user.setPreferredChannel(NotificationChannel.EMAIL);
            User savedUser = userRepository.save(user);

            NotificationException ex = assertThrows(NotificationException.class, () ->
                    notificationService.processNotification(savedUser.getId(), "Message")
            );
            assertTrue(ex.getMessage().contains("no email address configured"));
        }

        @Test
        @DisplayName("Should throw NotificationException when Phone is missing")
        void testMissingPhone() {
            User user = new User();
            user.setName("Diana");
            user.setPhoneNumber(null);
            user.setPreferredChannel(NotificationChannel.SMS);
            User savedUser = userRepository.save(user);

            NotificationException ex = assertThrows(NotificationException.class, () ->
                    notificationService.processNotification(savedUser.getId(), "Message")
            );
            assertTrue(ex.getMessage().contains("no phone number configured"));
        }
    }
}