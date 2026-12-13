package com.example.TugasBesarPBW_K_4.recipe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RecipeService {
    @Autowired
    private RecipeRepository recipeRepository;

    private final Path uploadRoot = Paths.get("./uploads/recipe");

    public List<CategoryOption> getAllCategories() {
        return recipeRepository.findAllCategories();
    }

    public List<Recipe> searchRecipes(String keyword, List<Integer> categotyId, int page, int size) {
        int offset = (page - 1) * size;
        return recipeRepository.findAllFiltered(keyword, categotyId, size, offset);
    }

    public int getTotalPages(String keyword, List<Integer> categoryId, int size) {
        long totalItems = recipeRepository.countFiltered(keyword, categoryId);
        return (int) Math.ceil((double) totalItems / size);
    }

    public Optional<Recipe> getRecipeById(Integer id) {
        return recipeRepository.findById(id);
    }
    
    public void createRecipe(RecipeForm form, String username) throws IOException {
        String storedPath = savePhotoFile(form.getPhoto());

        Recipe recipe = new Recipe();
        recipe.setUsername(username);
        recipe.setTitle(form.getTitle().trim());
        recipe.setDescription(form.getDescription().trim());
        recipe.setInstructions(form.getInstructions().trim());
        recipe.setPhotoPath(storedPath);
        recipe.setCategoryIds(form.getCategoryIds());

        recipeRepository.save(recipe);
    }

    public boolean updateRecipe(Integer id, RecipeForm form, String currentUsername) throws IOException {
        Optional<Recipe> existingOpt = recipeRepository.findById(id);
        if (existingOpt.isEmpty()) return false;

        Recipe existing = existingOpt.get();
        if (!existing.getUsername().equals(currentUsername)) {
            return false;
        }

        existing.setTitle(form.getTitle().trim());
        existing.setDescription(form.getDescription().trim());
        existing.setInstructions(form.getInstructions().trim());
        existing.setCategoryIds(form.getCategoryIds());

        if (form.getPhoto() != null && !form.getPhoto().isEmpty()) {
            deletePhysicalFile(existing.getPhotoPath());
            String newPath = savePhotoFile(form.getPhoto());
            existing.setPhotoPath(newPath);
        }

        recipeRepository.update(existing);
        return true;
    }

    public boolean deleteRecipe(Integer id, String currentUsername) {
        Optional<Recipe> existingOpt = recipeRepository.findById(id);
        if (existingOpt.isEmpty()) return false;

        Recipe existing = existingOpt.get();
        if (!existing.getUsername().equals(currentUsername)) {
            return false;
        }

        deletePhysicalFile(existing.getPhotoPath());
        recipeRepository.deleteById(id);
        return true;
    }

    public void deleteAllPhotosByUsername(String username) {
        List<String> photoPaths = recipeRepository.findPhotoPathsByUsername(username);
        for (String path : photoPaths) {
            deletePhysicalFile(path);
        }
    }

    private String savePhotoFile(MultipartFile file) throws IOException {
        if (!Files.exists(uploadRoot)) {
            Files.createDirectories(uploadRoot);
        }
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueName = UUID.randomUUID() + extension;
        Path destination = uploadRoot.resolve(uniqueName);
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        return "/uploads/recipes/" + uniqueName;
    }

    private void deletePhysicalFile(String webPath) {
        if (webPath == null || webPath.isBlank()) return;
        try {
            String fileName = Paths.get(webPath).getFileName().toString();
            Path filePath = uploadRoot.resolve(fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
        }
    }
}
