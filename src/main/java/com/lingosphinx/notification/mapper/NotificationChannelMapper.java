package com.lingosphinx.notification.mapper;

import com.lingosphinx.notification.domain.NotificationChannel;
import com.lingosphinx.notification.domain.NotificationIntent;
import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.NotificationIntentDto;
import com.lingosphinx.notification.dto.NotificationChannelDto;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.ReceiverDto;
import org.mapstruct.Mapper;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationChannelMapper {
    NotificationChannelDto toDto(NotificationChannel entity);
    NotificationChannel toEntity(NotificationChannelDto dto);

    NotificationIntentDto toDto(NotificationIntent entity);
    NotificationIntent toEntity(NotificationIntentDto dto);

    @Mapping(target = "receiver", ignore = true)
    @Mapping(target = "channels", ignore = true)
    NotificationEndpointDto toDto(NotificationEndpoint entity);
    @Mapping(target = "receiver", ignore = true)
    @Mapping(target = "channels", ignore = true)
    NotificationEndpoint toEntity(NotificationEndpointDto dto);

    ReceiverDto toDto(Receiver entity);
    Receiver toEntity(ReceiverDto dto);

    void toEntityFromDto(NotificationChannelDto dto, @MappingTarget NotificationChannel entity);
}