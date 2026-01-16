package com.tyme.notification.model;

import java.time.LocalDateTime;

public record ApiError(
    String code,
    String status,
    String message,
    LocalDateTime timestamp
) {}