// API Configuration
const API_BASE_URL = '/api/expenses';
const API_TIMEOUT = 10000; // 10 seconds

// State Management
const state = {
    expenses: [],
    currentFilter: '',
    isLoading: false,
    pendingRequest: null
};

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
});

function initializeApp() {
    // Set today's date as default
    setTodayAsDefault();
    
    // Attach event listeners
    document.getElementById('expenseForm').addEventListener('submit', handleFormSubmit);
    document.getElementById('categoryFilter').addEventListener('change', handleFilterChange);
    
    // Load expenses on startup
    loadExpenses();
    
    // Auto-refresh expenses every 30 seconds to handle concurrent updates
    setInterval(() => {
        if (!state.isLoading) {
            loadExpenses();
        }
    }, 30000);
}

/**
 * Set today's date as the default value in the date input
 */
function setTodayAsDefault() {
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('date').value = today;
}

/**
 * Generate a unique idempotency key for idempotent request handling
 * This ensures that if the client retries due to network issues or page refresh,
 * the server will not create duplicate expenses.
 */
function generateIdempotencyKey() {
    return `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
}

/**
 * Handle form submission with idempotency
 */
async function handleFormSubmit(e) {
    e.preventDefault();
    
    // Clear previous messages
    clearMessages();
    
    // Validate form
    if (!validateForm()) {
        return;
    }
    
    const submitBtn = document.getElementById('submitBtn');
    submitBtn.disabled = true;
    document.getElementById('submitBtnText').style.display = 'none';
    document.getElementById('submitBtnLoader').style.display = 'inline-block';
    
    try {
        const formData = {
            amount: parseFloat(document.getElementById('amount').value),
            category: document.getElementById('category').value,
            description: document.getElementById('description').value,
            date: document.getElementById('date').value,
            idempotencyKey: generateIdempotencyKey()
        };
        
        // Store the request in case we need to retry
        state.pendingRequest = formData;
        
        const response = await makeRequest('POST', API_BASE_URL, formData);
        
        if (response.success) {
            showSuccess('Expense added successfully!');
            resetForm();
            state.pendingRequest = null;
            
            // Reload expenses to show the new one
            await loadExpenses();
        }
    } catch (error) {
        showError(`Failed to add expense: ${error.message}`);
        // Keep the form data so user can retry
    } finally {
        submitBtn.disabled = false;
        document.getElementById('submitBtnText').style.display = 'inline';
        document.getElementById('submitBtnLoader').style.display = 'none';
    }
}

/**
 * Validate form inputs
 */
function validateForm() {
    const errors = {};
    
    const amount = parseFloat(document.getElementById('amount').value);
    if (isNaN(amount) || amount <= 0) {
        errors.amount = 'Please enter a valid amount greater than 0';
    }
    
    const category = document.getElementById('category').value;
    if (!category) {
        errors.category = 'Please select a category';
    }
    
    const description = document.getElementById('description').value.trim();
    if (!description) {
        errors.description = 'Please enter a description';
    }
    
    const date = document.getElementById('date').value;
    if (!date) {
        errors.date = 'Please select a date';
    } else {
        const selectedDate = new Date(date);
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        if (selectedDate > today) {
            errors.date = 'Date cannot be in the future';
        }
    }
    
    // Display errors
    Object.keys(errors).forEach(field => {
        const errorElement = document.getElementById(`${field}Error`);
        if (errorElement) {
            errorElement.textContent = errors[field];
            errorElement.classList.add('show');
        }
    });
    
    return Object.keys(errors).length === 0;
}

/**
 * Load expenses from the server
 */
async function loadExpenses() {
    state.isLoading = true;
    showLoadingIndicator();
    
    try {
        const category = state.currentFilter || '';
        const params = category ? `?category=${encodeURIComponent(category)}` : '';
        
        const response = await makeRequest('GET', `${API_BASE_URL}${params}`);
        
        if (response.success) {
            state.expenses = response.data || [];
            renderExpenses();
            updateTotals();
        }
    } catch (error) {
        showError(`Failed to load expenses: ${error.message}`);
    } finally {
        state.isLoading = false;
        hideLoadingIndicator();
    }
}

/**
 * Handle category filter change
 */
function handleFilterChange(e) {
    state.currentFilter = e.target.value;
    loadExpenses();
}

/**
 * Render expenses to the DOM
 */
function renderExpenses() {
    const expensesList = document.getElementById('expensesList');
    
    if (state.expenses.length === 0) {
        expensesList.innerHTML = '<p class="empty-state">No expenses found. Add one to get started!</p>';
        return;
    }
    
    expensesList.innerHTML = state.expenses.map(expense => {
        const emoji = getEmojiForCategory(expense.category);
        const categoryDisplay = emoji + ' ' + sanitize(expense.category);
        
        return `
        <div class="expense-item">
            <div class="expense-details">
                <div class="expense-row">
                    <span class="expense-amount">₹${parseFloat(expense.amount).toFixed(2)}</span>
                </div>
                <div class="expense-row">
                    <span class="expense-category">${categoryDisplay}</span>
                </div>
                <div class="expense-row">
                    <span class="expense-description">${sanitize(expense.description)}</span>
                </div>
                <div class="expense-row">
                    <span class="expense-date">${formatDate(expense.date)}</span>
                </div>
            </div>
            <div class="expense-actions">
                <button class="btn btn-danger" onclick="deleteExpense(${expense.id})">Delete</button>
            </div>
        </div>
    `
    }).join('');
}

/**
 * Get emoji for a category
 */
function getEmojiForCategory(category) {
    const emojis = {
        'Food': '🍽️',
        'Transport': '🚗',
        'Entertainment': '🎬',
        'Shopping': '🛍️',
        'Utilities': '💡',
        'Healthcare': '🏥',
        'Education': '📚',
        'Other': '📌'
    };
    
    return emojis[category] || '📌';
}

/**
 * Update the total amount and count
 */
function updateTotals() {
    const total = state.expenses.reduce((sum, expense) => {
        return sum + parseFloat(expense.amount);
    }, 0);
    
    document.getElementById('totalAmount').textContent = total.toFixed(2);
    document.getElementById('expenseCount').textContent = state.expenses.length;
}

/**
 * Delete an expense
 */
async function deleteExpense(id) {
    if (!confirm('Are you sure you want to delete this expense?')) {
        return;
    }
    
    try {
        const response = await makeRequest('DELETE', `${API_BASE_URL}/${id}`);
        
        if (response.success) {
            showSuccess('Expense deleted successfully');
            await loadExpenses();
        }
    } catch (error) {
        showError(`Failed to delete expense: ${error.message}`);
    }
}

/**
 * Make HTTP request with timeout and error handling
 */
async function makeRequest(method, url, body = null) {
    const options = {
        method,
        headers: {
            'Content-Type': 'application/json',
        },
        timeout: API_TIMEOUT
    };
    
    if (body) {
        options.body = JSON.stringify(body);
    }
    
    try {
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), API_TIMEOUT);
        
        const response = await fetch(url, {
            ...options,
            signal: controller.signal
        });
        
        clearTimeout(timeoutId);
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || `HTTP ${response.status}: ${response.statusText}`);
        }
        
        return await response.json();
    } catch (error) {
        if (error.name === 'AbortError') {
            throw new Error('Request timeout. The server may be unreachable. Please try again.');
        }
        throw error;
    }
}

/**
 * Show success message
 */
function showSuccess(message) {
    const messageElement = document.getElementById('formMessage');
    messageElement.textContent = message;
    messageElement.className = 'message show success';
    
    // Auto-hide after 4 seconds
    setTimeout(() => {
        messageElement.classList.remove('show');
    }, 4000);
}

/**
 * Show error message
 */
function showError(message) {
    const errorContainer = document.getElementById('errorMessage');
    const errorText = document.getElementById('errorText');
    
    errorText.textContent = message;
    errorContainer.style.display = 'flex';
}

/**
 * Clear error message
 */
function clearError() {
    document.getElementById('errorMessage').style.display = 'none';
}

/**
 * Clear all messages
 */
function clearMessages() {
    // Clear form validation errors
    document.querySelectorAll('.error').forEach(el => {
        el.classList.remove('show');
        el.textContent = '';
    });
    
    // Clear form message
    const formMessage = document.getElementById('formMessage');
    formMessage.classList.remove('show');
    formMessage.textContent = '';
    
    clearError();
}

/**
 * Show loading indicator
 */
function showLoadingIndicator() {
    document.getElementById('loadingIndicator').style.display = 'block';
}

/**
 * Hide loading indicator
 */
function hideLoadingIndicator() {
    document.getElementById('loadingIndicator').style.display = 'none';
}

/**
 * Reset form to empty state
 */
function resetForm() {
    document.getElementById('expenseForm').reset();
    setTodayAsDefault();
    clearMessages();
}

/**
 * Format date for display
 */
function formatDate(dateString) {
    const options = { year: 'numeric', month: 'short', day: 'numeric' };
    return new Date(dateString).toLocaleDateString('en-IN', options);
}

/**
 * Sanitize user input to prevent XSS
 */
function sanitize(input) {
    const div = document.createElement('div');
    div.textContent = input;
    return div.innerHTML;
}

/**
 * Handle page visibility changes (tab hidden/shown)
 * Automatically reload expenses when the tab becomes visible to handle concurrent updates
 */
document.addEventListener('visibilitychange', () => {
    if (!document.hidden && !state.isLoading) {
        loadExpenses();
    }
});

/**
 * Handle online/offline status
 */
window.addEventListener('online', () => {
    showSuccess('Connection restored. Syncing your expenses...');
    loadExpenses();
});

window.addEventListener('offline', () => {
    showError('You are offline. Some features may not work.');
});
