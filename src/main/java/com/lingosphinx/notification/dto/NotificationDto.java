package com.lingosphinx.notification.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class NotificationDto {

    private Long id;
    private NotificationIntentDto intent;
    private ReceiverDto receiver;
    String title;
    String message;
    @Builder.Default
    private Map<String, String> data = new HashMap<>();
    private List<NotificationJobDto> jobs = new ArrayList<>();

}