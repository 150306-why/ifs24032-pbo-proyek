package org.delcom.app.views;

import org.delcom.app.dto.DestinationForm;
import org.delcom.app.entities.User;
import org.delcom.app.services.DestinationService;
import org.delcom.app.utils.ConstUtil;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeView {

    private final DestinationService destinationService;

    public HomeView(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @GetMapping
    public String home(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if ((authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/auth/logout";
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            return "redirect:/auth/logout";
        }

        User authUser = (User) principal;
        model.addAttribute("auth", authUser);

        // FIX: Kirim authUser.getId() (UUID), bukan object User
        var destinations = destinationService.getAllDestinations(authUser.getId(), "");
        model.addAttribute("destinations", destinations);

        model.addAttribute("destinationForm", new DestinationForm());

        return ConstUtil.TEMPLATE_PAGES_HOME;
    }
}