/**
 * Billing JavaScript functionality
 * Handles dynamic item addition, total calculation, and form validation
 */

class BillingManager {
    constructor() {
        this.selectedItems = new Map();
        this.totalAmount = 0;
        this.init();
    }

    init() {
        this.bindEvents();
        this.updateSubmitButton();
    }

    bindEvents() {
        // Customer selection
        const customerSelect = document.getElementById('customerId');
        if (customerSelect) {
            customerSelect.addEventListener('change', () => this.handleCustomerChange());
        }

        // Item checkboxes
        const itemCheckboxes = document.querySelectorAll('.item-checkbox');
        itemCheckboxes.forEach(checkbox => {
            checkbox.addEventListener('change', (e) => this.handleItemSelection(e));
        });

        // Quantity inputs
        const quantityInputs = document.querySelectorAll('[id^="quantity_"]');
        quantityInputs.forEach(input => {
            input.addEventListener('input', (e) => this.handleQuantityChange(e));
            input.addEventListener('blur', (e) => this.validateQuantity(e));
        });

        // Form submission
        const form = document.getElementById('billForm');
        if (form) {
            form.addEventListener('submit', (e) => this.handleFormSubmit(e));
        }

        // Real-time stock validation
        this.setupStockValidation();
    }

    handleCustomerChange() {
        const customerSelect = document.getElementById('customerId');
        const selectedCustomerInfo = document.getElementById('selectedCustomerInfo');
        const customerDetails = document.getElementById('customerDetails');

        if (customerSelect.value) {
            const selectedOption = customerSelect.options[customerSelect.selectedIndex];
            customerDetails.textContent = selectedOption.text;
            selectedCustomerInfo.style.display = 'block';
            customerSelect.classList.remove('is-invalid');
            customerSelect.classList.add('is-valid');
        } else {
            selectedCustomerInfo.style.display = 'none';
            customerSelect.classList.remove('is-valid');
        }
        
        this.updateSubmitButton();
    }

    handleItemSelection(event) {
        const checkbox = event.target;
        const itemId = checkbox.dataset.itemId;
        const itemRow = checkbox.closest('.item-row');
        const quantityInput = document.getElementById(`quantity_${itemId}`);
        const lineTotalSpan = document.getElementById(`total_${itemId}`);

        if (checkbox.checked) {
            // Check stock availability
            const stockQuantity = parseInt(checkbox.dataset.stockQuantity);
            if (stockQuantity === 0) {
                checkbox.checked = false;
                this.showAlert('This item is out of stock!', 'warning');
                return;
            }

            // Enable item
            itemRow.classList.add('selected');
            quantityInput.disabled = false;
            quantityInput.value = 1;
            quantityInput.focus();
            
            this.updateItemTotal(itemId);
        } else {
            // Disable item
            itemRow.classList.remove('selected');
            quantityInput.disabled = true;
            quantityInput.value = '';
            lineTotalSpan.textContent = '$0.00';
            this.selectedItems.delete(itemId);
        }

        this.updateBillSummary();
    }

    handleQuantityChange(event) {
        const input = event.target;
        const itemId = input.id.replace('quantity_', '');
        const checkbox = document.querySelector(`[data-item-id="${itemId}"]`);
        const stockQuantity = parseInt(checkbox.dataset.stockQuantity);
        const quantity = parseInt(input.value) || 0;

        // Validate quantity against stock
        if (quantity > stockQuantity) {
            input.value = stockQuantity;
            this.showAlert(`Only ${stockQuantity} units available in stock!`, 'warning');
        }

        if (quantity > 0) {
            this.updateItemTotal(itemId);
        } else {
            // Uncheck item if quantity is 0
            checkbox.checked = false;
            this.handleItemSelection({ target: checkbox });
            return;
        }

        this.updateBillSummary();
    }

    validateQuantity(event) {
        const input = event.target;
        const quantity = parseInt(input.value) || 0;

        if (quantity <= 0) {
            input.classList.add('is-invalid');
        } else {
            input.classList.remove('is-invalid');
            input.classList.add('is-valid');
        }
    }

    updateItemTotal(itemId) {
        const checkbox = document.querySelector(`[data-item-id="${itemId}"]`);
        const quantityInput = document.getElementById(`quantity_${itemId}`);
        const lineTotalSpan = document.getElementById(`total_${itemId}`);
        
        const quantity = parseInt(quantityInput.value) || 0;
        const price = parseFloat(checkbox.dataset.itemPrice);
        const lineTotal = quantity * price;
        
        lineTotalSpan.textContent = `$${lineTotal.toFixed(2)}`;
        
        if (quantity > 0) {
            this.selectedItems.set(itemId, {
                name: checkbox.dataset.itemName,
                price: price,
                quantity: quantity,
                total: lineTotal
            });
        } else {
            this.selectedItems.delete(itemId);
        }
    }

    updateBillSummary() {
        this.totalAmount = 0;
        let itemsHtml = '';

        if (this.selectedItems.size === 0) {
            itemsHtml = '<span class="text-muted">No items selected</span>';
        } else {
            this.selectedItems.forEach((item, itemId) => {
                this.totalAmount += item.total;
                itemsHtml += `
                    <div class="d-flex justify-content-between mb-1">
                        <small>${item.name} (${item.quantity}x)</small>
                        <small>$${item.total.toFixed(2)}</small>
                    </div>
                `;
            });
        }

        const itemsDetails = document.getElementById('itemsDetails');
        const totalAmountSpan = document.getElementById('totalAmount');
        
        if (itemsDetails) itemsDetails.innerHTML = itemsHtml;
        if (totalAmountSpan) totalAmountSpan.textContent = `$${this.totalAmount.toFixed(2)}`;
        
        this.updateSubmitButton();
    }

    updateSubmitButton() {
        const submitBtn = document.getElementById('submitBtn');
        const customerSelect = document.getElementById('customerId');
        const billDateInput = document.getElementById('billDate');
        
        if (!submitBtn) return;

        const hasCustomer = customerSelect && customerSelect.value !== '';
        const hasItems = this.selectedItems.size > 0;
        const hasValidDate = billDateInput && billDateInput.value !== '';
        
        submitBtn.disabled = !(hasCustomer && hasItems && hasValidDate);
    }

    setupStockValidation() {
        // Real-time stock validation via AJAX
        const validateStockBtn = document.createElement('button');
        validateStockBtn.type = 'button';
        validateStockBtn.className = 'btn btn-outline-info btn-sm';
        validateStockBtn.innerHTML = '<i class="fas fa-check-circle me-1"></i>Validate Stock';
        validateStockBtn.addEventListener('click', () => this.validateStockAvailability());

        // Add validate button to form if it exists
        const formActions = document.querySelector('.d-flex.justify-content-between');
        if (formActions && this.selectedItems.size > 0) {
            formActions.insertBefore(validateStockBtn, formActions.lastElementChild);
        }
    }

    async validateStockAvailability() {
        if (this.selectedItems.size === 0) {
            this.showAlert('Please select items first', 'info');
            return;
        }

        const itemQuantities = {};
        this.selectedItems.forEach((item, itemId) => {
            itemQuantities[itemId] = item.quantity;
        });

        try {
            const response = await fetch('/bills/api/validate-stock', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(itemQuantities)
            });

            const data = await response.json();
            
            if (data.success) {
                this.showAlert('Stock validation passed! All items are available.', 'success');
            } else {
                this.showAlert(`Stock validation failed: ${data.error}`, 'danger');
            }
        } catch (error) {
            console.error('Error validating stock:', error);
            this.showAlert('Error validating stock availability', 'danger');
        }
    }

    async handleFormSubmit(event) {
        event.preventDefault();
        
        if (!this.validateForm()) {
            return;
        }

        const submitBtn = document.getElementById('submitBtn');
        const originalText = submitBtn.innerHTML;
        
        // Show loading state
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Creating Bill...';

        try {
            // Validate stock before submitting
            await this.validateStockAvailability();
            
            // Submit the form
            event.target.submit();
        } catch (error) {
            console.error('Error during form submission:', error);
            submitBtn.disabled = false;
            submitBtn.innerHTML = originalText;
            this.showAlert('Error creating bill. Please try again.', 'danger');
        }
    }

    validateForm() {
        let isValid = true;
        const customerSelect = document.getElementById('customerId');
        const billDateInput = document.getElementById('billDate');

        // Validate customer selection
        if (!customerSelect.value) {
            customerSelect.classList.add('is-invalid');
            isValid = false;
        } else {
            customerSelect.classList.remove('is-invalid');
            customerSelect.classList.add('is-valid');
        }

        // Validate bill date
        if (!billDateInput.value) {
            billDateInput.classList.add('is-invalid');
            isValid = false;
        } else {
            const selectedDate = new Date(billDateInput.value);
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            
            if (selectedDate > today) {
                billDateInput.classList.add('is-invalid');
                this.showAlert('Bill date cannot be in the future', 'warning');
                isValid = false;
            } else {
                billDateInput.classList.remove('is-invalid');
                billDateInput.classList.add('is-valid');
            }
        }

        // Validate items selection
        if (this.selectedItems.size === 0) {
            this.showAlert('Please select at least one item for the bill', 'warning');
            isValid = false;
        }

        return isValid;
    }

    showAlert(message, type = 'info') {
        // Create alert element
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
        alertDiv.innerHTML = `
            <i class="fas fa-${this.getAlertIcon(type)} me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;

        // Insert alert at the top of the form container
        const formContainer = document.querySelector('.form-container');
        const formHeader = document.querySelector('.form-header');
        
        if (formContainer && formHeader) {
            formContainer.insertBefore(alertDiv, formHeader.nextSibling);
        }

        // Auto-dismiss after 5 seconds
        setTimeout(() => {
            if (alertDiv.parentNode) {
                const bsAlert = new bootstrap.Alert(alertDiv);
                bsAlert.close();
            }
        }, 5000);
    }

    getAlertIcon(type) {
        const icons = {
            'success': 'check-circle',
            'danger': 'exclamation-circle',
            'warning': 'exclamation-triangle',
            'info': 'info-circle'
        };
        return icons[type] || 'info-circle';
    }
}

// Utility functions for bill management
class BillUtils {
    static formatCurrency(amount) {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    }

    static formatDate(date) {
        return new Intl.DateTimeFormat('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        }).format(new Date(date));
    }

    static calculateTax(amount, taxRate = 0) {
        return amount * (taxRate / 100);
    }

    static generateBillPreview(selectedItems, customer, billDate) {
        let html = `
            <div class="bill-preview">
                <h6>Bill Preview</h6>
                <div class="customer-info mb-2">
                    <strong>Customer:</strong> ${customer}<br>
                    <strong>Date:</strong> ${this.formatDate(billDate)}
                </div>
                <div class="items-list">
        `;

        let total = 0;
        selectedItems.forEach(item => {
            total += item.total;
            html += `
                <div class="d-flex justify-content-between">
                    <span>${item.name} (${item.quantity}x)</span>
                    <span>${this.formatCurrency(item.total)}</span>
                </div>
            `;
        });

        html += `
                </div>
                <hr>
                <div class="d-flex justify-content-between">
                    <strong>Total:</strong>
                    <strong>${this.formatCurrency(total)}</strong>
                </div>
            </div>
        `;

        return html;
    }
}

// Initialize billing manager when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    // Only initialize on billing pages
    if (document.getElementById('billForm') || document.querySelector('.bill-container')) {
        window.billingManager = new BillingManager();
    }

    // Set up date constraints
    const billDateInput = document.getElementById('billDate');
    if (billDateInput) {
        const today = new Date().toISOString().split('T')[0];
        billDateInput.setAttribute('max', today);
    }

    // Auto-dismiss alerts
    setTimeout(function() {
        const alerts = document.querySelectorAll('.alert');
        alerts.forEach(alert => {
            if (alert.querySelector('.btn-close')) {
                const bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            }
        });
    }, 5000);
});

// Export for use in other scripts
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { BillingManager, BillUtils };
}