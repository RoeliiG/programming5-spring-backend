document.addEventListener('DOMContentLoaded', () => {
    const propertyId = document.getElementById('property-data').dataset.propertyId;

    loadAgents(propertyId);

    const deleteBtn = document.getElementById('btn-delete-property');
    if (deleteBtn) {
        deleteBtn.addEventListener('click', () => deleteProperty(propertyId));
    }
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
                    ${error.message}
                </div>`;
        } else {
            container.innerHTML = `
                <div class="alert alert-danger mt-2">
                    <i class="bi bi-exclamation-triangle me-2"></i>
                    Unexpected error loading agents (status ${resp.status}).
                </div>`;
        }
    } catch (err) {
        container.innerHTML = `
            <div class="alert alert-danger mt-2">
                <i class="bi bi-exclamation-triangle me-2"></i>
                Failed to load agents: ${err.message}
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

async function deleteProperty(propertyId) {
    if (!confirm('Are you sure you want to delete this property?')) {
        return;
    }

    const deleteBtn = document.getElementById('btn-delete-property');
    deleteBtn.disabled = true;
    deleteBtn.innerHTML = '<i class="bi bi-hourglass-split me-2"></i>Deleting...';

    try {
        const resp = await fetch(`/api/properties/${propertyId}`, {
            method: 'DELETE'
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
