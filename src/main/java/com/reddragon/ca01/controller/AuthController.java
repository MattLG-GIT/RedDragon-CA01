
package com.reddragon.ca01.controller;

import com.reddragon.ca01.dto.RegistrationForm;
import com.reddragon.ca01.service.UserService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {

        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {

        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {

        model.addAttribute(
                "registrationForm",
                new RegistrationForm());

        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registrationForm")
            RegistrationForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {

            return "register";
        }

        try {

            userService.registerUser(form);

            redirectAttributes.addFlashAttribute(
                    "registrationSuccess",
                    "Account created successfully. Please log in.");

            return "redirect:/login";

        } catch (IllegalArgumentException exception) {

            model.addAttribute(
                    "registrationError",
                    exception.getMessage());

            return "register";

        } catch (DataIntegrityViolationException exception) {

            model.addAttribute(
                    "registrationError",
                    "Unable to register. The email may already exist.");

            return "register";
        }
    }
}
