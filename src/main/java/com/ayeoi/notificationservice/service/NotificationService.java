package com.ayeoi.notificationservice.service;
import com.ayeoi.notificationservice.exception.ResourceNotFoundException;


import com.ayeoi.notificationservice.dto.NotificationRequest;
import com.ayeoi.notificationservice.dto.NotificationResponse;
import com.ayeoi.notificationservice.entity.Notification;
import com.ayeoi.notificationservice.enums.NotificationChannel;
import com.ayeoi.notificationservice.enums.NotificationStatus;
import com.ayeoi.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public NotificationResponse sendNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .title(request.getTitle())
                .message(request.getMessage())
                .channel(request.getChannel())
                .type(request.getType())
                .recipient(request.getRecipient())
                .status(NotificationStatus.PENDING)
                .build();

        notificationRepository.save(notification);
        processNotification(notification);
        return mapToResponse(notification);
    }

    @Async
    protected void processNotification(Notification notification) {
        boolean success = false;

        if (notification.getChannel() == NotificationChannel.EMAIL) {
            success = emailService.sendEmail(
                    notification.getRecipient(),
                    notification.getTitle(),
                    notification.getMessage()
            );
        } else if (notification.getChannel() == NotificationChannel.IN_APP){
            success = true;
        }

        notification.setStatus(success ? NotificationStatus.SENT : NotificationStatus.FAILED);
        notification.setSentAt(success ? LocalDateTime.now() : null);
        notificationRepository.save(notification);
    }

    public Page<NotificationResponse> getUserNotifications(String userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable)
                .map(this::mapToResponse);
    }

    public NotificationResponse markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        notification.setStatus(NotificationStatus.READ);
        notificationRepository.save(notification);
        return mapToResponse(notification);
    }

    public void deleteNotification(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        notificationRepository.deleteById(id);
    }

    public void retryFailedNotifications() {
        List<Notification> failed = notificationRepository.findByStatus(NotificationStatus.FAILED);
        log.info("Retrying {} failed notifications", failed.size());
        failed.forEach(this::processNotification);
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .channel(notification.getChannel())
                .type(notification.getType())
                .status(notification.getStatus())
                .recipient(notification.getRecipient())
                .createdAt(notification.getCreatedAt())
                .sentAt(notification.getSentAt())
                .build();
    }
}
