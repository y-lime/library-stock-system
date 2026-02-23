// UI Enhancement for Library Management System

/**
 * Smooth scroll to top button
 */
function setupScrollToTop() {
    const scrollButton = document.createElement('button');
    scrollButton.className = 'btn btn-primary position-fixed bottom-0 end-0 m-3 rounded-circle';
    scrollButton.style.width = '50px';
    scrollButton.style.height = '50px';
    scrollButton.style.display = 'none';
    scrollButton.style.zIndex = '1000';
    scrollButton.innerHTML = '<i class="bi bi-arrow-up"></i>';
    scrollButton.setAttribute('aria-label', 'ページトップへ');
    document.body.appendChild(scrollButton);
    
    window.addEventListener('scroll', function() {
        if (window.pageYOffset > 300) {
            scrollButton.style.display = 'block';
        } else {
            scrollButton.style.display = 'none';
        }
    });
    
    scrollButton.addEventListener('click', function() {
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });
    });
}

/**
 * Enhanced table row highlighting
 */
function setupTableRowHighlight() {
    const tables = document.querySelectorAll('.table');
    tables.forEach(function(table) {
        const rows = table.querySelectorAll('tbody tr');
        rows.forEach(function(row) {
            row.addEventListener('mouseenter', function() {
                this.style.backgroundColor = 'rgba(13, 110, 253, 0.1)';
            });
            
            row.addEventListener('mouseleave', function() {
                this.style.backgroundColor = '';
            });
        });
    });
}

/**
 * Animated counter for statistics
 */
function animateCounters() {
    const counters = document.querySelectorAll('.stat-value');
    counters.forEach(function(counter) {
        const target = parseInt(counter.textContent);
        if (isNaN(target)) return;
        
        let current = 0;
        const increment = target / 50;
        const duration = 1000;
        const stepTime = duration / 50;
        
        counter.textContent = '0';
        
        const timer = setInterval(function() {
            current += increment;
            if (current >= target) {
                counter.textContent = target;
                clearInterval(timer);
            } else {
                counter.textContent = Math.floor(current);
            }
        }, stepTime);
    });
}

/**
 * Setup filter chips for search results
 */
function setupFilterChips() {
    const searchForm = document.querySelector('.search-form');
    if (!searchForm) return;
    
    const inputs = searchForm.querySelectorAll('input[type="text"], select');
    const chipContainer = document.createElement('div');
    chipContainer.className = 'filter-chips mb-3';
    
    if (searchForm.nextElementSibling) {
        searchForm.parentNode.insertBefore(chipContainer, searchForm.nextElementSibling);
    } else {
        searchForm.parentNode.appendChild(chipContainer);
    }
    
    function updateChips() {
        chipContainer.innerHTML = '';
        let hasFilters = false;
        
        inputs.forEach(function(input) {
            const value = input.value.trim();
            if (value && value !== '') {
                hasFilters = true;
                const chip = document.createElement('span');
                chip.className = 'badge bg-primary me-2 mb-2';
                chip.style.fontSize = '0.9rem';
                chip.style.cursor = 'pointer';
                
                const label = input.previousElementSibling ? 
                    input.previousElementSibling.textContent.replace('*', '').trim() : 
                    input.name;
                
                chip.innerHTML = `${label}: ${value} <i class="bi bi-x-circle ms-1"></i>`;
                
                chip.addEventListener('click', function() {
                    input.value = '';
                    if (input.tagName === 'SELECT') {
                        input.selectedIndex = 0;
                    }
                    searchForm.submit();
                });
                
                chipContainer.appendChild(chip);
            }
        });
        
        if (hasFilters) {
            const clearAll = document.createElement('button');
            clearAll.className = 'btn btn-sm btn-outline-secondary mb-2';
            clearAll.textContent = 'すべてクリア';
            clearAll.addEventListener('click', function(e) {
                e.preventDefault();
                inputs.forEach(function(input) {
                    input.value = '';
                    if (input.tagName === 'SELECT') {
                        input.selectedIndex = 0;
                    }
                });
                searchForm.submit();
            });
            chipContainer.appendChild(clearAll);
        }
    }
    
    updateChips();
}

/**
 * Setup collapsible sections
 */
function setupCollapsibleSections() {
    const sections = document.querySelectorAll('[data-collapsible]');
    sections.forEach(function(section) {
        const header = section.querySelector('.card-header, .section-header');
        if (!header) return;
        
        header.style.cursor = 'pointer';
        header.innerHTML += ' <i class="bi bi-chevron-down float-end"></i>';
        
        const icon = header.querySelector('.bi-chevron-down');
        const content = section.querySelector('.card-body, .section-content');
        
        header.addEventListener('click', function() {
            if (content.style.display === 'none') {
                content.style.display = 'block';
                icon.classList.remove('bi-chevron-down');
                icon.classList.add('bi-chevron-up');
            } else {
                content.style.display = 'none';
                icon.classList.remove('bi-chevron-up');
                icon.classList.add('bi-chevron-down');
            }
        });
    });
}

/**
 * Setup quick search functionality
 */
function setupQuickSearch() {
    const searchInput = document.querySelector('input[name="query"]');
    if (!searchInput) return;
    
    const resultsContainer = document.createElement('div');
    resultsContainer.className = 'quick-search-results position-absolute bg-white border rounded shadow-lg';
    resultsContainer.style.display = 'none';
    resultsContainer.style.zIndex = '1000';
    resultsContainer.style.maxHeight = '300px';
    resultsContainer.style.overflowY = 'auto';
    resultsContainer.style.width = searchInput.offsetWidth + 'px';
    
    searchInput.parentElement.style.position = 'relative';
    searchInput.parentElement.appendChild(resultsContainer);
    
    let searchTimeout;
    searchInput.addEventListener('input', function() {
        clearTimeout(searchTimeout);
        const query = this.value.trim();
        
        if (query.length < 2) {
            resultsContainer.style.display = 'none';
            return;
        }
        
        searchTimeout = setTimeout(function() {
            // This would typically make an AJAX call to get search suggestions
            // For now, we'll just show a loading indicator
            resultsContainer.innerHTML = '<div class="p-3 text-center"><div class="spinner-border spinner-border-sm"></div></div>';
            resultsContainer.style.display = 'block';
        }, 300);
    });
    
    // Hide results when clicking outside
    document.addEventListener('click', function(e) {
        if (!searchInput.contains(e.target) && !resultsContainer.contains(e.target)) {
            resultsContainer.style.display = 'none';
        }
    });
}

/**
 * Setup print functionality
 */
function setupPrintButton() {
    const printButtons = document.querySelectorAll('[data-print]');
    printButtons.forEach(function(button) {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            window.print();
        });
    });
}

/**
 * Setup export functionality
 */
function setupExportButton() {
    const exportButtons = document.querySelectorAll('[data-export]');
    exportButtons.forEach(function(button) {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const format = this.getAttribute('data-export');
            const table = document.querySelector('table');
            
            if (format === 'csv' && table) {
                exportTableToCSV(table);
            }
        });
    });
}

/**
 * Export table to CSV
 */
function exportTableToCSV(table) {
    const rows = table.querySelectorAll('tr');
    const csv = [];
    
    rows.forEach(function(row) {
        const cols = row.querySelectorAll('td, th');
        const rowData = [];
        
        cols.forEach(function(col) {
            let text = col.textContent.trim();
            // Escape quotes and wrap in quotes if contains comma
            text = text.replace(/"/g, '""');
            if (text.includes(',') || text.includes('"') || text.includes('\n')) {
                text = '"' + text + '"';
            }
            rowData.push(text);
        });
        
        csv.push(rowData.join(','));
    });
    
    const csvContent = csv.join('\n');
    const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    
    link.setAttribute('href', url);
    link.setAttribute('download', 'export_' + new Date().getTime() + '.csv');
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

/**
 * Setup dark mode toggle (optional)
 */
function setupDarkModeToggle() {
    const toggle = document.querySelector('[data-dark-mode-toggle]');
    if (!toggle) return;
    
    const isDarkMode = localStorage.getItem('darkMode') === 'true';
    if (isDarkMode) {
        document.body.classList.add('dark-mode');
    }
    
    toggle.addEventListener('click', function() {
        document.body.classList.toggle('dark-mode');
        const isDark = document.body.classList.contains('dark-mode');
        localStorage.setItem('darkMode', isDark);
    });
}

/**
 * Setup lazy loading for images
 */
function setupLazyLoading() {
    const images = document.querySelectorAll('img[data-src]');
    
    const imageObserver = new IntersectionObserver(function(entries, observer) {
        entries.forEach(function(entry) {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.getAttribute('data-src');
                img.removeAttribute('data-src');
                observer.unobserve(img);
            }
        });
    });
    
    images.forEach(function(img) {
        imageObserver.observe(img);
    });
}

/**
 * Initialize all UI enhancements
 */
document.addEventListener('DOMContentLoaded', function() {
    setupScrollToTop();
    setupTableRowHighlight();
    setupFilterChips();
    setupCollapsibleSections();
    setupQuickSearch();
    setupPrintButton();
    setupExportButton();
    setupDarkModeToggle();
    setupLazyLoading();
    
    // Animate counters on statistics page
    if (document.querySelector('.stat-value')) {
        animateCounters();
    }
});
