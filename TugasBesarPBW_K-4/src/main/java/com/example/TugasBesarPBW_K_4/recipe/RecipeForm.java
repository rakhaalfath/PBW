package com.example.TugasBesarPBW_K_4.recipe;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RecipeForm {

    @NotBlank(message = "Judul resep tidak boleh kosong")
    @Size(max = 100, message = "Judul maksimal 100 karakter")
    private String title;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    @Size(max = 100, message = "Deskripsi maksimal 100 karakter")
    private String description;

    @NotBlank(message = "Instruksi resep tidak boleh kosong")
    private String instructions;

    @NotEmpty(message = "Pilih minimal satu kategori")
    private List<Integer> categoryIds = new ArrayList<>();

    private MultipartFile photo;
}
