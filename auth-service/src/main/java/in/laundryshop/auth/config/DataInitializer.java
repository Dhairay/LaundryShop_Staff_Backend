package in.laundryshop.auth.config;

import in.laundryshop.auth.repository.RoleRepository;
import in.laundryshop.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        log.info("Auth Service connected to PostgreSQL: {} roles, {} users registered in DB.",
                roleRepository.count(), userRepository.count());
    }
}
