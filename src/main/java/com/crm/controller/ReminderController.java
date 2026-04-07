package com.crm.controller;

import com.crm.dto.ReminderDTO;
import com.crm.entity.User;
import com.crm.entity.enums.ReminderStatus;
import com.crm.service.ReminderService;
import com.crm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<ReminderDTO>> getAll(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(reminderService.findByUser(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReminderDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reminderService.toDTO(reminderService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ReminderDTO> create(@RequestBody ReminderDTO dto, Authentication auth) {
        return ResponseEntity.ok(reminderService.toDTO(reminderService.create(dto, auth.getName())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReminderDTO> update(@PathVariable Long id, @RequestBody ReminderDTO dto) {
        return ResponseEntity.ok(reminderService.toDTO(reminderService.update(id, dto)));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ReminderDTO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        ReminderStatus status = ReminderStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(reminderService.toDTO(reminderService.updateStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        reminderService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Reminder deleted"));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<ReminderDTO>> getUpcoming(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(reminderService.findUpcoming(user.getId()));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<ReminderDTO>> getOverdue(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(reminderService.findOverdue(user.getId()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ReminderDTO>> getPending(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(reminderService.findPendingByUser(user.getId()));
    }
}
