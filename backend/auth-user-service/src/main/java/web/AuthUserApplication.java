package web;

import model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"web", "service", "repository", "mapper", "config"})
@EntityScan(basePackageClasses = User.class)
@EnableJpaRepositories(basePackages = "repository")
public class AuthUserApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthUserApplication.class, args);
    }
}
