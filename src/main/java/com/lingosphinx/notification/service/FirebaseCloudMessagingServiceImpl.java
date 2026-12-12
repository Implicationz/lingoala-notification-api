package com.lingosphinx.notification.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.ApnsConfig;
import com.google.firebase.messaging.Aps;
import com.lingosphinx.notification.domain.NotificationChannelType;
import com.lingosphinx.notification.domain.NotificationJob;
import com.lingosphinx.notification.domain.NotificationJobStatus;
import com.lingosphinx.notification.event.NotificationJobProcessingStartedEvent;
import com.lingosphinx.notification.repository.NotificationJobRepository;
import com.lingosphinx.notification.repository.NotificationJobSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseCloudMessagingServiceImpl {

    private final NotificationJobRepository notificationJobRepository;
    private final FirebaseMessaging firebaseMessaging;

    @Async
    @EventListener
    @Transactional
    public void handleNotificationJobProcessingStarted(NotificationJobProcessingStartedEvent event) {

        log.info("FCM started processing");

        var notificationJobs = notificationJobRepository
                .findAllByChannel_Endpoint_TypeAndStatus(NotificationChannelType.FCM, NotificationJobStatus.PENDING)
                .stream().toList();

        log.info("FCM found {} jobs.", notificationJobs.size());

        notificationJobs.forEach(this::send);
    }

    @Retryable(
        retryFor = Exception.class,
        maxAttempts = 5,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    @Transactional
    public void send(NotificationJob job) {
        log.error("FCM started processing job: {}", job.getId());

        job.setTrialCount(job.getTrialCount() + 1);
        try {
            var notification = job.getNotification();
            var token = job.getChannel().getEndpoint().getToken();

            job.setStatus(NotificationJobStatus.PROCESSING);

            var message = Message.builder()
                    .setToken(token)
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(notification.getTitle())
                            .setBody(notification.getMessage())
                            .build())
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .setNotification(AndroidNotification.builder()
                                    .setChannelId(job.getChannel().getIntent().getKey())
                                    .build())
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder().setSound("default").build())
                            .build())
                    .putAllData(notification.getData())
                    .build();

            firebaseMessaging.send(message);
            job.setStatus(NotificationJobStatus.SENT);
        } catch (Exception e) {
            log.error("FCM error for job {}: {}", job.getId(), e.getMessage());
            job.setStatus(NotificationJobStatus.ERROR);
        }
        notificationJobRepository.save(job);
    }

    @Recover
    @Transactional
    public void recover(Exception e, NotificationJob job) {
        log.error("FCM send failed for job {} after {} trials: {}", job.getId(), job.getTrialCount(), e.getMessage());
        job.setStatus(NotificationJobStatus.FAILED);
        notificationJobRepository.save(job);
    }
}