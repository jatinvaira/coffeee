function showToast(message) {
    const toast = document.getElementById('toast-notification');
    if (!toast) return;
    toast.textContent = message;
    toast.classList.add('show');
    clearTimeout(toast._hideTimer);
    toast._hideTimer = setTimeout(() => {
        toast.classList.remove('show');
    }, 2600);
}

function getCsrfToken() {
    const meta = document.querySelector('meta[name="csrf-token"]');
    return meta ? meta.getAttribute('content') : '';
}

async function addToCartAjax(event, form) {
    event.preventDefault();
    const formData = new URLSearchParams(new FormData(form));
    try {
        const response = await fetch(form.action, {
            method: 'POST',
            headers: {
                'X-Requested-With': 'XMLHttpRequest',
                'X-CSRF-Token': getCsrfToken(),
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: formData.toString()
        });
        if (response.status === 401) {
            window.location.href = form.dataset.loginUrl || 'login';
            return false;
        }
        const data = await response.json();
        if (data.ok) {
            const badge = document.getElementById('cart-count');
            if (badge) {
                badge.textContent = data.cartCount;
            }
            showToast(data.message || 'Added to cart!');
        } else {
            showToast(data.message || 'Could not add item.');
        }
    } catch (e) {
        form.submit();
    }
    return false;
}

function filterMenuClient(selectedCategory) {
    const categoryInput = document.getElementById('menu-category-input');
    if (categoryInput) {
        categoryInput.value = selectedCategory;
    }
    document.querySelectorAll('.filter-pill').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.category === selectedCategory);
    });
    applyMenuFilters();
}

function applyMenuFilters() {
    const searchInput = document.getElementById('menu-search-input');
    const categoryInput = document.getElementById('menu-category-input');
    const query = searchInput ? searchInput.value.trim().toLowerCase() : '';
    const activeCat = categoryInput ? categoryInput.value : 'All';

    document.querySelectorAll('.menu-product-card').forEach(card => {
        const name = (card.dataset.name || '').toLowerCase();
        const desc = (card.dataset.desc || '').toLowerCase();
        const cat = card.dataset.category || '';
        const matchesQuery = !query || name.includes(query) || desc.includes(query);
        const matchesCategory = activeCat === 'All' || cat === activeCat;
        card.style.display = (matchesQuery && matchesCategory) ? 'flex' : 'none';
    });
}
