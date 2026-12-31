package com.tracker.controller;

import com.tracker.model.User;
import com.tracker.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles user registration, login, and logout using secure BCrypt passwords
 * and standard HTTP sessions.
 */
@Controller
public class AuthController {

    public static final String SESSION_USER_ID = "userId";
    public static final String SESSION_USER_NAME = "userName";

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute(SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String handleLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        if (cleanEmail.isEmpty() || password == null || password.isEmpty()) {
            model.addAttribute("error", "Please enter both email and password.");
            return "login";
        }

        User user = userRepository.findByEmailIgnoreCase(cleanEmail).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            model.addAttribute("error", "Invalid email or password.");
            model.addAttribute("email", cleanEmail);
            return "login";
        }

        session.setAttribute(SESSION_USER_ID, user.getId());
        session.setAttribute(SESSION_USER_NAME, user.getName());
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute(SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            Model model) {

        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password == null || password.length() < 6) {
            model.addAttribute("error", "Please enter your name, a valid email, and a password (min 6 characters).");
            model.addAttribute("name", cleanName);
            model.addAttribute("email", cleanEmail);
            return "register";
        }

        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            model.addAttribute("error", "An account with this email already exists. Please log in.");
            model.addAttribute("name", cleanName);
            model.addAttribute("email", cleanEmail);
            return "register";
        }

        String hash = passwordEncoder.encode(password);
        userRepository.save(new User(cleanName, cleanEmail, hash));

        model.addAttribute("success", "Account created successfully! Please log in.");
        model.addAttribute("email", cleanEmail);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
