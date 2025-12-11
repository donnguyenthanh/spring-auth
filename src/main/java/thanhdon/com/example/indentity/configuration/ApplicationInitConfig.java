package thanhdon.com.example.indentity.configuration;

import java.util.HashSet;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import thanhdon.com.example.indentity.Repository.RoleRepository;
import thanhdon.com.example.indentity.Repository.UserRepository;
import thanhdon.com.example.indentity.constant.PredefinedRole;
import thanhdon.com.example.indentity.entity.Role;
import thanhdon.com.example.indentity.entity.User;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitConfig {

  PasswordEncoder passwordEncoder;

  @NonFinal
  static final String ADMIN_USER_NAME = "admin@gmail.com";

  @NonFinal
  static final String ADMIN_PASSWORD = "admin";

  @Bean
  @ConditionalOnProperty(prefix = "spring.datasource", value = "driver-class-name", havingValue = "com.mysql.cj.jdbc.Driver")
  ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
    log.info("Initializing application.....");
    return args -> {
      if (userRepository.findByEmail(ADMIN_USER_NAME).isEmpty()) {
        roleRepository.save(Role.builder()
            .name(PredefinedRole.USER)
            .description("User role")
            .build());

        Role adminRole = roleRepository.save(Role.builder()
            .name(PredefinedRole.ADMIN)
            .description("Admin role")
            .build());

        var roles = new HashSet<Role>();
        roles.add(adminRole);

        User user = User.builder()
            .fullName("Admin")
            .email(ADMIN_USER_NAME)
            .password(passwordEncoder.encode(ADMIN_PASSWORD))
            .roles(roles)
            .build();

        userRepository.save(user);
        log.warn("admin user has been created with default password: admin, please change it");
      }
      log.info("Application initialization completed .....");
    };
  }
}