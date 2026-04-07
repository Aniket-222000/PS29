package com.crm.controller;

import com.crm.dto.ActivityDTO;
import com.crm.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping
    public ResponseEntity<List<ActivityDTO>> getAll() {
        return ResponseEntity.ok(activityService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(activityService.toDTO(activityService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ActivityDTO> create(@RequestBody ActivityDTO dto, Authentication auth) {
        return ResponseEntity.ok(activityService.toDTO(activityService.create(dto, auth.getName())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActivityDTO> update(@PathVariable Long id, @RequestBody ActivityDTO dto) {
        return ResponseEntity.ok(activityService.toDTO(activityService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        activityService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Activity deleted"));
    }

    @GetMapping("/contact/{contactId}")
    public ResponseEntity<List<ActivityDTO>> getByContact(@PathVariable Long contactId) {
        return ResponseEntity.ok(activityService.findByContact(contactId));
    }

    @GetMapping("/deal/{dealId}")
    public ResponseEntity<List<ActivityDTO>> getByDeal(@PathVariable Long dealId) {
        return ResponseEntity.ok(activityService.findByDeal(dealId));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ActivityDTO>> getRecent() {
        return ResponseEntity.ok(activityService.findRecent());
    }
}
