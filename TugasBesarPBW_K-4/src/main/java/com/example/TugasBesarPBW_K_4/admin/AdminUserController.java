package com.example.TugasBesarPBW_K_4.admin;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.TugasBesarPBW_K_4.user.User;
import com.example.TugasBesarPBW_K_4.user.UserService;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "username") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<User> users = userService.getUsers(keyword, sortField, sortDir, page, size);
        int totalItems = userService.countUsers(keyword);
        int totalPages = (int) Math.ceil((double) totalItems / size);

        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", "asc".equalsIgnoreCase(sortDir) ? "desc" : "asc");
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        return "admin/admin";
    }

    @PostMapping("/delete/{username}")
    public String deleteUser(@PathVariable String username, RedirectAttributes redirectAttributes) {
        userService.deleteUserAndRecipes(username);
        redirectAttributes.addFlashAttribute("successMessage",
                "Pengguna beserta seluruh resep dan fotonya berhasil dihapus.");
        return "redirect:/admin/users";
    }
}