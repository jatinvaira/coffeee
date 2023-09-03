let menu = document.querySelector('#menu-btn');
let navbar = document.querySelector('.navbar');

if (menu && navbar) {
    menu.onclick = () => {
        menu.classList.toggle('fa-times');
        navbar.classList.toggle('active');
    };

    window.onscroll = () => {
        menu.classList.remove('fa-times');
        navbar.classList.remove('active');
    };
}

document.querySelectorAll('.image-slider img').forEach(image => {
    image.onclick = () => {
        const mainImg = document.querySelector('.main-home-image');
        if (mainImg) {
            mainImg.src = image.getAttribute('src');
        }
    };
});

if (typeof Swiper !== 'undefined' && document.querySelector('.review-slider')) {
    new Swiper('.review-slider', {
        spaceBetween: 20,
        pagination: {
            el: '.swiper-pagination',
            clickable: true,
        },
        loop: true,
        grabCursor: true,
        autoplay: {
            delay: 7500,
            disableOnInteraction: false,
        },
        breakpoints: {
            0: { slidesPerView: 1 },
            768: { slidesPerView: 2 }
        },
    });
}
