
package com.speakup.oralpractice.Controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/oral/test")
    public String test() {
        return "Oral Practice Microservice is working!";
    }
}
