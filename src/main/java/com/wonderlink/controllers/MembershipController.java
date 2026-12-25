package com.wonderlink.controllers;

import com.wonderlink.entities.User;
import com.wonderlink.services.MembershipService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MembershipController {
    private final MembershipService memberships;

    public MembershipController(MembershipService memberships) {
        this.memberships = memberships;
    }

    @GetMapping({"/join-requests", "/invitations"})
    public String list(@ModelAttribute(value = "currentUser", binding = false) User user, Model model) {
        model.addAttribute("joinRequests", memberships.list(user.getId()));
        return "join-requests";
    }

    @PostMapping("/trips/{id}/join")
    public String join(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            RedirectAttributes redirect) {
        memberships.requestToJoin(id, user);
        redirect.addFlashAttribute("success", "Joining request sent to the organiser.");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/trips/{id}/requests/{requestId}/respond")
    public String respond(
            @PathVariable Long id,
            @PathVariable Long requestId,
            @RequestParam boolean accept,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            RedirectAttributes redirect) {
        memberships.respond(id, requestId, user.getId(), accept);
        String message = accept ? "Request accepted. Membership confirmed." : "Request rejected.";
        redirect.addFlashAttribute("success", message);
        return "redirect:/join-requests";
    }

    @PostMapping("/trips/{id}/leave")
    public String leave(
            @PathVariable Long id,
            @ModelAttribute(value = "currentUser", binding = false) User user,
            RedirectAttributes redirect) {
        memberships.leave(id, user.getId());
        redirect.addFlashAttribute("success", "You have left the group.");
        return "redirect:/my-trips";
    }
}
