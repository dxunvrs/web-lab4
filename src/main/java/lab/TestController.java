package lab;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TestController {

    @GetMapping("/test")
    public String testPage(Model model) {
        model.addAttribute("msg", "Spring 7.1 + Thymeleaf работают!");
        return "test"; // ищет WEB-INF/templates/test.html
    }
}