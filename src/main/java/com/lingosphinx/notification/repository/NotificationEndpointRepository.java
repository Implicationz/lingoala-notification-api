package com.lingosphinx.notification.repository;

import com.lingosphinx.notification.domain.NotificationEndpoint;
import com.lingosphinx.notification.domain.NotificationChannelType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationEndpointRepository extends JpaRepository<NotificationEndpoint, Long> {
    Optional<NotificationEndpoint> findByReceiver_IdAndTokenAndType(
            Long receiverId, String token, NotificationChannelType type);
}
