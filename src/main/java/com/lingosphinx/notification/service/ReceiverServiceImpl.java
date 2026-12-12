package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.ReceiverDto;
import com.lingosphinx.notification.exception.ResourceNotFoundException;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
import com.lingosphinx.notification.repository.ReceiverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReceiverServiceImpl implements ReceiverService {

    private final ReceiverRepository receiverRepository;
    private final NotificationChannelMapper mapper;
    private final UserService userService;

    @Override
    public ReceiverDto create(ReceiverDto dto) {
        var receiver = Receiver.builder().userId(dto.getUserId()).build();
        return mapper.toDto(receiverRepository.save(receiver));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReceiverDto> findUnique(ReceiverDto dto) {
        return receiverRepository.findByUserId(dto.getUserId()).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiverDto readById(Long id) {
        return receiverRepository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceiverDto> readAll() {
        return receiverRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    public ReceiverDto update(Long id, ReceiverDto dto) {
        var receiver = receiverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
        receiver.setUserId(dto.getUserId());
        return mapper.toDto(receiverRepository.save(receiver));
    }

    @Override
    public void delete(Long id) {
        if (!receiverRepository.existsById(id)) {
            throw new ResourceNotFoundException("Receiver not found");
        }
        receiverRepository.deleteById(id);
    }

    @Override
    public Receiver createCurrentReceiver() {
        var userId = userService.getCurrentUserId();
        return receiverRepository.findByUserId(userId)
                .orElseGet(() -> receiverRepository.save(Receiver.builder().userId(userId).build()));
    }
}
