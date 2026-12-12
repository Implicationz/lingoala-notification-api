package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.NotificationIntent;
import com.lingosphinx.notification.dto.NotificationIntentDto;
import com.lingosphinx.notification.exception.ResourceNotFoundException;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
import com.lingosphinx.notification.repository.NotificationIntentRepository;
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
public class NotificationIntentServiceImpl implements NotificationIntentService {

    private final NotificationIntentRepository intentRepository;
    private final NotificationChannelMapper mapper;

    @Override
    public NotificationIntentDto create(NotificationIntentDto dto) {
        var intent = intentRepository.save(mapper.toEntity(dto));
        log.info("NotificationIntent created successfully: id={}", intent.getId());
        return mapper.toDto(intent);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NotificationIntentDto> findUnique(NotificationIntentDto dto) {
        var intent = intentRepository.findByKey(dto.getKey());
        intent.ifPresent(found -> log.info("NotificationIntent found: id={}", found.getId()));
        return intent.map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationIntentDto readById(Long id) {
        var intent = intentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationIntent not found"));
        log.info("NotificationIntent read successfully: id={}", id);
        return mapper.toDto(intent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationIntentDto> readAll() {
        var result = intentRepository.findAll().stream().map(mapper::toDto).toList();
        log.info("All notificationIntents read successfully, count={}", result.size());
        return result;
    }

    @Override
    public NotificationIntentDto update(Long id, NotificationIntentDto dto) {
        var intent = intentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationIntent not found"));
        intent.setKey(dto.getKey());
        intent.setName(dto.getName());
        var savedIntent = intentRepository.save(intent);
        log.info("NotificationIntent updated successfully: id={}", savedIntent.getId());
        return mapper.toDto(savedIntent);
    }

    @Override
    public void delete(Long id) {
        if (!intentRepository.existsById(id)) {
            throw new ResourceNotFoundException("NotificationIntent not found");
        }
        intentRepository.deleteById(id);
        log.info("NotificationIntent deleted successfully: id={}", id);
    }
}
