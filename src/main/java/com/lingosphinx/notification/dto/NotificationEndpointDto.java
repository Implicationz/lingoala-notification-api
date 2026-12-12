package com.lingosphinx.notification.dto;

import com.lingosphinx.notification.domain.NotificationChannelType;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NotificationEndpointDto {

    private Long id;
    private ReceiverDto receiver;
    private String token;
    @Builder.Default
    private NotificationChannelType type = NotificationChannelType.FCM;
    @Builder.Default
    private List<NotificationChannelDto> channels = new ArrayList<>();
}
