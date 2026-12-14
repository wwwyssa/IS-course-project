package web;

import model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"web", "service", "repository", "mapper", "config"})
@EntityScan(basePackageClasses = User.class)
@EnableJpaRepositories(basePackages = "repository")
@EnableScheduling
public class SanatoriumApplication {
    public static void main(String[] args) {
        SpringApplication.run(SanatoriumApplication.class, args);
    }
}
