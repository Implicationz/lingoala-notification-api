package com.lingosphinx.notification.repository;

import com.lingosphinx.notification.domain.NotificationIntent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationIntentRepository extends JpaRepository<NotificationIntent, Long> {
    Optional<NotificationIntent> findByKey(String key);
}
