package com.crm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private long totalContacts;
    private long totalDeals;
    private BigDecimal totalPipelineValue;
    private long totalActivities;
    private long pendingReminders;
    private long overdueReminders;
    private List<StageStat> dealsByStage;
    private List<ActivityDTO> recentActivities;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageStat {
        private Long stageId;
        private String stageName;
        private String stageColor;
        private long dealCount;
        private BigDecimal totalValue;
    }
}
