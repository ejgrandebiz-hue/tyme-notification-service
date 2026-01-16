package com.tyme.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record NotificationRequest(@NotNull(message = "userId is required") UUID userId,
                                  @NotBlank(message = "message cannot be blank") String message) {
}