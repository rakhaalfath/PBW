package com.example.TugasBesarPBW_K_4.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Category {
    private Long id;

    @NotBlank(message = "Nama kategori tidak boleh kosong")
    @Size(min = 2, max = 50, message = "Nama kategori harus 2 sampai 50 karakter")
    private String name;
}