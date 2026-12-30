package tn.esprit.progress_dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "tn.esprit.progress_dashboard.client")
public class ProgressDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgressDashboardApplication.class, args);
    }
}