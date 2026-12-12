// Mengambil elemen input kata kunci pencarian berdasarkan ID
const searchInput = document.getElementById("searchInput");
// Mengambil tombol pencarian berdasarkan ID
const searchButton = document.getElementById("searchButton");
// Mengambil seluruh checkbox kategori lalu mengubahnya menjadi Array agar bisa memakai metode array (.filter, .map)
const categoryCheckboxes = [...document.querySelectorAll(".category-options input")];
// Mengambil seluruh kartu resep lalu mengubahnya menjadi Array
const recipeCards = [...document.querySelectorAll(".recipe-card")];
// Mengambil elemen pesan yang muncul saat tidak ada resep cocok
const emptyMessage = document.getElementById("emptyMessage");
// Mengambil wadah kontrol paginasi
const pagination = document.getElementById("pagination");
// Mengambil tombol halaman sebelumnya
const prevButton = document.getElementById("prevButton");
// Mengambil tombol halaman berikutnya
const nextButton = document.getElementById("nextButton");
// Mengambil elemen teks penunjuk halaman aktif dan total halaman
const pageInfo = document.getElementById("pageInfo");

// Mengambil elemen kontainer utama modal resep
const recipeModal = document.getElementById("recipeModal");
// Mengambil elemen lapisan latar gelap (overlay) di belakang kotak modal
const modalOverlay = document.getElementById("modalOverlay");
// Mengambil tombol tutup (close) di dalam modal
const closeModalBtn = document.getElementById("closeModalBtn");
// Mengambil elemen gambar di dalam modal
const modalImage = document.getElementById("modalImage");
// Mengambil elemen judul resep di dalam modal
const modalTitle = document.getElementById("modalTitle");
// Mengambil elemen wadah daftar kategori di dalam modal
const modalCategories = document.getElementById("modalCategories");
// Mengambil elemen deskripsi singkat di dalam modal
const modalDescription = document.getElementById("modalDescription");
// Mengambil elemen instruksi memasak di dalam modal
const modalInstructions = document.getElementById("modalInstructions");

// Menetapkan jumlah maksimal kartu resep yang tampil per halaman
const recipesPerPage = 3;
// Menyimpan nomor halaman yang sedang aktif (awal: halaman 1)
let currentPage = 1;
// Menyimpan hasil penyaringan kartu resep yang sesuai pencarian & kategori
let filteredRecipes = [];

// Memfilter kartu resep, menghitung paginasi, dan memperbarui tampilan daftar
function updateRecipes(resetPage = true) {
    // Mengatur ulang ke halaman 1 jika dipicu oleh perubahan filter/pencarian
    if (resetPage) currentPage = 1;

    // Menormalkan kata kunci pencarian (huruf kecil & tanpa spasi tepi)
    const keyword = searchInput.value.toLowerCase().trim();
    // Mengambil nilai kategori yang sedang dicentang pengguna
    const selected = categoryCheckboxes.filter(cb => cb.checked).map(cb => cb.value);

    // Menyaring kartu resep yang cocok dengan kata kunci dan memuat semua kategori terpilih
    filteredRecipes = recipeCards.filter(card => {
        const text = `${card.dataset.title} ${card.dataset.description}`.toLowerCase();
        const cats = card.dataset.categories.split(",");
        return text.includes(keyword) && selected.every(cat => cats.includes(cat));
    });

    // Menghitung total halaman berdasarkan jumlah hasil filter
    const totalPages = Math.ceil(filteredRecipes.length / recipesPerPage);
    // Menentukan batas indeks awal dan akhir data pada halaman aktif
    const start = (currentPage - 1) * recipesPerPage;
    const end = start + recipesPerPage;

    // Menyembunyikan semua kartu terlebih dahulu lalu menampilkan hanya kartu pada halaman aktif
    recipeCards.forEach(card => (card.style.display = "none"));
    filteredRecipes.slice(start, end).forEach(card => (card.style.display = "block"));

    // Menampilkan pesan kosong bila tidak ada resep yang cocok
    emptyMessage.style.display = filteredRecipes.length === 0 ? "block" : "none";
    // Menyembunyikan bar paginasi jika hasil hanya 1 halaman atau kosong
    pagination.style.display = totalPages <= 1 ? "none" : "flex";
    // Memperbarui informasi posisi halaman
    pageInfo.textContent = `Page ${currentPage} of ${totalPages}`;
    // Mengatur status aktif/nonaktif tombol Prev dan Next
    prevButton.disabled = currentPage === 1;
    nextButton.disabled = currentPage >= totalPages;
}

// Membuka atau menutup modal detail resep dan mengisi datanya dari kartu yang dipilih
function toggleModal(show, card = null) {
    // Keluar lebih awal jika elemen modal tidak tersedia di halaman
    if (!recipeModal) return;

    // Mengisi konten modal ketika modal dibuka dengan data kartu resep
    if (show && card) {
        const img = card.querySelector("img");
        modalImage.src = img?.getAttribute("src") || "";
        modalImage.alt = img?.alt || card.dataset.title || "";
        modalTitle.textContent = card.dataset.title || "";
        modalDescription.textContent = card.dataset.description || "";
        modalInstructions.textContent = card.dataset.instructions || "Instructions are not available yet.";
        modalCategories.innerHTML = [...card.querySelectorAll(".recipe-categories span")]
            .map(s => `<span>${s.textContent}</span>`)
            .join("");
    }

    // Mengaktifkan/menonaktifkan kelas visual modal dan memperbarui status aksesibilitas
    recipeModal.classList.toggle("active", show);
    recipeModal.setAttribute("aria-hidden", String(!show));
}

// Berpindah halaman sebanyak `step` (-1 untuk sebelumnya, +1 untuk berikutnya) jika masih dalam rentang valid
function changePage(step) {
    const totalPages = Math.ceil(filteredRecipes.length / recipesPerPage);
    const next = currentPage + step;
    if (next >= 1 && next <= totalPages) {
        currentPage = next;
        updateRecipes(false);
    }
}

// Menangani klik pembuka modal ('.view-recipe') serta penutup modal (overlay atau tombol close)
document.addEventListener("click", e => {
    const viewLink = e.target.closest(".view-recipe");
    if (viewLink) {
        e.preventDefault();
        toggleModal(true, viewLink.closest(".recipe-card"));
    } else if (e.target === modalOverlay || e.target === closeModalBtn) {
        toggleModal(false);
    }
});

// Menutup modal aktif saat tombol Escape ditekan
document.addEventListener("keydown", e => {
    if (e.key === "Escape" && recipeModal?.classList.contains("active")) toggleModal(false);
});

// Menjalankan pencarian dan mereset ke halaman 1 saat menekan Enter di input pencarian
searchInput.addEventListener("keydown", e => {
    if (e.key === "Enter") {
        e.preventDefault();
        updateRecipes(true);
    }
});

// Menjalankan pencarian dan mereset ke halaman 1 saat tombol cari diklik
searchButton.addEventListener("click", () => updateRecipes(true));
// Memperbarui filter dan mereset ke halaman 1 setiap kali checkbox kategori diubah
categoryCheckboxes.forEach(cb => cb.addEventListener("change", () => updateRecipes(true)));
// Memindahkan ke halaman sebelumnya tanpa mereset halaman
prevButton.addEventListener("click", () => changePage(-1));
// Memindahkan ke halaman berikutnya tanpa mereset halaman
nextButton.addEventListener("click", () => changePage(1));

// Menjalankan render dan filter awal saat skrip dimuat
updateRecipes(true);