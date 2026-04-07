package com.crm.config;

import com.crm.entity.PipelineStage;
import com.crm.entity.User;
import com.crm.entity.enums.Role;
import com.crm.repository.PipelineStageRepository;
import com.crm.repository.UserRepository;
import com.crm.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private PipelineStageRepository stageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private com.crm.repository.DealRepository dealRepository;

    @Autowired
    private com.crm.repository.ActivityRepository activityRepository;

    @Autowired
    private com.crm.repository.ReminderRepository reminderRepository;

    @Override
    public void run(String... args) {
        // Seed default pipeline stages if empty, or remove duplicates if manual SQL was run
        java.util.List<PipelineStage> existingStages = stageRepository.findAll();
        if (existingStages.isEmpty()) {
            stageRepository.save(PipelineStage.builder().name("Lead").displayOrder(1).color("#8b5cf6").description("New lead or prospect").build());
            stageRepository.save(PipelineStage.builder().name("Qualified").displayOrder(2).color("#6366f1").description("Lead has been qualified").build());
            stageRepository.save(PipelineStage.builder().name("Proposal").displayOrder(3).color("#3b82f6").description("Proposal sent to prospect").build());
            stageRepository.save(PipelineStage.builder().name("Negotiation").displayOrder(4).color("#f59e0b").description("In negotiation phase").build());
            stageRepository.save(PipelineStage.builder().name("Closed Won").displayOrder(5).color("#10b981").description("Deal successfully closed").build());
            stageRepository.save(PipelineStage.builder().name("Closed Lost").displayOrder(6).color("#ef4444").description("Deal was lost").build());
        } else {
            // Deduplicate stages
            java.util.Map<String, PipelineStage> uniqueStages = new java.util.HashMap<>();
            for (PipelineStage stage : existingStages) {
                if (uniqueStages.containsKey(stage.getName())) {
                    PipelineStage original = uniqueStages.get(stage.getName());
                    // Remap deals to original stage
                    java.util.List<com.crm.entity.Deal> allDeals = dealRepository.findAll();
                    for (com.crm.entity.Deal d : allDeals) {
                        if (d.getStage() != null && d.getStage().getId().equals(stage.getId())) {
                            d.setStage(original);
                            dealRepository.save(d);
                        }
                    }
                    // Delete the duplicate stage
                    stageRepository.delete(stage);
                } else {
                    uniqueStages.put(stage.getName(), stage);
                }
            }
        }

        // Seed default admin user if no users exist
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@crm.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Admin")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        // Seed demo data for testing if no contacts exist
        if (contactRepository.count() == 0) {
            User demoUser = userRepository.findByUsername("admin").orElse(null);
            if (demoUser == null) return;

            // Seed Contacts
            com.crm.entity.Contact c1 = contactRepository.save(com.crm.entity.Contact.builder().firstName("John").lastName("Doe").email("john.doe@example.com").phone("555-0101").company("Tech Corp").owner(demoUser).build());
            com.crm.entity.Contact c2 = contactRepository.save(com.crm.entity.Contact.builder().firstName("Jane").lastName("Smith").email("jane.smith@example.com").phone("555-0102").company("Design Studio").owner(demoUser).build());
            com.crm.entity.Contact c3 = contactRepository.save(com.crm.entity.Contact.builder().firstName("Michael").lastName("Johnson").email("mj@example.com").phone("555-0103").company("Global Logistics").owner(demoUser).build());

            java.util.List<PipelineStage> stages = stageRepository.findAll();
            PipelineStage lead = stages.get(0);
            PipelineStage qualified = stages.get(1);
            PipelineStage closedWon = stages.get(4);

            // Seed Deals
            com.crm.entity.Deal d1 = dealRepository.save(com.crm.entity.Deal.builder().title("Website Redesign").value(new java.math.BigDecimal("15000")).contact(c2).owner(demoUser).stage(qualified).expectedCloseDate(java.time.LocalDate.now().plusDays(15)).build());
            com.crm.entity.Deal d2 = dealRepository.save(com.crm.entity.Deal.builder().title("Enterprise License").value(new java.math.BigDecimal("45000")).contact(c3).owner(demoUser).stage(lead).expectedCloseDate(java.time.LocalDate.now().plusDays(30)).build());
            com.crm.entity.Deal d3 = dealRepository.save(com.crm.entity.Deal.builder().title("Consulting Retainer").value(new java.math.BigDecimal("8000")).contact(c1).owner(demoUser).stage(closedWon).expectedCloseDate(java.time.LocalDate.now().minusDays(5)).build());

            // Seed Activities
            activityRepository.save(com.crm.entity.Activity.builder().type(com.crm.entity.enums.ActivityType.CALL).subject("Discovery Call").description("Discussed their pain points.").contact(c3).deal(d2).performedBy(demoUser).activityDate(java.time.LocalDateTime.now().minusDays(2)).build());
            activityRepository.save(com.crm.entity.Activity.builder().type(com.crm.entity.enums.ActivityType.MEETING).subject("Project Kickoff").description("Met with Jane to review timeline.").contact(c2).deal(d1).performedBy(demoUser).activityDate(java.time.LocalDateTime.now().minusHours(4)).build());

            // Seed Reminders
            reminderRepository.save(com.crm.entity.Reminder.builder().title("Follow up on license").type(com.crm.entity.enums.ReminderType.FOLLOW_UP).status(com.crm.entity.enums.ReminderStatus.PENDING).contact(c3).deal(d2).user(demoUser).dueDateTime(java.time.LocalDateTime.now().plusHours(2)).build());
            reminderRepository.save(com.crm.entity.Reminder.builder().title("Send contract to John").type(com.crm.entity.enums.ReminderType.EMAIL).status(com.crm.entity.enums.ReminderStatus.PENDING).contact(c1).deal(d3).user(demoUser).dueDateTime(java.time.LocalDateTime.now().minusDays(1)).build()); // OVERDUE
        }
    }
}
