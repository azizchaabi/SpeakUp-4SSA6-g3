
package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
@LoadBalancerClient(
        name = "exam-simulation",
        configuration = ExamSimulationLoadBalancerConfig.class
)
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("Oral", r -> r.path("/oral/**")
                        .uri("lb://oral-practice"))
                .route("ai-speech-analysis", r -> r.path("/api/speech/**")
                        .filters(f -> f.removeRequestHeader("Origin"))
                        .uri("lb://AI-SPEECH-ANALYSIS"))
                .route("exam-simulation", r -> r.path("/exam/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://exam-simulation"))
                .route("evaluation-feedback", r -> r.path("/evaluation/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://evaluation-feedback"))
                .route("learning-content", r -> r.path("/learning/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://learning-content"))
                .route("progress-dashboard", r -> r.path("/progress/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("lb://progress-dashboard"))
                .build();
    }
}
