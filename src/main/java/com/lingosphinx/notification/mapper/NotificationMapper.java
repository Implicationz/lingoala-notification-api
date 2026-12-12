package com.lingosphinx.notification.mapper;

import com.lingosphinx.notification.domain.Notification;
import com.lingosphinx.notification.domain.NotificationChannel;
import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.NotificationJob;
import com.lingosphinx.notification.dto.NotificationChannelDto;
import com.lingosphinx.notification.dto.NotificationDto;
import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.dto.NotificationJobDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationDto toDto(Notification entity);
    Notification toEntity(NotificationDto dto);

    @Mapping(target = "notification", ignore = true)
    NotificationJobDto toDto(NotificationJob entity);
    @Mapping(target = "notification", ignore = true)
    NotificationJob toEntity(NotificationJobDto dto);

    @Mapping(target = "receiver", ignore = true)
    @Mapping(target = "channels", ignore = true)
    NotificationEndpointDto toDto(NotificationEndpoint entity);

    @Mapping(target = "receiver", ignore = true)
    @Mapping(target = "channels", ignore = true)
    NotificationEndpoint toEntity(NotificationEndpointDto dto);

    @Mapping(target = "intent", ignore = true)
    @Mapping(target = "receiver", ignore = true)
    void toEntityFromDto(NotificationDto dto, @MappingTarget Notification entity);
}