package lab.controller;

import jakarta.servlet.http.HttpSession;
import lab.storage.ResultStore;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StatisticsController {
    private final ResultStore resultStore;

    public StatisticsController(ResultStore resultStore) {
        this.resultStore = resultStore;
    }

    @GetMapping("/statistics")
    public String showStatistics(Model model, HttpSession session) {
        model.addAttribute("statistics", resultStore.getStatistics(session));

        return "statistics";
    }

    @PostMapping("/statistics/clear")
    public String clear(HttpSession session) {
        resultStore.clear(session);

        return "redirect:/statistics";
    }
}
