package com.lingosphinx.notification.mapper;

import com.lingosphinx.notification.domain.NotificationChannel;
import com.lingosphinx.notification.domain.NotificationChannelStatus;
import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.NotificationIntent;
import com.lingosphinx.notification.dto.NotificationChannelDto;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.NotificationIntentDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationChannelMapperTest {

    private final NotificationChannelMapper mapper = Mappers.getMapper(NotificationChannelMapper.class);

    @Test
    void endpointMappingIncludesChannelsWithoutRecursiveEndpoint() {
        var endpoint = NotificationEndpoint.builder().id(1L).token("token").build();
        var channel = NotificationChannel.builder()
                .id(2L)
                .endpoint(endpoint)
                .intent(NotificationIntent.builder().id(3L).key("intent").name("Intent").build())
                .status(NotificationChannelStatus.ACTIVE)
                .build();
        endpoint.getChannels().add(channel);

        var dto = mapper.toDto(endpoint);

        assertEquals(1, dto.getChannels().size());
        assertEquals(3L, dto.getChannels().get(0).getIntent().getId());
        assertNull(dto.getChannels().get(0).getEndpoint());
    }

    @Test
    void endpointMappingIncludesInputChannelsWithoutNestedEndpoint() {
        var dto = NotificationEndpointDto.builder()
                .token("token")
                .channels(new ArrayList<>(List.of(NotificationChannelDto.builder()
                        .intent(NotificationIntentDto.builder().id(3L).build())
                        .status(NotificationChannelStatus.ACTIVE)
                        .build())))
                .build();

        var endpoint = mapper.toEntity(dto);

        assertEquals(1, endpoint.getChannels().size());
        assertEquals(3L, endpoint.getChannels().get(0).getIntent().getId());
        assertEquals(NotificationChannelStatus.ACTIVE, endpoint.getChannels().get(0).getStatus());
        assertNull(endpoint.getChannels().get(0).getEndpoint());
    }
}
