package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
import com.lingosphinx.notification.repository.ReceiverRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReceiverServiceImplTest {

    @Mock
    private ReceiverRepository receiverRepository;
    @Mock
    private NotificationChannelMapper mapper;
    @Mock
    private UserService userService;
    @InjectMocks
    private ReceiverServiceImpl service;

    @Test
    void currentReceiverReturnsExistingReceiver() {
        var userId = UUID.randomUUID();
        var receiver = Receiver.builder().id(1L).userId(userId).build();
        when(userService.getCurrentUserId()).thenReturn(userId);
        when(receiverRepository.findByUserId(userId)).thenReturn(Optional.of(receiver));

        assertSame(receiver, service.createCurrentReceiver());
        verify(receiverRepository, never()).save(any());
    }

    @Test
    void currentReceiverCreatesMissingReceiver() {
        var userId = UUID.randomUUID();
        when(userService.getCurrentUserId()).thenReturn(userId);
        when(receiverRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(receiverRepository.save(any(Receiver.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var receiver = service.createCurrentReceiver();

        var captor = ArgumentCaptor.forClass(Receiver.class);
        verify(receiverRepository).save(captor.capture());
        assertSame(receiver, captor.getValue());
        assertEquals(userId, receiver.getUserId());
    }
}
