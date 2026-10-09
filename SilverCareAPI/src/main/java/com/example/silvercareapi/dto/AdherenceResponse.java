package com.example.silvercareapi.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class AdherenceResponse {

    private Integer totalDoses;
    private Integer takenDoses;
    private Integer missedDoses;
    /** 依从率百分比，0~100；无记录时为 null（前端显示「—」而非假 0） */
    private Double adherenceRate;
    private List<DailyAdherence> daily = new ArrayList<>();

    @Data
    public static class DailyAdherence {
        private LocalDate date;
        private Integer taken;
        private Integer missed;

        public DailyAdherence() {}

        public DailyAdherence(LocalDate date, Integer taken, Integer missed) {
            this.date = date;
            this.taken = taken;
            this.missed = missed;
        }
    }
}
