package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.CognitiveRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CognitiveRecordRepository extends JpaRepository<CognitiveRecord, Long> {

    List<CognitiveRecord> findByElderUserIdOrderByCreatedAtDesc(Long elderUserId);

    long countByElderUserId(Long elderUserId);

    long countByElderUserIdAndCreatedAtAfter(Long elderUserId, LocalDateTime time);

    long countByElderUserIdAndGameType(Long elderUserId, String gameType);

    CognitiveRecord findFirstByElderUserIdOrderByCreatedAtDesc(Long elderUserId);

    /** 某游戏的历史最佳（得分优先，同分则用时更短者优先） */
    CognitiveRecord findFirstByElderUserIdAndGameTypeOrderByScoreDescDurationSecondsAsc(Long elderUserId, String gameType);
}
