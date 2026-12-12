package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.ReceiverDto;
import com.lingosphinx.notification.exception.ResourceNotFoundException;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
import com.lingosphinx.notification.mapper.NotificationEndpointMapper;
import com.lingosphinx.notification.repository.NotificationEndpointRepository;
import com.lingosphinx.notification.repository.NotificationIntentRepository;
import com.lingosphinx.notification.repository.ReceiverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationEndpointServiceImpl implements NotificationEndpointService {

    private final NotificationEndpointRepository endpointRepository;
    private final NotificationIntentRepository intentRepository;
    private final ReceiverRepository receiverRepository;
    private final ReceiverService receiverService;
    private final NotificationEndpointMapper mapper;

    @Override
    public NotificationEndpointDto create(NotificationEndpointDto dto) {
        var endpoint = mapper.toEntity(dto);
        endpoint.setReceiver(receiverService.createCurrentReceiver());
        var savedEndpoint = endpointRepository.save(endpoint);
        log.info("NotificationEndpoint created successfully: id={}, channels={}",
                savedEndpoint.getId(), savedEndpoint.getChannels().size());
        return toDto(savedEndpoint);
    }

    @Override
    public Optional<NotificationEndpointDto> findUnique(NotificationEndpointDto dto) {
        var receiver = receiverService.createCurrentReceiver();
        var endpoint = endpointRepository.findByReceiver_IdAndTokenAndType(receiver.getId(), dto.getToken(), dto.getType());
        endpoint.ifPresent(found -> log.info("NotificationEndpoint found: id={}", found.getId()));
        return endpoint.map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationEndpointDto readById(Long id) {
        var endpoint = endpointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationEndpoint not found"));
        log.info("NotificationEndpoint read successfully: id={}", id);
        return toDto(endpoint);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationEndpointDto> readAll() {
        var result = endpointRepository.findAll().stream().map(this::toDto).toList();
        log.info("All notificationEndpoints read successfully, count={}", result.size());
        return result;
    }

    @Override
    public NotificationEndpointDto update(Long id, NotificationEndpointDto dto) {
        var endpoint = endpointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationEndpoint not found"));
        endpoint.setReceiver(resolveReceiver(dto.getReceiver()));
        endpoint.setToken(dto.getToken());
        endpoint.setType(dto.getType());
        var savedEndpoint = endpointRepository.save(endpoint);
        log.info("NotificationEndpoint updated successfully: id={}", savedEndpoint.getId());
        return toDto(savedEndpoint);
    }

    @Override
    public void delete(Long id) {
        if (!endpointRepository.existsById(id)) {
            throw new ResourceNotFoundException("NotificationEndpoint not found");
        }
        endpointRepository.deleteById(id);
        log.info("NotificationEndpoint deleted successfully: id={}", id);
    }

    private Receiver resolveReceiver(ReceiverDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("NotificationEndpoint receiver is required");
        }
        if (dto.getId() != null) {
            return receiverRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
        }
        if (dto.getUserId() != null) {
            return receiverRepository.findByUserId(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
        }
        throw new IllegalArgumentException("NotificationEndpoint receiver id or userId is required");
    }

    private NotificationEndpointDto toDto(NotificationEndpoint endpoint) {
        var dto = mapper.toDto(endpoint);
        dto.setReceiver(ReceiverDto.builder()
                .id(endpoint.getReceiver().getId())
                .userId(endpoint.getReceiver().getUserId())
                .build());
        return dto;
    }
}
