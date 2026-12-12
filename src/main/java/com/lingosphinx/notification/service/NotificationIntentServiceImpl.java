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
        return mapper.toDto(intentRepository.save(mapper.toEntity(dto)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NotificationIntentDto> findUnique(NotificationIntentDto dto) {
        return intentRepository.findByKey(dto.getKey()).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationIntentDto readById(Long id) {
        return intentRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationIntent not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationIntentDto> readAll() {
        return intentRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    public NotificationIntentDto update(Long id, NotificationIntentDto dto) {
        var intent = intentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NotificationIntent not found"));
        intent.setKey(dto.getKey());
        intent.setName(dto.getName());
        return mapper.toDto(intentRepository.save(intent));
    }

    @Override
    public void delete(Long id) {
        if (!intentRepository.existsById(id)) {
            throw new ResourceNotFoundException("NotificationIntent not found");
        }
        intentRepository.deleteById(id);
    }
}
