package com.crm.controller;

import com.crm.dto.ContactDTO;
import com.crm.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    @Autowired
    private ContactService contactService;

    @GetMapping
    public ResponseEntity<List<ContactDTO>> getAll() {
        return ResponseEntity.ok(contactService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.toDTO(contactService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ContactDTO> create(@RequestBody ContactDTO dto, Authentication auth) {
        return ResponseEntity.ok(contactService.toDTO(contactService.create(dto, auth.getName())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactDTO> update(@PathVariable Long id, @RequestBody ContactDTO dto) {
        return ResponseEntity.ok(contactService.toDTO(contactService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        contactService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Contact deleted"));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ContactDTO>> search(@RequestParam String q) {
        return ResponseEntity.ok(contactService.search(q));
    }
}
