package com.lingosphinx.notification.domain;

import jakarta.persistence.*;
import lombok.*;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "notification_channel_intent_endpoint_key",
        columnNames = {"intent_id", "endpoint_id"}
))
public class NotificationChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(optional = false)
    private NotificationIntent intent;

    @ManyToOne(optional = false)
    private NotificationEndpoint endpoint;

    @Builder.Default
    @Column(nullable = false)
    private NotificationChannelStatus status = NotificationChannelStatus.ACTIVE;
}