package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.MedicationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicationLogRepository extends JpaRepository<MedicationLog, Long> {

    List<MedicationLog> findByUserIdAndScheduledDateBetweenOrderByScheduledDateDesc(
        Long userId, LocalDate from, LocalDate to);

    List<MedicationLog> findByMedicationIdOrderByScheduledDateDesc(Long medicationId);

    Optional<MedicationLog> findByMedicationIdAndScheduledDate(Long medicationId, LocalDate scheduledDate);
}
