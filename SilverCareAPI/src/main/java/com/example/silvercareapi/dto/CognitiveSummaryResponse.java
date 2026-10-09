package com.example.silvercareapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 认知训练汇总：老人端「我的训练」概览 + 子女端了解老人训练参与度。
 */
@Data
public class CognitiveSummaryResponse {

    /** 累计训练局数 */
    private long totalSessions;

    /** 今日训练局数 */
    private long todaySessions;

    /** 最近一次训练时间（ISO 字符串，无记录时为 null） */
    private String lastPlayedAt;

    /** 各游戏最佳成绩 */
    private List<GameBest> games;

    public CognitiveSummaryResponse(long totalSessions, long todaySessions, String lastPlayedAt, List<GameBest> games) {
        this.totalSessions = totalSessions;
        this.todaySessions = todaySessions;
        this.lastPlayedAt = lastPlayedAt;
        this.games = games;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GameBest {
        private String gameType;
        private Integer bestScore;
        private Integer maxScore;
        private long sessions;
    }
}
