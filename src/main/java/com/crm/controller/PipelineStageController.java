package com.crm.controller;

import com.crm.entity.PipelineStage;
import com.crm.service.PipelineStageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stages")
public class PipelineStageController {

    @Autowired
    private PipelineStageService stageService;

    @GetMapping
    public ResponseEntity<List<PipelineStage>> getAll() {
        return ResponseEntity.ok(stageService.findAllOrdered());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PipelineStage> getById(@PathVariable Long id) {
        return ResponseEntity.ok(stageService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PipelineStage> create(@RequestBody PipelineStage stage) {
        return ResponseEntity.ok(stageService.create(stage));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PipelineStage> update(@PathVariable Long id, @RequestBody PipelineStage stage) {
        return ResponseEntity.ok(stageService.update(id, stage));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        stageService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Stage deleted"));
    }

    @PutMapping("/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> reorder(@RequestBody List<Long> stageIds) {
        stageService.reorder(stageIds);
        return ResponseEntity.ok(Map.of("message", "Stages reordered"));
    }
}
