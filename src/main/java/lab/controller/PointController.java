package lab.controller;

import jakarta.servlet.http.HttpSession;
import lab.model.PointForm;
import lab.service.PointService;
import lab.storage.ResultStore;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PointController {
    private final PointService pointService;
    private final ResultStore resultStore;

    public PointController(PointService pointService, ResultStore resultStore) {
        this.pointService = pointService;
        this.resultStore = resultStore;
    }

    @GetMapping({"/", "/points"})
    public String showPoints(Model model, HttpSession session) {
        if (!model.containsAttribute("pointForm")) {
            PointForm pointForm = new PointForm();

            Object lastR = session.getAttribute("lastR");

            if (lastR instanceof List<?> values) {
                pointForm.setR(values.stream().map(String::valueOf).toList());
            }
            model.addAttribute("pointForm", pointForm);
        }

        model.addAttribute("results", resultStore.findAll());
        model.addAttribute("xValues", List.of("-2", "-1.5", "-1", "-0.5", "0", "0.5", "1", "1.5", "2"));
        model.addAttribute("rValues", List.of("1", "1.5", "2", "2.5", "3"));

        return "points";
    }

    @GetMapping("/points/check")
    public String check(@ModelAttribute PointForm pointForm, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            pointService.check(pointForm);

            session.setAttribute("lastR", List.copyOf(pointForm.getR()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("pointForm", pointForm);
        }

        return "redirect:/points";
    }

    @PostMapping("/points/recalculate")
    @ResponseBody
    public List<Boolean> recalculate(@RequestParam("r") String r) {
        return pointService.recalculate(r);
    }
}