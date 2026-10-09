package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.SafeZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SafeZoneRepository extends JpaRepository<SafeZone, Long> {
    List<SafeZone> findByElderUserId(Long elderUserId);
}
