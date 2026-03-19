document.addEventListener('DOMContentLoaded', () => {
    const propertyId = document.getElementById('property-data').dataset.propertyId;

    loadAgents(propertyId);

    const deleteBtn = document.getElementById('btn-delete-property');
    if (deleteBtn) {
        deleteBtn.addEventListener('click', () => deleteProperty(propertyId));
    }

    // Inline editing
    setupInlineEditing(propertyId);
});

async function loadAgents(propertyId) {
    const container = document.getElementById('agents-container');

    try {
        const resp = await fetch(`/api/properties/${propertyId}/agents`, {
            headers: {'Accept': 'application/json'}
        });

        if (resp.status === 200) {
            const agents = await resp.json();
            renderAgents(container, agents);
        } else if (resp.status === 204) {
            container.innerHTML = `
                <div class="alert alert-secondary mt-2">
                    <i class="bi bi-info-circle me-2"></i>
                    No agents linked to this property yet.
                </div>`;
        } else if (resp.status === 404) {
            const error = await resp.json();
            container.innerHTML = `
                <div class="alert alert-danger mt-2">
                    <i class="bi bi-exclamation-triangle me-2"></i>
                    ${escapeHtml(error.message)}
                </div>`;
        } else {
            container.innerHTML = `
                <div class="alert alert-danger mt-2">
                    <i class="bi bi-exclamation-triangle me-2"></i>
                    Unexpected error loading agents (status ${escapeHtml(String(resp.status))}).
                </div>`;
        }
    } catch (err) {
        container.innerHTML = `
            <div class="alert alert-danger mt-2">
                <i class="bi bi-exclamation-triangle me-2"></i>
                Failed to load agents: ${escapeHtml(err.message)}
            </div>`;
    }
}

function renderAgents(container, agents) {
    let html = '<ul class="list-group mt-2">';
    for (const agent of agents) {
        html += `
            <li class="list-group-item d-flex align-items-center">
                <i class="bi bi-person-circle me-2 text-primary"></i>
                <a href="/agents/${agent.id}">${escapeHtml(agent.name)}</a>
                <span class="badge bg-info ms-2">${escapeHtml(agent.agentType)}</span>
            </li>`;
    }
    html += '</ul>';
    container.innerHTML = html;
}

function setupInlineEditing(propertyId) {
    const editBtn = document.getElementById('btn-edit-property');
    const saveBtn = document.getElementById('btn-save-property');
    const cancelBtn = document.getElementById('btn-cancel-edit');

    if (!editBtn) return;

    // Store original values for cancel
    let originalValues = {};

    editBtn.addEventListener('click', () => {
        originalValues = captureCurrentValues();
        toggleEditMode(true);
    });

    cancelBtn.addEventListener('click', () => {
        restoreValues(originalValues);
        toggleEditMode(false);
        clearEditFeedback();
    });

    saveBtn.addEventListener('click', () => saveChanges(propertyId, originalValues));
}

function captureCurrentValues() {
    return {
        title: document.getElementById('edit-title').value,
        price: document.getElementById('edit-price').value,
        sizeSqM: document.getElementById('edit-size').value,
        available: document.getElementById('edit-available').checked
    };
}

function restoreValues(values) {
    document.getElementById('edit-title').value = values.title;
    document.getElementById('edit-price').value = values.price;
    document.getElementById('edit-size').value = values.sizeSqM;
    document.getElementById('edit-available').checked = values.available;
}

function toggleEditMode(editing) {
    const fields = document.querySelectorAll('.edit-field');
    const displays = document.querySelectorAll('.display-field');
    const editBtn = document.getElementById('btn-edit-property');
    const saveBtn = document.getElementById('btn-save-property');
    const cancelBtn = document.getElementById('btn-cancel-edit');

    fields.forEach(f => f.style.display = editing ? '' : 'none');
    displays.forEach(d => d.style.display = editing ? 'none' : '');
    editBtn.style.display = editing ? 'none' : '';
    saveBtn.style.display = editing ? '' : 'none';
    cancelBtn.style.display = editing ? '' : 'none';
}

async function saveChanges(propertyId, originalValues) {
    const saveBtn = document.getElementById('btn-save-property');
    clearEditFeedback();

    const newTitle = document.getElementById('edit-title').value.trim();
    const newPrice = parseFloat(document.getElementById('edit-price').value);
    const newSize = parseInt(document.getElementById('edit-size').value);
    const newAvailable = document.getElementById('edit-available').checked;

    // Build patch payload with only changed fields
    const patch = {};
    if (newTitle !== originalValues.title) patch.title = newTitle;
    if (String(newPrice) !== originalValues.price) patch.price = newPrice;
    if (String(newSize) !== originalValues.sizeSqM) patch.sizeSqM = newSize;
    if (newAvailable !== originalValues.available) patch.available = newAvailable;

    if (Object.keys(patch).length === 0) {
        toggleEditMode(false);
        return;
    }

    saveBtn.disabled = true;
    saveBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';

    try {
        const resp = await fetch(`/api/properties/${propertyId}`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json',
                'X-XSRF-TOKEN': getCsrfToken()
            },
            body: JSON.stringify(patch)
        });

        if (resp.status === 200) {
            const updated = await resp.json();
            applyUpdatedValues(updated);
            toggleEditMode(false);
            showEditFeedback('success', 'Property updated successfully!');
        } else if (resp.status === 400) {
            const error = await resp.json();
            showEditFeedback('danger', escapeHtml(error.message));
        } else if (resp.status === 404) {
            const error = await resp.json();
            showEditFeedback('danger', escapeHtml(error.message));
        } else {
            showEditFeedback('danger', 'Unexpected error occurred.');
        }
    } catch (err) {
        showEditFeedback('danger', 'Network error: ' + escapeHtml(err.message));
    } finally {
        saveBtn.disabled = false;
        saveBtn.innerHTML = '<i class="bi bi-check-lg me-2"></i>Save';
    }
}

function applyUpdatedValues(property) {
    // Update display fields
    const titleDisplay = document.getElementById('display-title');
    if (titleDisplay) titleDisplay.textContent = property.title;

    const priceDisplay = document.getElementById('display-price');
    if (priceDisplay) priceDisplay.textContent = Number(property.price).toLocaleString('de-DE', {minimumFractionDigits: 2, maximumFractionDigits: 2});

    const sizeDisplay = document.getElementById('display-size');
    if (sizeDisplay) sizeDisplay.textContent = property.sizeSqM + ' m²';

    const availableBadge = document.getElementById('display-available');
    if (availableBadge) {
        if (property.available) {
            availableBadge.className = 'badge bg-success fs-6';
            availableBadge.textContent = 'Available';
        } else {
            availableBadge.className = 'badge bg-danger fs-6';
            availableBadge.textContent = 'Sold';
        }
    }

    // Update edit fields to reflect saved values
    document.getElementById('edit-title').value = property.title;
    document.getElementById('edit-price').value = property.price;
    document.getElementById('edit-size').value = property.sizeSqM;
    document.getElementById('edit-available').checked = property.available;
}

function showEditFeedback(type, message) {
    const container = document.getElementById('edit-feedback');
    if (!container) return;
    container.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show mt-3">
            <i class="bi bi-${type === 'success' ? 'check-circle' : 'exclamation-triangle'}-fill me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>`;
    setTimeout(() => { container.innerHTML = ''; }, 5000);
}

function clearEditFeedback() {
    const container = document.getElementById('edit-feedback');
    if (container) container.innerHTML = '';
}

async function deleteProperty(propertyId) {
    if (!confirm('Are you sure you want to delete this property?')) {
        return;
    }

    const deleteBtn = document.getElementById('btn-delete-property');
    deleteBtn.disabled = true;
    deleteBtn.innerHTML = '<i class="bi bi-hourglass-split me-2"></i>Deleting...';

    try {
        const resp = await fetch(`/api/properties/${propertyId}`, {
            method: 'DELETE',
            headers: { 'X-XSRF-TOKEN': getCsrfToken() }
        });

        if (resp.status === 204) {
            document.getElementById('property-card').innerHTML = `
                <div class="card-body">
                    <div class="alert alert-success mb-0">
                        <i class="bi bi-check-circle me-2"></i>
                        Property deleted successfully.
                        <a href="/properties" class="alert-link ms-2">Back to properties</a>
                    </div>
                </div>`;
        } else if (resp.status === 404) {
            const error = await resp.json();
            showDeleteError(deleteBtn, error.message);
        } else {
            const error = await resp.json();
            showDeleteError(deleteBtn, error.message || 'Unexpected error occurred.');
        }
    } catch (err) {
        showDeleteError(deleteBtn, 'Network error: ' + err.message);
    }
}

function showDeleteError(btn, message) {
    btn.disabled = false;
    btn.innerHTML = '<i class="bi bi-trash me-2"></i>Delete Property';

    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-danger mt-3';
    alertDiv.innerHTML = `<i class="bi bi-exclamation-triangle me-2"></i>${escapeHtml(message)}`;
    btn.parentElement.appendChild(alertDiv);

    setTimeout(() => alertDiv.remove(), 5000);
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
