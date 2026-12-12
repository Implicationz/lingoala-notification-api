package com.lingosphinx.notification.dto;

import com.lingosphinx.notification.domain.NotificationChannelStatus;
import lombok.*;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NotificationChannelDto {


    private Long id;
    private NotificationIntentDto intent;
    private NotificationEndpointDto endpoint;
    @Builder.Default
    private NotificationChannelStatus status = NotificationChannelStatus.ACTIVE;

}