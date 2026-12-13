const searchInput = document.getElementById("searchInput");
const searchButton = document.getElementById("searchButton");
const categoryCheckboxes = document.querySelectorAll(".category-options input");
const recipeCards = document.querySelectorAll(".recipe-card");

const emptyMessage = document.getElementById("emptyMessage");
const pagination = document.getElementById("pagination");
const prevButton = document.getElementById("prevButton");
const nextButton = document.getElementById("nextButton");
const pageInfo = document.getElementById("pageInfo");

// Elemen untuk modal pop-up detail resep
const recipeModal = document.getElementById("recipeModal");
const modalOverlay = document.getElementById("modalOverlay");
const closeModalBtn = document.getElementById("closeModalBtn");
const modalImage = document.getElementById("modalImage");
const modalTitle = document.getElementById("modalTitle");
const modalCategories = document.getElementById("modalCategories");
const modalDescription = document.getElementById("modalDescription");
const modalInstructions = document.getElementById("modalInstructions");


// paginasi
const recipesPerPage = 3; // Jumlah maksimal resep per halaman
let currentPage = 1;      // Halaman aktif saat ini
let filteredRecipes = []; // Menyimpan resep yang lolos pencarian/filter


// fungsi filter resep
function filterRecipes() {
    // ambil kata kunci pencarian (huruf kecil dan tanpa spasi berlebih)
    const keyword = searchInput.value.toLowerCase().trim();

    // ambil daftar kategori yang sedang dicentang
    const selectedCategories = [];
    for (let i = 0; i < categoryCheckboxes.length; i++) {
        if (categoryCheckboxes[i].checked) {
            selectedCategories.push(categoryCheckboxes[i].value);
        }
    }

    // kosongkan hasil filter sebelumnya
    filteredRecipes = [];

    // cek satu per satu kartu resep
    for (let i = 0; i < recipeCards.length; i++) {
        const card = recipeCards[i];
        const title = card.dataset.title.toLowerCase();
        const description = card.dataset.description.toLowerCase();
        const categories = card.dataset.categories.split(",");

        // cek apakah judul atau deskripsi mengandung kata kunci
        const matchesKeyword = title.includes(keyword) || description.includes(keyword);

        // cek apakah semua kategori yang dicentang ada di resep ini
        let matchesCategory = true;
        for (let j = 0; j < selectedCategories.length; j++) {
            if (!categories.includes(selectedCategories[j])) {
                matchesCategory = false;
                break;
            }
        }

        // jika cocok keduanya, masukkan ke daftar filteredRecipes
        if (matchesKeyword && matchesCategory) {
            filteredRecipes.push(card);
        }
    }

    // Setiap kali filter berubah, kembalikan ke halaman 1
    currentPage = 1;
    displayRecipes();
}


// fungsi menampilkan resep dan paginasi
function displayRecipes() {
    // sembunyikan semua kartu resep terlebih dahulu
    for (let i = 0; i < recipeCards.length; i++) {
        recipeCards[i].style.display = "none";
    }

    const totalRecipes = filteredRecipes.length;
    const totalPages = Math.ceil(totalRecipes / recipesPerPage);

    // hitung indeks awal dan akhir untuk halaman saat ini
    const startIndex = (currentPage - 1) * recipesPerPage;
    const endIndex = startIndex + recipesPerPage;

    // tampilkan hanya kartu resep yang masuk di halaman saat ini
    for (let i = startIndex; i < endIndex && i < totalRecipes; i++) {
        filteredRecipes[i].style.display = "block";
    }

    // tampilkan pesan kosong jika tidak ada resep yang cocok
    if (totalRecipes === 0) {
        emptyMessage.style.display = "block";
    } else {
        emptyMessage.style.display = "none";
    }

    //sSembunyikan pagination jika hanya ada 1 halaman atau kosong
    if (totalPages <= 1) {
        pagination.style.display = "none";
    } else {
        pagination.style.display = "flex";
    }

    // perbarui tulisan halaman dan status tombol Prev/Next
    pageInfo.textContent = "Page " + currentPage + " of " + totalPages;
    prevButton.disabled = currentPage === 1;
    nextButton.disabled = currentPage >= totalPages;
}


// fungsi buka dan tutup modal pop-up
function openModal(card) {
    if (!recipeModal) return;

    const img = card.querySelector("img");
    modalImage.src = img ? img.getAttribute("src") : "";
    modalImage.alt = img ? img.alt : card.dataset.title;
    modalTitle.textContent = card.dataset.title || "";
    modalDescription.textContent = card.dataset.description || "";
    modalInstructions.textContent = card.dataset.instructions || "Instructions are not available yet.";

    // kosongkan kategori lama di modal, lalu isi ulang dari kartu 
    modalCategories.innerHTML = "";
    const categorySpans = card.querySelectorAll(".recipe-categories span");
    for (let i = 0; i < categorySpans.length; i++) {
        const badge = document.createElement("span");
        badge.textContent = categorySpans[i].textContent;
        modalCategories.appendChild(badge);
    }

    recipeModal.classList.add("active");
    recipeModal.setAttribute("aria-hidden", "false");
}

function closeModal() {
    if (!recipeModal) return;

    recipeModal.classList.remove("active");
    recipeModal.setAttribute("aria-hidden", "true");
}


// event listener 
// klik tombol "View Recipe" di setiap kartu
for (let i = 0; i < recipeCards.length; i++) {
    const card = recipeCards[i];
    const viewLink = card.querySelector(".view-recipe");
    if (viewLink) {
        viewLink.addEventListener("click", function (event) {
            event.preventDefault();
            openModal(card);
        });
    }
}

// tutup modal saat klik tombol X atau latar gelap
if (closeModalBtn) {
    closeModalBtn.addEventListener("click", closeModal);
}
if (modalOverlay) {
    modalOverlay.addEventListener("click", closeModal);
}

// tutup modal saat tekan tombol Escape
document.addEventListener("keydown", function (event) {
    if (event.key === "Escape" && recipeModal && recipeModal.classList.contains("active")) {
        closeModal();
    }
});

// pencarian saat klik tombol Search
searchButton.addEventListener("click", function () {
    filterRecipes();
});

// pencarian saat tekan Enter di kotak pencarian
searchInput.addEventListener("keydown", function (event) {
    if (event.key === "Enter") {
        event.preventDefault();
        filterRecipes();
    }
});

// filter otomatis saat checkbox kategori diubah
for (let i = 0; i < categoryCheckboxes.length; i++) {
    categoryCheckboxes[i].addEventListener("change", function () {
        filterRecipes();
    });
}

// tombol halaman sebelumnya (Previous)
prevButton.addEventListener("click", function () {
    if (currentPage > 1) {
        currentPage--;
        displayRecipes();
    }
});

// tombol halaman berikutnya (Next)
nextButton.addEventListener("click", function () {
    const totalPages = Math.ceil(filteredRecipes.length / recipesPerPage);
    if (currentPage < totalPages) {
        currentPage++;
        displayRecipes();
    }
});


// tampilan awal saat halaman dibuka
filterRecipes();