package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.NotificationChannelDto;
import com.lingosphinx.notification.exception.ResourceNotFoundException;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
import com.lingosphinx.notification.repository.NotificationChannelRepository;
import com.lingosphinx.notification.repository.NotificationIntentRepository;
import com.lingosphinx.notification.repository.NotificationEndpointRepository;
import com.lingosphinx.notification.repository.ReceiverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationChannelServiceImpl implements NotificationChannelService {

    private final NotificationChannelRepository notificationChannelRepository;
    private final NotificationIntentRepository notificationIntentRepository;
    private final NotificationEndpointRepository notificationEndpointRepository;
    private final NotificationChannelMapper notificationChannelMapper;
    private final UserService userService;
    private final ReceiverRepository receiverRepository;

    @Override
    public NotificationChannelDto create(NotificationChannelDto notificationChannelDto) {
        var notificationChannel = notificationChannelMapper.toEntity(notificationChannelDto);
        notificationChannel.setIntent(resolveIntent(notificationChannelDto.getIntent()));
        notificationChannel.setEndpoint(resolveEndpoint(notificationChannelDto.getEndpoint(), null));
        var savedNotificationChannel = notificationChannelRepository.save(notificationChannel);
        log.info("NotificationChannel created successfully: id={}", savedNotificationChannel.getId());
        return notificationChannelMapper.toDto(savedNotificationChannel);
    }

    @Override
    public NotificationChannelDto createByCurrentUser(NotificationChannelDto notificationChannelDto) {
        var notificationChannel = notificationChannelMapper.toEntity(notificationChannelDto);
        notificationChannel.setIntent(resolveIntent(notificationChannelDto.getIntent()));
        var userId = userService.getCurrentUserId();
        var receiver = receiverRepository.findByUserId(userId).orElseGet(() -> {
            var newReceiver = new Receiver();
            newReceiver.setUserId(userId);
            return receiverRepository.save(newReceiver);
        });
        notificationChannel.setEndpoint(resolveEndpoint(notificationChannelDto.getEndpoint(), receiver));
        var savedNotificationChannel = notificationChannelRepository.save(notificationChannel);
        log.info("NotificationChannel created successfully for user={}: id={}", userId, savedNotificationChannel.getId());
        return notificationChannelMapper.toDto(savedNotificationChannel);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationChannelDto readById(Long id) {
        var notificationChannel = notificationChannelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationChannel not found"));
        log.info("NotificationChannel read successfully: id={}", id);
        return notificationChannelMapper.toDto(notificationChannel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationChannelDto> readAll() {
        var result = notificationChannelRepository.findAll().stream()
                .map(notificationChannelMapper::toDto)
                .toList();
        log.info("All notificationChannels read successfully, count={}", result.size());
        return result;
    }

    @Override
    public NotificationChannelDto update(Long id, NotificationChannelDto notificationChannelDto) {
        var existingNotificationChannel = notificationChannelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationChannel not found"));

        notificationChannelMapper.toEntityFromDto(notificationChannelDto, existingNotificationChannel);
        existingNotificationChannel.setIntent(resolveIntent(notificationChannelDto.getIntent()));
        existingNotificationChannel.setEndpoint(
                resolveEndpoint(notificationChannelDto.getEndpoint(), null));
        log.info("NotificationChannel updated successfully: id={}", existingNotificationChannel.getId());
        return notificationChannelMapper.toDto(existingNotificationChannel);
    }

    @Override
    public void delete(Long id) {
        notificationChannelRepository.deleteById(id);
        log.info("NotificationChannel deleted successfully: id={}", id);
    }

    private com.lingosphinx.notification.domain.NotificationIntent resolveIntent(
            com.lingosphinx.notification.dto.NotificationIntentDto intentDto) {
        if (intentDto == null) {
            throw new IllegalArgumentException("NotificationChannel intent is required");
        }
        if (intentDto.getId() != null) {
            return notificationIntentRepository.findById(intentDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("NotificationIntent not found"));
        }
        return notificationIntentRepository.save(notificationChannelMapper.toEntity(intentDto));
    }

    private NotificationEndpoint resolveEndpoint(NotificationEndpointDto endpointDto, Receiver defaultReceiver) {
        if (endpointDto == null) {
            throw new IllegalArgumentException("NotificationChannel endpoint is required");
        }
        if (endpointDto.getId() != null) {
            return notificationEndpointRepository.findById(endpointDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("NotificationEndpoint not found"));
        }

        var receiver = defaultReceiver;
        if (receiver == null) {
            var receiverDto = endpointDto.getReceiver();
            if (receiverDto == null) {
                throw new IllegalArgumentException("NotificationEndpoint receiver is required");
            }
            if (receiverDto.getId() != null) {
                receiver = receiverRepository.findById(receiverDto.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
            } else if (receiverDto.getUserId() != null) {
                receiver = receiverRepository.findByUserId(receiverDto.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
            } else {
                throw new IllegalArgumentException("NotificationEndpoint receiver id or userId is required");
            }
        }

        return notificationEndpointRepository.save(NotificationEndpoint.builder()
                .receiver(receiver)
                .token(endpointDto.getToken())
                .type(endpointDto.getType())
                .build());
    }
}