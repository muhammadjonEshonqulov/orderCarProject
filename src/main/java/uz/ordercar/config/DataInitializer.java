package uz.ordercar.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uz.ordercar.domain.entity.User;
import uz.ordercar.domain.enums.UserRole;
import uz.ordercar.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultUsers();
    }

    private void initializeDefaultUsers() {
        if (userRepository.count() == 0) {
            logger.info("Initializing default users...");

            // Create admin user
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("System Administrator");
            admin.setEmail("admin@carfactory.uz");
            admin.setPhone("+998901234567");
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);

            // Create manager user
            User manager = new User();
            manager.setUsername("manager");
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setFullName("Plant Manager");
            manager.setEmail("manager@carfactory.uz");
            manager.setPhone("+998901234568");
            manager.setRole(UserRole.MANAGER);
            manager.setActive(true);
            userRepository.save(manager);

            // Create operator user
            User operator = new User();
            operator.setUsername("operator");
            operator.setPassword(passwordEncoder.encode("operator123"));
            operator.setFullName("Production Operator");
            operator.setEmail("operator@carfactory.uz");
            operator.setPhone("+998901234569");
            operator.setRole(UserRole.OPERATOR);
            operator.setActive(true);
            userRepository.save(operator);

            logger.info("Default users created successfully");
        }
    }
}