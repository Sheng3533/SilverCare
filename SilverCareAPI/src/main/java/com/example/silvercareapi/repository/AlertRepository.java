package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByElderUserIdOrderByCreatedAtDesc(Long elderUserId);
    List<Alert> findByChildUserIdOrderByCreatedAtDesc(Long childUserId);

    /** 当前用户可见的告警：作为老人（elderUserId）或作为家属（childUserId）关联的告警 */
    List<Alert> findByElderUserIdOrChildUserIdOrderByCreatedAtDesc(Long elderUserId, Long childUserId);
    List<Alert> findByElderUserIdAndAlertTypeAndIsHandledFalseAndCreatedAtAfter(
            Long elderUserId, Alert.AlertType alertType, LocalDateTime after);
    long countByElderUserIdAndIsHandledFalse(Long elderUserId);
}
