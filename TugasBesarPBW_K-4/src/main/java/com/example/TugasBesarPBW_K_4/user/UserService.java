package com.example.TugasBesarPBW_K_4.user;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final Path uploadDir = Paths.get("uploads");

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username sudah digunakan!");
        }
        if (user.getConfirmpassword() != null && !user.getPassword().equals(user.getConfirmpassword())) {
            throw new IllegalArgumentException("Konfirmasi password tidak cocok!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        userRepository.save(user);
    }

    public List<User> getUsers(String keyword, String sortField, String sortDir, int page, int size) {
        return userRepository.findAllFiltered(keyword, sortField, sortDir, page, size);
    }

    public int countUsers(String keyword) {
        return userRepository.countFiltered(keyword);
    }

    @Transactional
    public void deleteUserAndRecipes(String username) {
        // 1. Ambil semua photo_path resep milik user dan hapus file fisiknya
        List<String> photos = userRepository.findRecipePhotosByUsername(username);
        for (String photoPath : photos) {
            try {
                // Bersihkan prefix "/uploads/" atau "/" jika tersimpan dengan path URL
                String cleanFileName = photoPath.replaceFirst("^/?uploads/", "");
                Path filePath = uploadDir.resolve(cleanFileName);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                System.err.println("Gagal menghapus file foto: " + photoPath);
            }
        }

        // 2. Hapus user dari database (recipes ikut terhapus via ON DELETE CASCADE)
        userRepository.deleteByUsername(username);
    }
}