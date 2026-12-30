package tn.esprit.learning_content.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/learning-content")
@CrossOrigin(origins = "*")
@Tag(name = "Health & Ping", description = "Vérification de disponibilité du microservice Learning Content")
public class HelloController {

    @GetMapping("/hello")
    @Operation(summary = "Vérifier le microservice Learning Content", description = "Retourne un message confirmant que le microservice Learning Content est opérationnel.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Service opérationnel")
    })
    public String hello() {
        return "Hello from Learning Content Microservice!";
    }
}
