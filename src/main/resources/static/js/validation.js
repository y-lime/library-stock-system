// Form Validation Enhancement for Library Management System

/**
 * Custom validation rules for the library management system
 */
const ValidationRules = {
    // ISBN validation (ISBN-10 or ISBN-13)
    isbn: {
        pattern: /^(?:\d{9}[\dX]|\d{13})$/,
        message: '有効なISBN-10またはISBN-13を入力してください（ハイフンなし）',
        validate: function(value) {
            if (!value) return true; // Optional field
            const cleaned = value.replace(/[-\s]/g, '');
            if (cleaned.length === 10) {
                return this.validateISBN10(cleaned);
            } else if (cleaned.length === 13) {
                return this.validateISBN13(cleaned);
            }
            return false;
        },
        validateISBN10: function(isbn) {
            let sum = 0;
            for (let i = 0; i < 9; i++) {
                if (isNaN(isbn[i])) return false;
                sum += parseInt(isbn[i]) * (10 - i);
            }
            const checkDigit = isbn[9].toUpperCase() === 'X' ? 10 : parseInt(isbn[9]);
            if (isNaN(checkDigit)) return false;
            sum += checkDigit;
            return sum % 11 === 0;
        },
        validateISBN13: function(isbn) {
            let sum = 0;
            for (let i = 0; i < 12; i++) {
                if (isNaN(isbn[i])) return false;
                sum += parseInt(isbn[i]) * (i % 2 === 0 ? 1 : 3);
            }
            const checkDigit = parseInt(isbn[12]);
            if (isNaN(checkDigit)) return false;
            return (10 - (sum % 10)) % 10 === checkDigit;
        }
    },
    
    // Year validation (reasonable range)
    publishYear: {
        min: 1000,
        max: new Date().getFullYear() + 1,
        message: '有効な出版年を入力してください（1000年〜来年）'
    },
    
    // Contact validation (email or phone)
    contact: {
        pattern: /^[\w\-\.]+@([\w\-]+\.)+[\w\-]{2,4}$|^[\d\-\+\(\)\s]{10,}$/,
        message: '有効なメールアドレスまたは電話番号を入力してください'
    },
    
    // Name validation (no special characters)
    name: {
        pattern: /^[ぁ-んァ-ヶー一-龠々a-zA-Z\s]+$/,
        message: '有効な名前を入力してください（特殊文字は使用できません）'
    }
};

/**
 * Apply custom validation to form fields
 */
function applyCustomValidation() {
    // ISBN validation
    const isbnInputs = document.querySelectorAll('input[name="isbn"]');
    isbnInputs.forEach(function(input) {
        input.addEventListener('blur', function() {
            const value = this.value.trim();
            if (value && !ValidationRules.isbn.validate(value)) {
                this.setCustomValidity(ValidationRules.isbn.message);
                showFieldError(this, ValidationRules.isbn.message);
            } else {
                this.setCustomValidity('');
                clearFieldError(this);
            }
        });
        
        input.addEventListener('input', function() {
            if (this.classList.contains('is-invalid')) {
                const value = this.value.trim();
                if (!value || ValidationRules.isbn.validate(value)) {
                    this.setCustomValidity('');
                    clearFieldError(this);
                }
            }
        });
    });
    
    // Publish year validation
    const yearInputs = document.querySelectorAll('input[name="publishYear"]');
    yearInputs.forEach(function(input) {
        input.setAttribute('min', ValidationRules.publishYear.min);
        input.setAttribute('max', ValidationRules.publishYear.max);
        
        input.addEventListener('blur', function() {
            const value = parseInt(this.value);
            if (value && (value < ValidationRules.publishYear.min || value > ValidationRules.publishYear.max)) {
                this.setCustomValidity(ValidationRules.publishYear.message);
                showFieldError(this, ValidationRules.publishYear.message);
            } else {
                this.setCustomValidity('');
                clearFieldError(this);
            }
        });
    });
    
    // Contact validation
    const contactInputs = document.querySelectorAll('input[name="contact"]');
    contactInputs.forEach(function(input) {
        input.addEventListener('blur', function() {
            const value = this.value.trim();
            if (value && !ValidationRules.contact.pattern.test(value)) {
                this.setCustomValidity(ValidationRules.contact.message);
                showFieldError(this, ValidationRules.contact.message);
            } else {
                this.setCustomValidity('');
                clearFieldError(this);
            }
        });
    });
    
    // Name validation
    const nameInputs = document.querySelectorAll('input[name="name"]');
    nameInputs.forEach(function(input) {
        input.addEventListener('blur', function() {
            const value = this.value.trim();
            if (value && !ValidationRules.name.pattern.test(value)) {
                this.setCustomValidity(ValidationRules.name.message);
                showFieldError(this, ValidationRules.name.message);
            } else {
                this.setCustomValidity('');
                clearFieldError(this);
            }
        });
    });
}

/**
 * Show field error message
 */
function showFieldError(field, message) {
    field.classList.add('is-invalid');
    field.classList.remove('is-valid');
    
    let feedback = field.parentElement.querySelector('.invalid-feedback');
    if (!feedback) {
        feedback = document.createElement('div');
        feedback.className = 'invalid-feedback';
        field.parentElement.appendChild(feedback);
    }
    feedback.textContent = message;
    feedback.style.display = 'block';
}

/**
 * Clear field error message
 */
function clearFieldError(field) {
    field.classList.remove('is-invalid');
    if (field.value.trim()) {
        field.classList.add('is-valid');
    } else {
        field.classList.remove('is-valid');
    }
    
    const feedback = field.parentElement.querySelector('.invalid-feedback');
    if (feedback && !feedback.hasAttribute('th:if')) {
        feedback.style.display = 'none';
    }
}

/**
 * Real-time character counter for text inputs
 */
function setupCharacterCounters() {
    const textInputs = document.querySelectorAll('input[type="text"][maxlength], textarea[maxlength]');
    textInputs.forEach(function(input) {
        const maxLength = input.getAttribute('maxlength');
        if (maxLength) {
            const counter = document.createElement('div');
            counter.className = 'form-text text-end';
            counter.innerHTML = `<span class="char-count">0</span> / ${maxLength}`;
            input.parentElement.appendChild(counter);
            
            const updateCounter = function() {
                const count = input.value.length;
                const countSpan = counter.querySelector('.char-count');
                countSpan.textContent = count;
                
                if (count > maxLength * 0.9) {
                    countSpan.classList.add('text-warning');
                } else {
                    countSpan.classList.remove('text-warning');
                }
            };
            
            input.addEventListener('input', updateCounter);
            updateCounter();
        }
    });
}

/**
 * Confirm before leaving page with unsaved changes
 */
function setupUnsavedChangesWarning() {
    const forms = document.querySelectorAll('form');
    forms.forEach(function(form) {
        let formChanged = false;
        
        form.addEventListener('input', function() {
            formChanged = true;
        });
        
        form.addEventListener('submit', function() {
            formChanged = false;
        });
        
        window.addEventListener('beforeunload', function(e) {
            if (formChanged) {
                e.preventDefault();
                e.returnValue = '変更が保存されていません。ページを離れますか？';
                return e.returnValue;
            }
        });
    });
}

/**
 * Auto-format ISBN input (add hyphens)
 */
function setupISBNFormatting() {
    const isbnInputs = document.querySelectorAll('input[name="isbn"]');
    isbnInputs.forEach(function(input) {
        input.addEventListener('blur', function() {
            let value = this.value.replace(/[-\s]/g, '');
            if (value.length === 10) {
                // Format ISBN-10: X-XXX-XXXXX-X
                this.value = value.substring(0, 1) + '-' + 
                            value.substring(1, 4) + '-' + 
                            value.substring(4, 9) + '-' + 
                            value.substring(9);
            } else if (value.length === 13) {
                // Format ISBN-13: XXX-X-XXX-XXXXX-X
                this.value = value.substring(0, 3) + '-' + 
                            value.substring(3, 4) + '-' + 
                            value.substring(4, 7) + '-' + 
                            value.substring(7, 12) + '-' + 
                            value.substring(12);
            }
        });
    });
}

/**
 * Disable submit button after form submission to prevent double-submit
 */
function setupDoubleSubmitPrevention() {
    const forms = document.querySelectorAll('form');
    forms.forEach(function(form) {
        form.addEventListener('submit', function(e) {
            const submitButton = form.querySelector('button[type="submit"]');
            if (submitButton && !submitButton.disabled) {
                submitButton.disabled = true;
                submitButton.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>処理中...';
                
                // Re-enable after 5 seconds as a fallback
                setTimeout(function() {
                    submitButton.disabled = false;
                    submitButton.innerHTML = submitButton.getAttribute('data-original-text') || '送信';
                }, 5000);
            }
        });
    });
}

/**
 * Initialize all validation enhancements
 */
document.addEventListener('DOMContentLoaded', function() {
    applyCustomValidation();
    setupCharacterCounters();
    setupUnsavedChangesWarning();
    setupISBNFormatting();
    setupDoubleSubmitPrevention();
});
