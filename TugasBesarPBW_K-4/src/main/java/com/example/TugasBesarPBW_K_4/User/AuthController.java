package com.example.TugasBesarPBW_K_4.User;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // merender src/main/resources/templates/login.html
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register"; // merender src/main/resources/templates/register.html
    }

    @PostMapping("/register")
    public String registerSubmit(
            @RequestParam("fullName") String fullName,
            @RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password and confirmation do not match.");
            redirectAttributes.addFlashAttribute("fullName", fullName);
            redirectAttributes.addFlashAttribute("username", username);
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/register";
        }

        // TODO: simpan user baru ke database (gunakan PasswordEncoder jika pakai Spring Security)
        return "redirect:/login?registered";
    }
}