package cn.cloudtuku;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class CloudTukuApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudTukuApplication.class, args);
    }
}
