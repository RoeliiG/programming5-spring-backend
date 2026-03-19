document.addEventListener('DOMContentLoaded', () => {
    const addForm = document.getElementById('add-property-form');
    if (addForm) {
        addForm.addEventListener('submit', handleAddProperty);
    }
});

async function handleAddProperty(e) {
    e.preventDefault();
    const form = e.target;
    const submitBtn = form.querySelector('button[type="submit"]');
    clearFormErrors(form);

    const payload = {
        title: form.querySelector('#new-title').value.trim(),
        price: parseFloat(form.querySelector('#new-price').value),
        sizeSqM: parseInt(form.querySelector('#new-size').value),
        propertyType: form.querySelector('#new-type').value,
        available: form.querySelector('#new-available').checked,
        imageUrl: form.querySelector('#new-imageUrl').value.trim() || null
    };

    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';

    try {
        const resp = await fetch('/api/properties', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json',
                'X-XSRF-TOKEN': getCsrfToken()
            },
            body: JSON.stringify(payload)
        });

        if (resp.status === 201) {
            const property = await resp.json();
            addPropertyCard(property);
            form.reset();
            form.querySelector('#new-available').checked = true;
            showAlert('success', `Property "${escapeHtml(property.title)}" created successfully!`);
            updatePropertyCount(1);
        } else if (resp.status === 400) {
            const error = await resp.json();
            showAlert('danger', escapeHtml(error.message));
        } else {
            showAlert('danger', 'Unexpected error occurred.');
        }
    } catch (err) {
        showAlert('danger', 'Network error: ' + escapeHtml(err.message));
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="bi bi-plus-circle me-2"></i>Add Property';
    }
}

function addPropertyCard(property) {
    const grid = document.getElementById('properties-grid');
    if (!grid) return;

    // Remove empty state if present
    const emptyState = document.getElementById('empty-state');
    if (emptyState) emptyState.remove();

    // Ensure grid container is visible
    const gridContainer = document.getElementById('properties-container');
    if (gridContainer) gridContainer.style.display = '';

    const col = document.createElement('div');
    col.className = 'col';
    col.id = `property-card-${property.id}`;

    const availableBadge = property.available
        ? '<span class="badge bg-success ms-1">Available</span>'
        : '<span class="badge bg-danger ms-1">Sold</span>';

    col.innerHTML = `
        <div class="card h-100 shadow-sm">
            <img src="${property.imageUrl || 'https://images.unsplash.com/photo-1560518883-ce09059eeffa?w=400'}"
                 class="card-img-top" style="height: 200px; object-fit: cover;"
                 alt="${escapeHtml(property.title)}">
            <div class="card-body d-flex flex-column">
                <h5 class="card-title">${escapeHtml(property.title)}</h5>
                <p class="card-text text-primary fw-bold fs-5">
                    <i class="bi bi-currency-euro"></i>
                    ${Number(property.price).toLocaleString('de-DE')}
                </p>
                <p class="card-text text-muted mb-2">
                    <i class="bi bi-rulers me-1"></i>${property.sizeSqM} m²
                </p>
                <div class="mb-3">
                    <span class="badge bg-secondary">${escapeHtml(property.propertyType)}</span>
                    ${availableBadge}
                </div>
                <a href="/properties/${property.id}" class="btn btn-outline-primary mt-auto">
                    <i class="bi bi-eye me-2"></i>View Details
                </a>
            </div>
        </div>`;

    grid.prepend(col);
}

function updatePropertyCount(delta) {
    const countEl = document.getElementById('property-count');
    if (countEl) {
        const current = parseInt(countEl.textContent) || 0;
        countEl.textContent = current + delta;
    }
}

function showAlert(type, message) {
    const container = document.getElementById('ajax-alerts');
    if (!container) return;

    const alert = document.createElement('div');
    alert.className = `alert alert-${type} alert-dismissible fade show`;
    alert.innerHTML = `
        <i class="bi bi-${type === 'success' ? 'check-circle' : 'exclamation-triangle'}-fill me-2"></i>
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>`;
    container.prepend(alert);

    setTimeout(() => alert.remove(), 5000);
}

function clearFormErrors(form) {
    form.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/** Reads the XSRF-TOKEN cookie set by Spring Security's CookieCsrfTokenRepository. */
function getCsrfToken() {
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : '';
}
