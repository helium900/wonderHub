package com.wonderlink.controllers;

import com.wonderlink.dto.ProfileForm;
import com.wonderlink.entities.TravellerProfile;
import com.wonderlink.entities.User;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.services.ProfileService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping("/profile")
    public String profile(@ModelAttribute(value = "currentUser", binding = false) User user, Model model) {
        TravellerProfile profile = profiles.get(user.getId());
        ProfileForm form = new ProfileForm();
        form.setName(user.getName());
        form.setLocation(profile.getLocation());
        form.setPhoneNumber(profile.getPhoneNumber());
        form.setContactVisible(profile.isContactVisible());
        form.setBudget(profile.getBudget());
        form.setTravelStyle(profile.getTravelStyle());
        form.setInterests(String.join(", ", profile.getInterests()));
        form.setDestinations(String.join(", ", profile.getPreferredDestinations()));
        form.setTravelStartDate(profile.getTravelStartDate());
        form.setTravelEndDate(profile.getTravelEndDate());
        model.addAttribute("profileForm", form);
        return "profile";
    }

    @PostMapping("/profile")
    public String save(
            @ModelAttribute(value = "currentUser", binding = false) User user,
            @Valid @ModelAttribute ProfileForm profileForm,
            BindingResult errors,
            RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "profile";
        }
        try {
            profiles.update(user.getId(), profileForm);
        } catch (BusinessException exception) {
            errors.reject("profile", exception.getMessage());
            return "profile";
        } catch (DataIntegrityViolationException exception) {
            errors.rejectValue("phoneNumber", "duplicatePhone", "This phone number is already in use.");
            return "profile";
        }
        redirect.addFlashAttribute("success", "Your traveller profile has been updated.");
        return "redirect:/profile";
    }
}
