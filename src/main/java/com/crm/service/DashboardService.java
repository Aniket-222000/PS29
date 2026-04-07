package com.crm.service;

import com.crm.dto.ActivityDTO;
import com.crm.dto.DashboardStats;
import com.crm.entity.PipelineStage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private ContactService contactService;

    @Autowired
    private DealService dealService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private PipelineStageService stageService;

    public DashboardStats getStats(Long userId) {
        DashboardStats stats = new DashboardStats();
        stats.setTotalContacts(contactService.count());
        stats.setTotalDeals(dealService.count());
        stats.setTotalPipelineValue(dealService.totalPipelineValue());
        stats.setTotalActivities(activityService.count());
        stats.setPendingReminders(reminderService.countPendingByUser(userId));
        stats.setOverdueReminders(reminderService.countOverdueByUser(userId));

        // Deals by stage
        List<PipelineStage> stages = stageService.findAllOrdered();
        List<DashboardStats.StageStat> stageStats = new ArrayList<>();
        for (PipelineStage stage : stages) {
            DashboardStats.StageStat stageStat = new DashboardStats.StageStat();
            stageStat.setStageId(stage.getId());
            stageStat.setStageName(stage.getName());
            stageStat.setStageColor(stage.getColor());
            stageStat.setDealCount(dealService.countByStage(stage.getId()));
            stageStat.setTotalValue(dealService.sumValueByStage(stage.getId()));
            stageStats.add(stageStat);
        }
        stats.setDealsByStage(stageStats);

        // Recent activities
        stats.setRecentActivities(activityService.findRecent());

        return stats;
    }
}
