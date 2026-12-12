package com.lingosphinx.notification.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "notification_endpoint_receiver_token_type_key",
        columnNames = {"receiver_id", "token", "type"}
))
public class NotificationEndpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(optional = false)
    private Receiver receiver;

    @Column(nullable = false)
    private String token;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannelType type = NotificationChannelType.FCM;

    @Builder.Default
    @OneToMany(mappedBy = "endpoint", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NotificationChannel> channels = new ArrayList<>();

    public void linkChannels() {
        if (channels != null) {
            channels.forEach(channel -> channel.setEndpoint(this));
        }
    }
}
