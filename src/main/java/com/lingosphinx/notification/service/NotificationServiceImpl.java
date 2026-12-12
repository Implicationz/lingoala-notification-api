package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.*;
import com.lingosphinx.notification.dto.NotificationDto;
import com.lingosphinx.notification.event.NotificationCreatedEvent;
import com.lingosphinx.notification.exception.ResourceNotFoundException;
import com.lingosphinx.notification.mapper.NotificationMapper;
import com.lingosphinx.notification.repository.NotificationChannelRepository;
import com.lingosphinx.notification.repository.NotificationRepository;
import com.lingosphinx.notification.repository.ReceiverRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationChannelRepository notificationChannelRepository;
    private final ReceiverRepository receiverRepository;
    private final EntityManager entityManager;
    private final ApplicationEventPublisher publisher;

    @Override
    public NotificationDto create(NotificationDto notificationDto) {
        if (notificationDto.getReceiver() == null || notificationDto.getReceiver().getUserId() == null) {
            throw new IllegalArgumentException("Notification receiver userId is required");
        }
        var userId = notificationDto.getReceiver().getUserId();
        var receiver = receiverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found for userId=" + userId));

        var intent = getIntentReference(notificationDto);

        var notification = notificationMapper.toEntity(notificationDto);
        notification.setReceiver(receiver);
        notification.setIntent(intent);

        var channels = notificationChannelRepository
                .findAllByEndpoint_Receiver_IdAndIntent_IdAndStatus(
                        receiver.getId(), intent.getId(), NotificationChannelStatus.ACTIVE)
                .stream().toList();
        var jobs = channels.stream().map(channel -> NotificationJob.builder()
                        .channel(channel)
                        .notification(notification)
                        .build())
                .toList();
        notification.setJobs(jobs);

        var savedNotification = notificationRepository.save(notification);
        log.info("Notification created successfully: id={}", savedNotification.getId());

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronizationAdapter() {
                    @Override
                    public void afterCommit() {
                        publisher.publishEvent(new NotificationCreatedEvent(notification));
                    }
                }
        );

        return notificationMapper.toDto(savedNotification);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationDto readById(Long id) {
        var notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        log.info("Notification read successfully: id={}", id);
        return notificationMapper.toDto(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> readAll() {
        var result = notificationRepository.findAll().stream()
                .map(notificationMapper::toDto)
                .toList();
        log.info("All notifications read successfully, count={}", result.size());
        return result;
    }

    @Override
    public NotificationDto update(Long id, NotificationDto notificationDto) {
        var existingNotification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        notificationMapper.toEntityFromDto(notificationDto, existingNotification);
        existingNotification.setIntent(getIntentReference(notificationDto));
        log.info("Notification updated successfully: id={}", existingNotification.getId());
        return notificationMapper.toDto(existingNotification);
    }

    @Override
    public void delete(Long id) {
        notificationRepository.deleteById(id);
        log.info("Notification deleted successfully: id={}", id);
    }

    private NotificationIntent getIntentReference(NotificationDto dto) {
        if (dto.getIntent() == null) {
            throw new IllegalArgumentException("Notification intent is required");
        }
        if (dto.getIntent().getId() == null) {
            throw new IllegalArgumentException("Notification intent id is required");
        }
        return entityManager.getReference(NotificationIntent.class, dto.getIntent().getId());
    }
}