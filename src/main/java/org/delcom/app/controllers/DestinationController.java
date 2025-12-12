package org.delcom.app.controllers;

import org.delcom.app.configs.AuthContext;
import org.delcom.app.dto.DestinationForm;
import org.delcom.app.entities.Destination;
import org.delcom.app.entities.User;
import org.delcom.app.services.DestinationService;
import org.delcom.app.views.DestinationView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/destinations")
public class DestinationController {

    private final DestinationService destinationService;

    @Autowired
    protected AuthContext authContext;

    public DestinationController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    // LIST DATA
    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model) {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";

        User authUser = authContext.getAuthUser();
        String keyword = (search != null) ? search : "";
        model.addAttribute("destinations",
                destinationService.getAllDestinations(authUser.getId(), keyword));
        return DestinationView.LIST;
    }

    // FORM TAMBAH
    @GetMapping("/add")
    public String addForm(Model model) {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";
        model.addAttribute("form", new DestinationForm());
        return DestinationView.FORM;
    }

    // PROSES SIMPAN
    @PostMapping("/add")
    public String addSubmit(@ModelAttribute DestinationForm form,
                            BindingResult result,
                            Model model) {

        if (!authContext.isAuthenticated()) {
            return "redirect:/auth/login";
        }

        if (result.hasErrors()) {
            return DestinationView.FORM;
        }

        if (form.getName() == null || form.getName().isEmpty()) {
            return "redirect:/destinations/add?error=NamaWajibDiisi";
        }

        try {
            User authUser = authContext.getAuthUser();
            destinationService.addDestination(authUser, form);
            return "redirect:/destinations";
        } catch (IOException e) {
            return "redirect:/destinations/add?error=GagalUploadGambar";
        } catch (Exception e) {
            return "redirect:/destinations/add?error=ErrorServer";
        }
    }

    // DETAIL DATA
    @GetMapping("/{id}")
    public String detail(@PathVariable UUID id, Model model) {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";

        User authUser = authContext.getAuthUser();
        Destination dest = destinationService.getDestination(authUser.getId(), id);
        if (dest == null) return "redirect:/destinations";

        model.addAttribute("destination", dest);
        return DestinationView.DETAIL;
    }

    // FORM EDIT
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable UUID id, Model model) {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";

        User authUser = authContext.getAuthUser();
        Destination dest = destinationService.getDestination(authUser.getId(), id);
        if (dest == null) return "redirect:/destinations";

        DestinationForm form = new DestinationForm();
        form.setId(dest.getId());
        form.setName(dest.getName());
        form.setDescription(dest.getDescription());
        form.setLocation(dest.getLocation());
        form.setCategory(dest.getCategory());
        form.setRating(dest.getRating());

        model.addAttribute("form", form);
        model.addAttribute("id", id);
        return DestinationView.FORM;
    }

    // PROSES UPDATE
    @PostMapping("/edit/{id}")
    public String editSubmit(@PathVariable UUID id,
                             @ModelAttribute DestinationForm form) throws IOException {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";

        destinationService.updateDestination(id, form);
        return "redirect:/destinations";
    }

    // DELETE
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable UUID id) {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";

        destinationService.deleteDestination(id);
        return "redirect:/destinations";
    }

    // CHART
    @GetMapping("/chart")
    public String chart(Model model) {
        if (!authContext.isAuthenticated()) return "redirect:/auth/login";

        User authUser = authContext.getAuthUser();
        Map<String, Long> stats = destinationService.getCategoryStats(authUser.getId());

        model.addAttribute("labels", stats.keySet());
        model.addAttribute("data", stats.values());

        return DestinationView.CHART;
    }
}
