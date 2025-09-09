package uz.ordercar.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import uz.ordercar.domain.entity.User;
import uz.ordercar.domain.entity.CarModel;
import uz.ordercar.domain.entity.Car;
import uz.ordercar.domain.enums.UserRole;
import uz.ordercar.domain.enums.CarCategory;
import uz.ordercar.domain.enums.CarColor;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.repository.UserRepository;
import uz.ordercar.repository.CarModelRepository;
import uz.ordercar.repository.CarRepository;
import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CarModelRepository carModelRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultUsers();
        initializeSampleData();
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

    private void initializeSampleData() {
        logger.info("Initializing sample car models and cars...");

        // Check if we need to create sample car models
        if (carModelRepository.count() == 0) {
            // Create sample car models
            CarModel cobaltModel = new CarModel();
            cobaltModel.setName("Cobalt");
            cobaltModel.setBrand("Chevrolet");
            cobaltModel.setDescription("Compact sedan with modern features");
            cobaltModel.setCategory(CarCategory.SEDAN);
            cobaltModel.setPrice(new BigDecimal("15000.00"));
            cobaltModel.setActive(true);
            carModelRepository.save(cobaltModel);

            CarModel malibuModel = new CarModel();
            malibuModel.setName("Malibu");
            malibuModel.setBrand("Chevrolet");
            malibuModel.setDescription("Mid-size sedan with premium features");
            malibuModel.setCategory(CarCategory.SEDAN);
            malibuModel.setPrice(new BigDecimal("25000.00"));
            malibuModel.setActive(true);
            carModelRepository.save(malibuModel);

            logger.info("Sample car models created successfully");
        } else {
            // Update existing car models with brand and price if missing
            logger.info("Updating existing car models with brand and price...");
            List<CarModel> existingModels = carModelRepository.findAll();
            for (CarModel model : existingModels) {
                boolean updated = false;
                
                if (model.getBrand() == null || model.getBrand().isEmpty()) {
                    model.setBrand("Chevrolet"); // Default brand
                    updated = true;
                }
                
                if (model.getPrice() == null || model.getPrice().compareTo(BigDecimal.ZERO) == 0) {
                    // Set default price based on model name
                    if (model.getName().toLowerCase().contains("cobalt")) {
                        model.setPrice(new BigDecimal("15000.00"));
                    } else if (model.getName().toLowerCase().contains("malibu")) {
                        model.setPrice(new BigDecimal("25000.00"));
                    } else {
                        model.setPrice(new BigDecimal("20000.00")); // Default price
                    }
                    updated = true;
                }
                
                if (updated) {
                    carModelRepository.save(model);
                }
            }
            logger.info("Existing car models updated successfully");
        }

        // Create sample cars if none exist
        if (carRepository.count() == 0) {
            List<CarModel> models = carModelRepository.findAll();
            if (!models.isEmpty()) {
                CarModel cobaltModel = models.stream()
                    .filter(m -> m.getName().toLowerCase().contains("cobalt"))
                    .findFirst()
                    .orElse(models.get(0));

                // Create sample cars
                Car car1 = new Car();
                car1.setModel(cobaltModel);
                car1.setColor(CarColor.WHITE);
                car1.setVin("1HGBH41JXMN109186");
                car1.setStatus(CarStatus.AVAILABLE);
                car1.setProductionYear(2024);
                carRepository.save(car1);

                Car car2 = new Car();
                car2.setModel(cobaltModel);
                car2.setColor(CarColor.BLACK);
                car2.setVin("1HGBH41JXMN109187");
                car2.setStatus(CarStatus.RESERVED);
                car2.setProductionYear(2024);
                carRepository.save(car2);

                logger.info("Sample cars created successfully");
            }
        }
    }
}