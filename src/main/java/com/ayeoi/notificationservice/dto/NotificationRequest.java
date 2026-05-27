package com.ayeoi.notificationservice.dto;

import com.ayeoi.notificationservice.enums.NotificationChannel;
import com.ayeoi.notificationservice.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NotificationRequest {
    @NotBlank(message = "userId is required")
    private String userId;

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "message is required")
    private String message;

    @NotNull(message = "channel is required")
    private NotificationChannel channel;

    @NotNull(message = "type is required")
    private NotificationType type;

    private String recipient;
}
