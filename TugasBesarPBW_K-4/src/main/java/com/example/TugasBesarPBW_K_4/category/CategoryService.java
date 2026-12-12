package com.example.TugasBesarPBW_K_4.category;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> getCategories(String keyword, String sortDir, int page, int size) {
        return categoryRepository.findAllFiltered(keyword, sortDir, page, size);
    }

    public int countCategories(String keyword) {
        return categoryRepository.countFiltered(keyword);
    }

    public void createCategory(Category category) {
        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new IllegalArgumentException("Kategori '" + category.getName() + "' sudah ada!");
        }
        categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    public List<CategoryStatDTO> getCategoryStats() {
        return categoryRepository.getCategoryStatistics();
    }
}