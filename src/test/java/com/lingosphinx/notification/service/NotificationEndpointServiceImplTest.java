package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.NotificationChannelType;
import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.ReceiverDto;
import com.lingosphinx.notification.mapper.NotificationChannelMapper;
import com.lingosphinx.notification.repository.NotificationEndpointRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationEndpointServiceImplTest {

    @Mock
    private NotificationEndpointRepository endpointRepository;
    @Mock
    private ReceiverRepository receiverRepository;
    @Mock
    private ReceiverService receiverService;
    @Mock
    private NotificationChannelMapper mapper;
    @InjectMocks
    private NotificationEndpointServiceImpl service;

    @Test
    void createUsesCurrentReceiverInsteadOfSuppliedReceiver() {
        var receiver = Receiver.builder().id(1L).userId(UUID.randomUUID()).build();
        var dto = NotificationEndpointDto.builder()
                .receiver(ReceiverDto.builder().id(2L).build())
                .token("token").type(NotificationChannelType.FCM).build();
        when(receiverService.createCurrentReceiver()).thenReturn(receiver);
        when(endpointRepository.save(any(NotificationEndpoint.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toDto(any(NotificationEndpoint.class))).thenReturn(new NotificationEndpointDto());

        var result = service.create(dto);

        var captor = ArgumentCaptor.forClass(NotificationEndpoint.class);
        verify(endpointRepository).save(captor.capture());
        assertSame(receiver, captor.getValue().getReceiver());
        assertEquals(receiver.getId(), result.getReceiver().getId());
        assertEquals("token", captor.getValue().getToken());
        verifyNoInteractions(receiverRepository);
    }

    @Test
    void findUniqueUsesCurrentReceiverWhenNoReceiverSupplied() {
        var receiver = Receiver.builder().id(1L).userId(UUID.randomUUID()).build();
        var dto = NotificationEndpointDto.builder().token("token").type(NotificationChannelType.FCM).build();
        when(receiverService.createCurrentReceiver()).thenReturn(receiver);
        when(endpointRepository.findByReceiver_IdAndTokenAndType(1L, "token", NotificationChannelType.FCM))
                .thenReturn(Optional.empty());

        assertTrue(service.findUnique(dto).isEmpty());
        verify(receiverService).createCurrentReceiver();
        verifyNoInteractions(receiverRepository);
    }
}
