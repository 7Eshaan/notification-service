package com.ayeoi.notificationservice.dto;

import com.ayeoi.notificationservice.enums.NotificationChannel;
import com.ayeoi.notificationservice.enums.NotificationStatus;
import com.ayeoi.notificationservice.enums.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    private Long id;
    private String userId;
    private String title;
    private String message;
    private NotificationChannel channel;
    private NotificationType type;
    private NotificationStatus status;
    private String recipient;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
}
