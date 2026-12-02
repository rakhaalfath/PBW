1. Setup dan Database
- [ ] Memeriksa dependency Spring Boot.
- [ ] Memastikan koneksi PostgreSQL.
- [ ] Membuat tabel users.
- [ ] Menentukan struktur Entity / Model User.
- [ ] Menentukan role ADMIN dan USER.
2. Register
- [ ] Membuat halaman Register.
- [ ] Membuat Register Controller.
- [ ] Membuat Register Service.
- [ ] Membuat User Repository.
- [ ] Validasi username tidak boleh duplikat.
- [ ] Validasi email tidak boleh duplikat.
- [ ] Password hashing menggunakan BCrypt.
- [ ] Role default otomatis USER.
3. Login
- [ ] Membuat halaman Login.
- [ ] Membuat Login Controller.
- [ ] Mengimplementasikan autentikasi Spring Security.
- [ ] Membandingkan password dengan BCrypt.
- [ ] Membuat session ketika login berhasil.
- [ ] Menampilkan pesan ketika login gagal.
4. Logout
- [ ] Membuat fitur Logout.
- [ ] Mengakhiri session.
- [ ] Mengarahkan user kembali ke halaman Login.
5. Authentication
- [ ] Memastikan halaman tertentu hanya bisa diakses setelah login.
- [ ] Mengatur session pengguna.
- [ ] Mengatur redirect jika belum login.
- [ ] Mengambil informasi user yang sedang login.
6. Authorization
- [ ] Membuat role ADMIN dan USER.
- [ ] Membatasi halaman Admin.
- [ ] Membatasi halaman User.
- [ ] Mengatur hak akses berdasarkan role.
- [ ] Memastikan User tidak bisa mengakses fitur Admin melalui URL langsung.
7. Admin User Management
- [ ] Membuat halaman daftar User.
- [ ] Menampilkan seluruh user.
- [ ] Search user berdasarkan username/email.
- [ ] Sorting user.
- [ ] Pagination user.
- [ ] Delete user.
- [ ] Memastikan Admin tidak sembarangan menghapus dirinya sendiri atau akun penting.
8. User Profile
- [ ] Membuat halaman Profile.
- [ ] Menampilkan informasi user.
- [ ] Mengedit username/nama jika diperbolehkan.
- [ ] Mengedit email jika diperbolehkan.
- [ ] Mengganti password.
- [ ] Validasi perubahan data.
9. Testing dan Integrasi
- [ ] Testing Register.
- [ ] Testing Login.
- [ ] Testing Logout.
- [ ] Testing Authentication.
- [ ] Testing Authorization.
- [ ] Testing Admin User Management.
- [ ] Testing Profile.
- [ ] Integrasi dengan modul anggota 2, 3, dan 4.

Urutan pengerjaan yang disarankan
Prioritas pengerjaan
1. Fondasi
   
   Setup project, PostgreSQL, tabel User.
2. Authentication
   
   Register → Login → Logout.
3. Security
   
   Authentication → Authorization → Role.
4. User Management
   
   List → Search → Sorting → Pagination → Delete.
5. Profile
   
   View Profile → Edit Profile → Change Password.
6. Testing & Integration
   
   Tes semua fitur dan hubungkan dengan anggota lain.