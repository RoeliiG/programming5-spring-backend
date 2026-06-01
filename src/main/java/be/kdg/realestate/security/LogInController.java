package be.kdg.realestate.security;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// Serves the custom login page.
@Controller
@RequestMapping("/login")
public class LogInController {

    @GetMapping
    public String index() {
        return "login";
    }
}
