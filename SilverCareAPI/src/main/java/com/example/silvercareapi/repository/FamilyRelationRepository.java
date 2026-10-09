package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.FamilyRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FamilyRelationRepository extends JpaRepository<FamilyRelation, Long> {
    List<FamilyRelation> findByChildUserId(Long childUserId);
    List<FamilyRelation> findByElderUserId(Long elderUserId);
}
