const slides = document.querySelectorAll(".slide");
const prevBtn = document.getElementById("prevBtn");
const nextBtn = document.getElementById("nextBtn");
const dotsContainer = document.getElementById("slideDots");

let currentSlide = 0;
let slideInterval;


// membuat dots slideshow
slides.forEach((slide, index) => {

    const dot = document.createElement("button");

    dot.classList.add("dot");

    dot.addEventListener("click", () => {
        showSlide(index);
        resetInterval();
    });

    dotsContainer.appendChild(dot);

});

const dots = document.querySelectorAll(".dot");


// menampilkan slide
function showSlide(index) {

    // mengatur index agar kembali ke awal/akhir
    currentSlide = (index + slides.length) % slides.length;

    // mengaktifkan slide dan dot yang dipilih
    slides.forEach((slide, i) => {
        slide.classList.toggle("active", i === currentSlide);
        dots[i].classList.toggle("active", i === currentSlide);
    });

}


// navigasi untuk slide
nextBtn.addEventListener("click", () => {
    showSlide(currentSlide + 1);
    resetInterval();
});

prevBtn.addEventListener("click", () => {
    showSlide(currentSlide - 1);
    resetInterval();
});


// slideshow otomatis interval 3 detik
function resetInterval() {

    clearInterval(slideInterval);

    slideInterval = setInterval(() => {
        showSlide(currentSlide + 1);
    }, 3000);

}


// Tampilkan slide pertama dan mulai slideshow
showSlide(0);
resetInterval();