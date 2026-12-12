package com.lingosphinx.notification.mapper;

import com.lingosphinx.notification.domain.NotificationChannel;
import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.NotificationIntent;
import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.NotificationChannelDto;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.NotificationIntentDto;
import com.lingosphinx.notification.dto.ReceiverDto;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface NotificationEndpointMapper {

    NotificationEndpointDto toDto(NotificationEndpoint entity);
    @BeanMapping(builder = @Builder(disableBuilder = true))
    NotificationEndpoint toEntity(NotificationEndpointDto dto);

    @AfterMapping
    default void linkChannels(@MappingTarget NotificationEndpoint endpoint) {
        endpoint.linkChannels();
    }

    @Mapping(target = "endpoint", ignore = true)
    NotificationChannelDto toDto(NotificationChannel entity);
    @Mapping(target = "endpoint", ignore = true)
    NotificationChannel toEntity(NotificationChannelDto dto);

    @Mapping(target = "endpoints", ignore = true)
    ReceiverDto toDto(Receiver entity);
    @Mapping(target = "endpoints", ignore = true)
    Receiver toEntity(ReceiverDto dto);

}