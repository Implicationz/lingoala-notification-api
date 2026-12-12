package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.ReceiverDto;
import com.lingosphinx.notification.exception.ResourceNotFoundException;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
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
    private final NotificationChannelMapper mapper;

    @Override
    public NotificationEndpointDto create(NotificationEndpointDto dto) {
        var endpoint = mapper.toEntity(dto);
        endpoint.setReceiver(receiverService.createCurrentReceiver());
        return toDto(endpointRepository.save(endpoint));
    }

    @Override
    public Optional<NotificationEndpointDto> findUnique(NotificationEndpointDto dto) {
        var receiver = receiverService.createCurrentReceiver();
        return endpointRepository.findByReceiver_IdAndTokenAndType(receiver.getId(), dto.getToken(), dto.getType())
                .map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationEndpointDto readById(Long id) {
        return endpointRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationEndpoint not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationEndpointDto> readAll() {
        return endpointRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public NotificationEndpointDto update(Long id, NotificationEndpointDto dto) {
        var endpoint = endpointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationEndpoint not found"));
        endpoint.setReceiver(resolveReceiver(dto.getReceiver()));
        endpoint.setToken(dto.getToken());
        endpoint.setType(dto.getType());
        return toDto(endpointRepository.save(endpoint));
    }

    @Override
    public void delete(Long id) {
        if (!endpointRepository.existsById(id)) {
            throw new ResourceNotFoundException("NotificationEndpoint not found");
        }
        endpointRepository.deleteById(id);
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
