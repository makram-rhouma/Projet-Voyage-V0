package com.voyagesaffaires.config;

import com.voyagesaffaires.common.Role;
import com.voyagesaffaires.trips.Trip;
import com.voyagesaffaires.trips.TripPurpose;
import com.voyagesaffaires.trips.TripRepository;
import com.voyagesaffaires.users.Company;
import com.voyagesaffaires.users.CompanyRepository;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("dev")
public class DevDataLoader implements CommandLineRunner {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataLoader(CompanyRepository companyRepository, UserRepository userRepository, TripRepository tripRepository, PasswordEncoder passwordEncoder) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.tripRepository = tripRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;
        Company bee = new Company();
        bee.setName("BeeHive Entreprises");
        bee.setDomainActivity("IT Consulting");
        bee.setCountry("FR");
        companyRepository.save(bee);

        User admin = new User();
        admin.setUsername("mradmin");
        admin.setEmail("mr.admin@exemple.com");
        admin.setPasswordHash(passwordEncoder.encode("Admin#2025"));
        admin.setRole(Role.ADMIN);
        admin.setCompany(bee);
        userRepository.save(admin);

        User ent = new User();
        ent.setUsername("entreprise1");
        ent.setEmail("contact@entreprise1.com");
        ent.setPasswordHash(passwordEncoder.encode("Entreprise#2025"));
        ent.setRole(Role.ENTREPRISE);
        ent.setCompany(bee);
        userRepository.save(ent);

        User emp = new User();
        emp.setUsername("employee1");
        emp.setEmail("employee1@entreprise1.com");
        emp.setPasswordHash(passwordEncoder.encode("Employee#2025"));
        emp.setRole(Role.EMPLOYE);
        emp.setCompany(bee);
        userRepository.save(emp);

        Trip t1 = new Trip();
        t1.setUser(emp); t1.setCompany(bee); t1.setDestination("Paris");
        t1.setStartDate(LocalDate.now().plusDays(30)); t1.setEndDate(LocalDate.now().plusDays(33));
        t1.setPurpose(TripPurpose.SEMINAIRE); t1.setNotes("Conférence");
        tripRepository.save(t1);

        Trip t2 = new Trip();
        t2.setUser(emp); t2.setCompany(bee); t2.setDestination("Lyon");
        t2.setStartDate(LocalDate.now().plusDays(31)); t2.setEndDate(LocalDate.now().plusDays(34));
        t2.setPurpose(TripPurpose.REUNION); t2.setNotes("Client meeting");
        tripRepository.save(t2);
    }
}
