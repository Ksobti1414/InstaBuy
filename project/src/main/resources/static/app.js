const apiBase = '';

const createOrderBtn = document.getElementById('createOrderBtn');
const refreshOrdersBtn = document.getElementById('refreshOrdersBtn');
const createInventoryBtn = document.getElementById('createInventoryBtn');
const refreshInventoryBtn = document.getElementById('refreshInventoryBtn');
const ordersOutput = document.getElementById('ordersOutput');
const inventoryOutput = document.getElementById('inventoryOutput');

createOrderBtn.addEventListener('click', async () => {
    const payload = {
        customerId: document.getElementById('customerId').value,
        productId: document.getElementById('orderProductId').value,
        quantity: Number(document.getElementById('quantity').value),
        totalPrice: Number(document.getElementById('totalPrice').value),
        status: 'PENDING'
    };
    try {
        const response = await fetch(`${apiBase}/orders`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await response.json();
        ordersOutput.textContent = JSON.stringify([data], null, 2);
        loadOrders();
    } catch (error) {
        ordersOutput.textContent = 'Error creating order: ' + error;
    }
});

refreshOrdersBtn.addEventListener('click', () => loadOrders());
createInventoryBtn.addEventListener('click', async () => {
    const payload = {
        productId: document.getElementById('inventoryProductId').value,
        productName: document.getElementById('inventoryProductName').value,
        quantityAvailable: Number(document.getElementById('inventoryQuantity').value),
        unitPrice: Number(document.getElementById('inventoryUnitPrice').value)
    };
    try {
        const response = await fetch(`${apiBase}/inventory`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await response.json();
        inventoryOutput.textContent = JSON.stringify([data], null, 2);
        loadInventory();
    } catch (error) {
        inventoryOutput.textContent = 'Error creating inventory: ' + error;
    }
});

refreshInventoryBtn.addEventListener('click', () => loadInventory());

async function loadOrders() {
    try {
        const response = await fetch(`${apiBase}/orders`);
        const data = await response.json();
        ordersOutput.textContent = JSON.stringify(data, null, 2);
    } catch (error) {
        ordersOutput.textContent = 'Error loading orders: ' + error;
    }
}

async function loadInventory() {
    try {
        const response = await fetch(`${apiBase}/inventory`);
        const data = await response.json();
        inventoryOutput.textContent = JSON.stringify(data, null, 2);
    } catch (error) {
        inventoryOutput.textContent = 'Error loading inventory: ' + error;
    }
}

loadOrders();
loadInventory();
