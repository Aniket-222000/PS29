package com.crm.controller;

import com.crm.dto.NotificationDTO;
import com.crm.entity.User;
import com.crm.service.NotificationService;
import com.crm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getAll(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(notificationService.findByUser(user.getId()));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationDTO>> getUnread(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(notificationService.findUnreadByUser(user.getId()));
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        return ResponseEntity.ok(Map.of("count", notificationService.countUnread(user.getId())));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationDTO> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.toDTO(notificationService.markAsRead(id)));
    }

    @PutMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }
}
