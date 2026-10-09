package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByElderUserIdOrderByVisitDateDesc(Long elderUserId);
}
