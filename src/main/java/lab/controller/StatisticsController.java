package lab.controller;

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
    public String showStatistics(Model model) {
        model.addAttribute("statistics", resultStore.getStatistics());

        return "statistics";
    }

    @PostMapping("/statistics/clear")
    public String clear() {
        resultStore.clear();

        return "redirect:/statistics";
    }
}
