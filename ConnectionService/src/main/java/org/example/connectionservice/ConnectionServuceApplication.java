package org.example.connectionservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "org.example.share_persistence",
        "org.example.connectionservice"
})
@EnableJpaRepositories(basePackages = "org.example.share_persistence.Repository")
@EntityScan(basePackages = "org.example.share_persistence.Entity" )
public class ConnectionServuceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConnectionServuceApplication.class, args);
    }

}
