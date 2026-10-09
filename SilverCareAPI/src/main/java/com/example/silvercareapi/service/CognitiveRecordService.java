package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.CognitiveRecordRequest;
import com.example.silvercareapi.dto.CognitiveSummaryResponse;
import com.example.silvercareapi.entity.CognitiveRecord;
import com.example.silvercareapi.repository.CognitiveRecordRepository;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 认知训练（记忆配对 / 算数达人 / 数字记忆）记录服务。
 * 纯本地小游戏已可离线玩，本服务只负责把成绩落库，供老人端查看历史、子女端了解参与度。
 */
@Service
public class CognitiveRecordService {

    /** 支持的游戏类型 */
    public static final List<String> GAME_TYPES = Arrays.asList("MEMORY", "ARITHMETIC", "DIGIT");

    private final CognitiveRecordRepository repository;

    public CognitiveRecordService(CognitiveRecordRepository repository) {
        this.repository = repository;
    }

    /**
     * 记录一局训练。归属老人解析优先级：body elderUserId → 当前登录用户。
     */
    public CognitiveRecord record(CognitiveRecordRequest request) {
        String gameType = request.getGameType() == null ? "" : request.getGameType().trim().toUpperCase();
        if (!GAME_TYPES.contains(gameType)) {
            throw new IllegalArgumentException("不支持的游戏类型：" + request.getGameType());
        }

        Long elderUserId = request.getElderUserId();
        if (elderUserId == null) {
            elderUserId = CurrentUserContext.getUserId();
        }
        if (elderUserId == null) {
            throw new IllegalArgumentException("无法确定训练归属老人，请传入 elderUserId 或携带 X-User-Id");
        }

        CognitiveRecord record = new CognitiveRecord();
        record.setElderUserId(elderUserId);
        record.setGameType(gameType);
        record.setScore(clamp(request.getScore()));
        record.setMaxScore(clamp(request.getMaxScore()));
        record.setDurationSeconds(clamp(request.getDurationSeconds()));
        return repository.save(record);
    }

    /** 训练历史（新的在前），limit<=0 时返回全部 */
    public List<CognitiveRecord> getRecords(Long elderUserId, int limit) {
        if (elderUserId == null) {
            elderUserId = CurrentUserContext.getUserId();
        }
        if (elderUserId == null) {
            throw new IllegalArgumentException("缺少 elderId，且当前请求未携带 X-User-Id");
        }
        List<CognitiveRecord> all = repository.findByElderUserIdOrderByCreatedAtDesc(elderUserId);
        if (limit > 0 && all.size() > limit) {
            return new ArrayList<>(all.subList(0, limit));
        }
        return all;
    }

    /** 训练汇总：总局数 / 今日局数 / 各游戏最佳成绩 / 最近训练时间 */
    public CognitiveSummaryResponse summary(Long elderUserId) {
        if (elderUserId == null) {
            elderUserId = CurrentUserContext.getUserId();
        }
        if (elderUserId == null) {
            throw new IllegalArgumentException("缺少 elderId，且当前请求未携带 X-User-Id");
        }

        long total = repository.countByElderUserId(elderUserId);
        long today = repository.countByElderUserIdAndCreatedAtAfter(elderUserId, LocalDate.now().atStartOfDay());

        CognitiveRecord latest = repository.findFirstByElderUserIdOrderByCreatedAtDesc(elderUserId);
        String lastPlayedAt = latest == null
                ? null
                : latest.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        List<CognitiveSummaryResponse.GameBest> games = new ArrayList<>();
        for (String type : GAME_TYPES) {
            long sessions = repository.countByElderUserIdAndGameType(elderUserId, type);
            CognitiveRecord best = repository
                    .findFirstByElderUserIdAndGameTypeOrderByScoreDescDurationSecondsAsc(elderUserId, type);
            games.add(new CognitiveSummaryResponse.GameBest(
                    type,
                    best == null ? null : best.getScore(),
                    best == null ? null : best.getMaxScore(),
                    sessions
            ));
        }

        return new CognitiveSummaryResponse(total, today, lastPlayedAt, games);
    }

    private Integer clamp(Integer value) {
        if (value == null || value < 0) {
            return 0;
        }
        // 上限兜底，避免异常数据污染统计
        return Math.min(value, 100000);
    }
}
