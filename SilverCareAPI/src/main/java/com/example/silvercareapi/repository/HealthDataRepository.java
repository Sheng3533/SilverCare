package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.HealthData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthDataRepository extends JpaRepository<HealthData, Long> {
    List<HealthData> findByElderUserIdOrderByRecordedAtDesc(Long elderUserId);
}
