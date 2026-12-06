package com.hostelease.config;

import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.User;
import com.hostelease.enums.*;
import com.hostelease.repository.UserRepository;
import com.hostelease.service.ComplaintService;
import org.slf4j.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** DEVELOPMENT ONLY. Enabled with APP_SEED_ENABLED=true. Creates demo users and sample complaints once. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    public static final String DEMO_PASSWORD = "Demo@12345";   // demo-only, documented in README
    private final UserRepository users; private final PasswordEncoder enc; private final ComplaintService svc;

    public DemoDataSeeder(UserRepository users, PasswordEncoder enc, ComplaintService svc) { this.users = users; this.enc = enc; this.svc = svc; }

    private User make(String name, String email, Role role, String room) {
        return users.findByEmailIgnoreCase(email).orElseGet(() -> {
            User u = new User(); u.fullName = name; u.email = email; u.role = role; u.roomNumber = room;
            u.passwordHash = enc.encode(DEMO_PASSWORD); return users.save(u);
        });
    }

    @Override
    public void run(String... args) {
        boolean first = users.findByEmailIgnoreCase("student@demo.hostelease.local").isEmpty();
        User student = make("Demo Student", "student@demo.hostelease.local", Role.STUDENT, "101");
        User warden = make("Demo Warden", "warden@demo.hostelease.local", Role.WARDEN, null);
        make("Demo Admin", "admin@demo.hostelease.local", Role.ADMIN, null);
        if (!first) return;

        String[][] samples = {
            {"Sparks from room socket", "There are sparks coming from the socket near my bed and I can see an exposed wire. Very dangerous.", "Electricity", "HIGH"},
            {"No water since morning", "There is no water in the washroom taps since morning and the tank seems empty.", "Water supply", "MEDIUM"},
            {"Stale food in mess", "The food served at dinner was stale and had a bad smell. Terrible quality.", "Food and mess", "MEDIUM"},
            {"Wi-Fi is very slow", "The wifi connection is very slow on the second floor, I cannot attend online classes.", "Wi-Fi and internet", "MEDIUM"},
            {"Corridor needs cleaning", "The corridor is dirty and garbage is not collected for two days.", "Cleanliness", "LOW"},
            {"Thanks for the quick fix", "Thank you, the maintenance team fixed my fan quickly. Great and helpful service.", "Room maintenance", "LOW"},
            {"Room inspection query", "Please let me know when the room inspection will happen this month.", "Other", "LOW"},
            {"वायरमधून ठिणग्या (Marathi)", "माझ्या खोलीत वायरमधून ठिणग्या येत आहेत, खूप धोकादायक आहे.", "Electricity", "MEDIUM"},
            {"मेस का खाना (Hindi)", "मेस का खाना बासी था और बदबू आ रही थी। बहुत खराब।", "Food and mess", "MEDIUM"},
            {"पाणी नाही (Marathi)", "आमच्या खोलीत सकाळपासून पाणी नाही.", "Water supply", "MEDIUM"}
        };
        long n = 0;
        for (String[] s : samples) {
            ComplaintDto c = svc.create(student, new ComplaintRequest(s[0], s[1], s[2], "Aryabhatta Hall", "101", s[3], n == 6));
            if (n == 5) {
                svc.changeStatus(c.id(), warden, new StatusRequest(ComplaintStatus.ACKNOWLEDGED, "Seen", null));
                svc.changeStatus(c.id(), warden, new StatusRequest(ComplaintStatus.IN_PROGRESS, "Technician assigned", null));
                svc.changeStatus(c.id(), warden, new StatusRequest(ComplaintStatus.RESOLVED, "Done", "Fan capacitor replaced."));
            } else if (n == 3) {
                svc.changeStatus(c.id(), warden, new StatusRequest(ComplaintStatus.ACKNOWLEDGED, "Looking into router coverage", null));
            }
            n++;
        }
        log.info("Demo data seeded (development only).");
    }
}
