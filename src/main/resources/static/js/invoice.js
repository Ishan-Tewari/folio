// invoice.js — Client-side logic for invoice creation

const lineItems = [];
let searchTimeout = null;

// Debounced item search
document.getElementById('itemSearch').addEventListener('input', function () {
    clearTimeout(searchTimeout);
    const query = this.value.trim();
    if (query.length < 2) {
        hideResults();
        return;
    }
    searchTimeout = setTimeout(() => fetchItems(query), 300);
});

function fetchItems(query) {
    fetch('/items/search?query=' + encodeURIComponent(query))
        .then(r => r.json())
        .then(items => renderSearchResults(items))
        .catch(() => hideResults());
}

function renderSearchResults(items) {
    const container = document.getElementById('searchResults');
    container.innerHTML = '';
    if (!items.length) {
        container.style.display = 'none';
        return;
    }
    items.forEach(item => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'list-group-item list-group-item-action d-flex justify-content-between align-items-center';
        btn.innerHTML = `
            <div>
                <span class="fw-semibold">${escapeHtml(item.name)}</span>
                <span class="badge ms-2 badge-${item.type.toLowerCase()}">${item.type}</span>
                <small class="text-muted ms-2">Shelf: ${escapeHtml(item.shelf)}</small>
            </div>
            <div class="text-end">
                <span class="text-success fw-semibold">₹${item.price}</span>
                <small class="text-muted ms-2">Stock: ${item.quantity}</small>
            </div>`;
        btn.onclick = () => addLineItem(item);
        container.appendChild(btn);
    });
    container.style.display = '';
}

function hideResults() {
    document.getElementById('searchResults').style.display = 'none';
}

function addLineItem(item) {
    const existing = lineItems.find(li => li.itemId === item.id);
    if (existing) {
        existing.quantity++;
        refreshTable();
    } else {
        lineItems.push({ itemId: item.id, name: item.name, type: item.type, price: parseFloat(item.price), quantity: 1, maxQty: item.quantity });
        refreshTable();
    }
    document.getElementById('itemSearch').value = '';
    hideResults();
}

function removeLineItem(idx) {
    lineItems.splice(idx, 1);
    refreshTable();
}

function updateQty(idx, val) {
    const qty = parseInt(val);
    if (qty < 1 || isNaN(qty)) return;
    if (qty > lineItems[idx].maxQty) {
        alert('Not enough stock. Available: ' + lineItems[idx].maxQty);
        return;
    }
    lineItems[idx].quantity = qty;
    refreshTable();
}

function refreshTable() {
    const tbody = document.getElementById('lineItemsBody');
    const emptyRow = document.getElementById('emptyRow');

    if (!lineItems.length) {
        tbody.innerHTML = '';
        tbody.appendChild(emptyRow);
        emptyRow.style.display = '';
        updateTotals(0, 0);
        return;
    }
    if (emptyRow) emptyRow.style.display = 'none';

    tbody.innerHTML = '';
    let subtotal = 0;
    let tax = 0;

    lineItems.forEach((li, idx) => {
        const lineTotal = li.price * li.quantity;
        const lineTax = li.type === 'BOOK' ? 0 : lineTotal * 0.18;
        subtotal += lineTotal;
        tax += lineTax;

        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${escapeHtml(li.name)}</td>
            <td><span class="badge badge-${li.type.toLowerCase()}">${li.type}</span></td>
            <td>₹${li.price.toFixed(2)}</td>
            <td><input type="number" class="form-control form-control-sm" value="${li.quantity}"
                       min="1" max="${li.maxQty}" onchange="updateQty(${idx}, this.value)" style="width:70px"/></td>
            <td>₹${lineTotal.toFixed(2)}</td>
            <td><button type="button" class="btn btn-outline-danger btn-sm" onclick="removeLineItem(${idx})">
                <i class="bi bi-trash"></i></button></td>`;
        tbody.appendChild(tr);
    });

    updateTotals(subtotal, tax);
}

function updateTotals(subtotal, tax) {
    document.getElementById('subtotalDisplay').textContent = '₹' + subtotal.toFixed(2);
    document.getElementById('taxDisplay').textContent = '₹' + tax.toFixed(2);
    document.getElementById('totalDisplay').textContent = '₹' + (subtotal + tax).toFixed(2);
}

function submitInvoice() {
    const errEl = document.getElementById('errorAlert');
    errEl.style.display = 'none';

    if (!lineItems.length) {
        errEl.textContent = 'Please add at least one item.';
        errEl.style.display = '';
        return;
    }

    const payload = {
        customerName: document.getElementById('customerName').value.trim() || null,
        customerPhone: document.getElementById('customerPhone').value.trim() || null,
        paymentMethod: document.getElementById('paymentMethod').value,
        lineItems: lineItems.map(li => ({ itemId: li.itemId, quantity: li.quantity }))
    };

    document.getElementById('submitBtn').disabled = true;

    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
    const headers = { 'Content-Type': 'application/json' };
    if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

    fetch('/invoices/create', {
        method: 'POST',
        headers,
        body: JSON.stringify(payload)
    })
    .then(r => r.json())
    .then(data => {
        if (data.error) {
            errEl.textContent = data.error;
            errEl.style.display = '';
            document.getElementById('submitBtn').disabled = false;
        } else {
            window.location.href = '/invoices/' + data.id;
        }
    })
    .catch(() => {
        errEl.textContent = 'An unexpected error occurred.';
        errEl.style.display = '';
        document.getElementById('submitBtn').disabled = false;
    });
}

function escapeHtml(text) {
    if (!text) return '';
    return String(text).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

// Close search dropdown when clicking outside
document.addEventListener('click', function(e) {
    if (!document.getElementById('itemSearch').contains(e.target)) {
        hideResults();
    }
});
