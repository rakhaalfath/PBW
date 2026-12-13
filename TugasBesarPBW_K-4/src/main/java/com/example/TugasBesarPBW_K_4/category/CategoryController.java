package com.example.TugasBesarPBW_K_4.category;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 1. Halaman CRUD Kategori (Admin)
    @GetMapping("/admin/categories")
    public String listCategories(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<Category> categories = categoryService.getCategories(keyword, sortDir, page, size);
        int totalItems = categoryService.countCategories(keyword);
        int totalPages = (int) Math.ceil((double) totalItems / size);

        model.addAttribute("categories", categories);
        model.addAttribute("newCategory", new Category());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", "asc".equalsIgnoreCase(sortDir) ? "desc" : "asc");
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        return "admin/categories";
    }

    // 2. Tambah Kategori Baru (Unik)
    @PostMapping("/admin/categories")
    public String addCategory(@Valid @ModelAttribute("newCategory") Category category,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getFieldError().getDefaultMessage());
            return "redirect:/admin/categories";
        }

        try {
            categoryService.createCategory(category);
            redirectAttributes.addFlashAttribute("successMessage", "Kategori berhasil ditambahkan!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // 3. Hapus Kategori
    @PostMapping("/admin/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.deleteCategory(id);
        redirectAttributes.addFlashAttribute("successMessage", "Kategori berhasil dihapus!");
        return "redirect:/admin/categories";
    }

    // 4. Halaman Statistik Kategori (mendukung /admin/statistics dan /admin/statistic)
    @GetMapping({"/admin/statistics", "/admin/statistic"})
    public String showStatisticsPage(Model model) {
        model.addAttribute("stats", categoryService.getCategoryStats());
        return "admin/statistic";
    }

    // 5. Endpoint JSON untuk mengambil data grafik via Vanilla JS fetch()
    @GetMapping("/api/categories/stats")
    @ResponseBody
    public List<CategoryStatDTO> getCategoryStatsApi() {
        return categoryService.getCategoryStats();
    }

    // 6. Endpoint JSON daftar semua kategori (untuk tim Recipe / filter frontend)
    @GetMapping("/api/categories")
    @ResponseBody
    public List<Category> getAllCategoriesApi() {
        return categoryService.getAllCategories();
    }
}