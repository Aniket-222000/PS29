package com.crm.controller;

import com.crm.dto.DealDTO;
import com.crm.dto.StageUpdateRequest;
import com.crm.service.DealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    @Autowired
    private DealService dealService;

    @GetMapping
    public ResponseEntity<List<DealDTO>> getAll() {
        return ResponseEntity.ok(dealService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DealDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(dealService.toDTO(dealService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<DealDTO> create(@RequestBody DealDTO dto, Authentication auth) {
        return ResponseEntity.ok(dealService.toDTO(dealService.create(dto, auth.getName())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DealDTO> update(@PathVariable Long id, @RequestBody DealDTO dto) {
        return ResponseEntity.ok(dealService.toDTO(dealService.update(id, dto)));
    }

    @PutMapping("/{id}/stage")
    public ResponseEntity<DealDTO> updateStage(@PathVariable Long id, @RequestBody StageUpdateRequest request, Authentication auth) {
        return ResponseEntity.ok(dealService.toDTO(dealService.updateStage(id, request.getStageId(), auth.getName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        dealService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Deal deleted"));
    }

    @GetMapping("/pipeline")
    public ResponseEntity<List<DealDTO>> getByStage(@RequestParam Long stageId) {
        return ResponseEntity.ok(dealService.findByStage(stageId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DealDTO>> search(@RequestParam String q) {
        return ResponseEntity.ok(dealService.search(q));
    }
}
