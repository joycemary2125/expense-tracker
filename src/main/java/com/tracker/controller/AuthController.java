package com.tracker.controller;

import com.tracker.model.User;
import com.tracker.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles user registration, login, forgot-password reset, and logout
 * using secure BCrypt hashing and standard HTTP sessions.
 */
@Controller
public class AuthController {

    public static final String SESSION_USER_ID = "userId";
    public static final String SESSION_USER_NAME = "userName";

    public static final List<String> SECURITY_QUESTIONS = List.of(
            "What is your favorite food?",
            "What city were you born in?",
            "What is your pet's name?",
            "What is your favorite movie?",
            "What is your childhood nickname?"
    );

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
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute(SESSION_USER_ID) != null) {
            return "redirect:/";
        }
        model.addAttribute("securityQuestions", SECURITY_QUESTIONS);
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("securityQuestion") String securityQuestion,
            @RequestParam("securityAnswer") String securityAnswer,
            Model model) {

        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanAnswer = securityAnswer == null ? "" : securityAnswer.trim().toLowerCase();

        model.addAttribute("securityQuestions", SECURITY_QUESTIONS);

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || password == null || password.length() < 6) {
            model.addAttribute("error", "Please enter your name, a valid email, and a password (min 6 characters).");
            model.addAttribute("name", cleanName);
            model.addAttribute("email", cleanEmail);
            return "register";
        }

        if (cleanAnswer.isEmpty()) {
            model.addAttribute("error", "Please enter an answer to your security question (used if you forget your password).");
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

        String passwordHash = passwordEncoder.encode(password);
        String answerHash = passwordEncoder.encode(cleanAnswer);
        userRepository.save(new User(cleanName, cleanEmail, passwordHash, securityQuestion, answerHash));

        model.addAttribute("success", "Account created successfully! Please log in.");
        model.addAttribute("email", cleanEmail);
        return "login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("securityQuestions", SECURITY_QUESTIONS);
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(
            @RequestParam("email") String email,
            @RequestParam("securityQuestion") String securityQuestion,
            @RequestParam("securityAnswer") String securityAnswer,
            @RequestParam("newPassword") String newPassword,
            Model model) {

        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanAnswer = securityAnswer == null ? "" : securityAnswer.trim().toLowerCase();

        model.addAttribute("securityQuestions", SECURITY_QUESTIONS);
        model.addAttribute("email", cleanEmail);

        if (cleanEmail.isEmpty() || cleanAnswer.isEmpty() || newPassword == null || newPassword.length() < 6) {
            model.addAttribute("error", "Please fill all fields and use a new password of at least 6 characters.");
            return "forgot-password";
        }

        User user = userRepository.findByEmailIgnoreCase(cleanEmail).orElse(null);
        if (user == null) {
            model.addAttribute("error", "No account found with that email address.");
            return "forgot-password";
        }

        if (user.getSecurityAnswerHash() == null || user.getSecurityQuestion() == null) {
            model.addAttribute("error", "This older account does not have a security question set yet.");
            return "forgot-password";
        }

        boolean questionMatches = user.getSecurityQuestion().equalsIgnoreCase(securityQuestion);
        boolean answerMatches = passwordEncoder.matches(cleanAnswer, user.getSecurityAnswerHash());

        if (!questionMatches || !answerMatches) {
            model.addAttribute("error", "Security question or answer did not match. Please try again.");
            return "forgot-password";
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        model.addAttribute("success", "Password updated successfully! Please log in with your new password.");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
