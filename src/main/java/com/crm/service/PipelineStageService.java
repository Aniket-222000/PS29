package com.crm.service;

import com.crm.entity.PipelineStage;
import com.crm.repository.PipelineStageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PipelineStageService {

    @Autowired
    private PipelineStageRepository stageRepository;

    public List<PipelineStage> findAllOrdered() {
        return stageRepository.findAllByOrderByDisplayOrderAsc();
    }

    public PipelineStage findById(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pipeline stage not found"));
    }

    public PipelineStage create(PipelineStage stage) {
        return stageRepository.save(stage);
    }

    public PipelineStage update(Long id, PipelineStage updatedStage) {
        PipelineStage stage = findById(id);
        stage.setName(updatedStage.getName());
        stage.setColor(updatedStage.getColor());
        stage.setDescription(updatedStage.getDescription());
        if (updatedStage.getDisplayOrder() != null) {
            stage.setDisplayOrder(updatedStage.getDisplayOrder());
        }
        return stageRepository.save(stage);
    }

    public void delete(Long id) {
        stageRepository.deleteById(id);
    }

    public void reorder(List<Long> stageIds) {
        for (int i = 0; i < stageIds.size(); i++) {
            PipelineStage stage = findById(stageIds.get(i));
            stage.setDisplayOrder(i + 1);
            stageRepository.save(stage);
        }
    }
}
