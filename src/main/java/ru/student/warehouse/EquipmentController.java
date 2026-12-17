package ru.student.warehouse;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EquipmentController {
    private final EquipmentRepository repository;
    private final EquipmentService service;

    public EquipmentController(EquipmentRepository repository, EquipmentService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "true") boolean sorted,
                        @RequestParam(required = false) LocalDate end, Model model) {
        if (end == null) end = LocalDate.now(ZoneId.of("Europe/Moscow"));
        var rows = service.list(sorted);
        var days = service.histogram(rows, end);
        model.addAttribute("rows", rows);
        model.addAttribute("sorted", sorted);
        model.addAttribute("days", days);
        model.addAttribute("end", end);
        model.addAttribute("sum", days.values().stream().mapToInt(Integer::intValue).sum());
        model.addAttribute("peak", Math.max(1, days.values().stream().max(Integer::compare).orElse(0)));
        return "index";
    }

    private Equipment find(long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/form")
    public String form(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("item", id == null ? new Equipment() : find(id));
        model.addAttribute("id", id);
        return "form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                       @Valid @ModelAttribute("item") Equipment item, BindingResult errors,
                       Model model, RedirectAttributes redirect) {
        if (item.getDeparture() != null && item.getArrival() != null
                && item.getDeparture().isBefore(item.getArrival())) {
            errors.rejectValue("departure", "dates", "Вывоз не может быть раньше ввоза");
        }
        if (errors.hasErrors()) {
            model.addAttribute("id", id);
            return "form";
        }
        // ID выдаёт база. При изменении берём существующую запись.
        Equipment saved = id == null ? new Equipment() : find(id);
        saved.setВид_техники(item.getВид_техники());
        saved.setCategory(item.getCategory());
        saved.setArrival(item.getArrival());
        saved.setDeparture(item.getDeparture());
        saved.setDriver(item.getDriver());
        repository.save(saved);
        redirect.addFlashAttribute("notice", "Запись сохранена");
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        repository.delete(find(id));
        redirect.addFlashAttribute("notice", "Запись удалена");
        return "redirect:/";
    }
}
