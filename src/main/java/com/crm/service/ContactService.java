package com.crm.service;

import com.crm.dto.ContactDTO;
import com.crm.entity.Contact;
import com.crm.entity.User;
import com.crm.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContactService {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserService userService;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Contact create(ContactDTO dto, String username) {
        User owner = userService.findByUsername(username);
        Contact contact = Contact.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .company(dto.getCompany())
                .address(dto.getAddress())
                .notes(dto.getNotes())
                .owner(owner)
                .build();
        return contactRepository.save(contact);
    }

    public Contact update(Long id, ContactDTO dto) {
        Contact contact = findById(id);
        contact.setFirstName(dto.getFirstName());
        contact.setLastName(dto.getLastName());
        contact.setEmail(dto.getEmail());
        contact.setPhone(dto.getPhone());
        contact.setCompany(dto.getCompany());
        contact.setAddress(dto.getAddress());
        contact.setNotes(dto.getNotes());
        return contactRepository.save(contact);
    }

    public Contact findById(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));
    }

    public List<ContactDTO> findAll() {
        return contactRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<ContactDTO> search(String query) {
        return contactRepository.search(query).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void delete(Long id) {
        contactRepository.deleteById(id);
    }

    public long count() {
        return contactRepository.count();
    }

    public ContactDTO toDTO(Contact contact) {
        ContactDTO dto = new ContactDTO();
        dto.setId(contact.getId());
        dto.setFirstName(contact.getFirstName());
        dto.setLastName(contact.getLastName());
        dto.setEmail(contact.getEmail());
        dto.setPhone(contact.getPhone());
        dto.setCompany(contact.getCompany());
        dto.setAddress(contact.getAddress());
        dto.setNotes(contact.getNotes());
        if (contact.getOwner() != null) {
            dto.setOwnerId(contact.getOwner().getId());
            dto.setOwnerName(contact.getOwner().getFullName());
        }
        if (contact.getCreatedAt() != null)
            dto.setCreatedAt(contact.getCreatedAt().format(formatter));
        if (contact.getUpdatedAt() != null)
            dto.setUpdatedAt(contact.getUpdatedAt().format(formatter));
        return dto;
    }
}
