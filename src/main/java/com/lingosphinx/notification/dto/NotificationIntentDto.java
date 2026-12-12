package com.lingosphinx.notification.dto;

import lombok.*;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NotificationIntentDto {

    private Long id;
    private String key;
    private String name;
}
