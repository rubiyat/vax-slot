package com.vaxslot.notification;

import com.vaxslot.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Async
    @Transactional
    public void sendNotification(User user, NotificationType type, String subject, String content) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .recipient(user.getEmail())
                .subject(subject)
                .content(content)
                .status(NotificationStatus.SENT)
                .sentAt(LocalDateTime.now())
                .build();

        notificationRepository.save(notification);
        log.info("Async notification [{}] sent to {}", type, user.getEmail());
    }
}
