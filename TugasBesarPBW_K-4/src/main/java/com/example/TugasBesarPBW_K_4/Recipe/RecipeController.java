package com.example.TugasBesarPBW_K_4.Recipe;

import java.util.Collections;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RecipeController {

    @GetMapping("/recipes")
    public String listRecipes(Model model) {
        model.addAttribute("recipes", Collections.emptyList());
        return "recipes/list";
    }
}