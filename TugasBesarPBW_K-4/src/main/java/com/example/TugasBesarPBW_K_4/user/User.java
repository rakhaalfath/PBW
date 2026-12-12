package com.example.TugasBesarPBW_K_4.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    private Long id;

    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 4, max = 30, message = "Username harus 4 sampai 30 karakter")
    private String username;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 4, max = 60, message = "Password harus 4 sampai 60 karakter")
    private String password;

    private String confirmpassword;

    @NotBlank(message = "Nama tidak boleh kosong")
    @Size(min = 4, max = 50, message = "Nama harus 4 sampai 50 karakter")
    private String name; // Mapping ke kolom full_name

    private String role;
}