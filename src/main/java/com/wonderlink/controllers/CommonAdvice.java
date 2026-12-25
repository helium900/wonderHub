package com.wonderlink.controllers;

import com.wonderlink.entities.User;
import com.wonderlink.enums.TravelStyle;
import com.wonderlink.services.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CommonAdvice {
    private final UserService users;

    public CommonAdvice(UserService users) {
        this.users = users;
    }

    // The logged-in user is available to controllers and JSPs through the model.
    @ModelAttribute
    public void navigation(Authentication authentication, Model model) {
        model.addAttribute("travelStyles", TravelStyle.values());
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            User user = users.byEmail(authentication.getName());
            model.addAttribute("currentUser", user);
        }
    }
}
