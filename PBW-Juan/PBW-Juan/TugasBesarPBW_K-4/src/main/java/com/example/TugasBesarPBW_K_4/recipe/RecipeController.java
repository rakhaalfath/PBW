package com.example.TugasBesarPBW_K_4.recipe;


import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    private String getUsername(HttpSession session) {
        Object usernameAttr = session.getAttribute("username");
        return usernameAttr != null ? usernameAttr.toString() : null;
    }

    @GetMapping
    public String listRecipes(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categories", required = false) List<Integer> categoryIds,
            @RequestParam(value = "page", defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        int pageSize = 6;
        List<Recipe> recipes = recipeService.searchRecipes(keyword, categoryIds, page, pageSize);
        int totalPages = recipeService.getTotalPages(keyword, categoryIds, pageSize);

        model.addAttribute("recipes", recipes);
        model.addAttribute("allCategories", recipeService.getAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategories", categoryIds != null ? categoryIds : List.of());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("username", getUsername(session));

        return "recipe/list";
    }

    @GetMapping("/{id}")
    public String recipeDetail(@PathVariable Integer id, HttpSession session, Model model) {
        Optional<Recipe> recipeOpt = recipeService.getRecipeById(id);
        if (recipeOpt.isEmpty()) {
            return "redirect:/recipes";
        }
        model.addAttribute("recipe", recipeOpt.get());
        model.addAttribute("loggedUsername", getUsername(session));
        return "recipe/detail";
    }

    @GetMapping("/create")
    public String createForm(HttpSession session, Model model) {
        if (getUsername(session) == null) {
            return "redirect:/login";
        }
        model.addAttribute("recipeForm", new RecipeForm());
        model.addAttribute("allCategories", recipeService.getAllCategories());
        return "recipe/create";
    }

    @PostMapping("/create")
    public String createSubmit(
            @Valid @ModelAttribute("recipeForm") RecipeForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model) throws IOException {

        String username = getUsername(session);
        if (username == null) {
            return "redirect:/login";
        }

        if (form.getPhoto() == null || form.getPhoto().isEmpty()) {
            bindingResult.rejectValue("photo", "PhotoRequired", "Foto masakan wajib diunggah");
        } else if (form.getPhoto().getContentType() == null || !form.getPhoto().getContentType().startsWith("image/")) {
            bindingResult.rejectValue("photo", "InvalidPhoto", "File harus berupa gambar (JPG/PNG/WEBP)");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("allCategories", recipeService.getAllCategories());
            return "recipe/create";
        }

        recipeService.createRecipe(form, username);
        return "redirect:/recipes";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, HttpSession session, Model model) {
        String username = getUsername(session);
        if (username == null) {
            return "redirect:/login";
        }

        Optional<Recipe> recipeOpt = recipeService.getRecipeById(id);
        if (recipeOpt.isEmpty() || !recipeOpt.get().getUsername().equals(username)) {
            return "redirect:/recipes";
        }

        Recipe recipe = recipeOpt.get();
        RecipeForm form = new RecipeForm();
        form.setTitle(recipe.getTitle());
        form.setDescription(recipe.getDescription());
        form.setInstructions(recipe.getInstructions());
        form.setCategoryIds(recipe.getCategoryIds());

        model.addAttribute("recipeId", id);
        model.addAttribute("currentPhoto", recipe.getPhotoPath());
        model.addAttribute("recipeForm", form);
        model.addAttribute("allCategories", recipeService.getAllCategories());
        return "recipe/edit";
    }

    @PostMapping("/edit/{id}")
    public String editSubmit(
            @PathVariable Integer id,
            @Valid @ModelAttribute("recipeForm") RecipeForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model) throws IOException {

        String username = getUsername(session);
        if (username == null) {
            return "redirect:/login";
        }

        if (form.getPhoto() != null && !form.getPhoto().isEmpty()) {
            String contentType = form.getPhoto().getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                bindingResult.rejectValue("photo", "InvalidPhoto", "File harus berupa gambar (JPG/PNG/WEBP)");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("recipeId", id);
            recipeService.getRecipeById(id).ifPresent(r -> model.addAttribute("currentPhoto", r.getPhotoPath()));
            model.addAttribute("allCategories", recipeService.getAllCategories());
            return "recipe/edit";
        }

        boolean updated = recipeService.updateRecipe(id, form, username);
        if (!updated) {
            return "redirect:/recipes";
        }

        return "redirect:/recipes/" + id;
    }

    @PostMapping("/delete/{id}")
    public String deleteRecipe(@PathVariable Integer id, HttpSession session) {
        String username = getUsername(session);
        if (username == null) {
            return "redirect:/login";
        }
        recipeService.deleteRecipe(id, username);
        return "redirect:/recipes";
    }
}
