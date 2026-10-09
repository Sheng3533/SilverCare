package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.ElderProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ElderProfileRepository extends JpaRepository<ElderProfile, Long> {
    Optional<ElderProfile> findByUserId(Long userId);
}
