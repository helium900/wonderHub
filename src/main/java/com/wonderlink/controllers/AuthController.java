package com.wonderlink.controllers;

import com.wonderlink.dto.RegistrationForm;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.services.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService users;

    public AuthController(UserService users) {
        this.users = users;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute RegistrationForm registrationForm,
            BindingResult errors,
            RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            users.register(registrationForm);
        } catch (BusinessException exception) {
            errors.reject("registration", exception.getMessage());
            return "register";
        } catch (DataIntegrityViolationException exception) {
            errors.reject("duplicate", "An account with this email already exists.");
            return "register";
        }
        redirect.addFlashAttribute("success", "Account created. Sign in and complete your traveller profile.");
        return "redirect:/login";
    }

    @RequestMapping("/access-denied")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String denied(Model model) {
        model.addAttribute("errorMessage", "Access denied. Your form may have expired. Refresh the page and try again.");
        return "error";
    }
}
