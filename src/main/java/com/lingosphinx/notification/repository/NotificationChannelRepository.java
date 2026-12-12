package com.lingosphinx.notification.repository;

import com.lingosphinx.notification.domain.NotificationChannel;
import com.lingosphinx.notification.domain.NotificationChannelStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, Long>, JpaSpecificationExecutor<NotificationChannel> {
    List<NotificationChannel> findAllByEndpoint_Receiver_IdAndIntent_IdAndStatus(
            Long receiverId, Long intentId, NotificationChannelStatus status);
}
