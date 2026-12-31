/**
 * Simple Expense Tracker - Client-side JavaScript
 * Adds:
 *  1. Live search filtering inside the Expense History table
 *  2. Automatic Category Spending Bar Chart built from visible expenses
 *  3. Friendly form validation & delete confirmation
 */

document.addEventListener("DOMContentLoaded", function () {
    setupLiveSearch();
    buildCategoryChart();
    setupFormValidation();
});

// 1. Live search without reloading the page
function setupLiveSearch() {
    const searchInput = document.getElementById("searchInput");
    const rows = document.querySelectorAll("#expenseTableBody tr");
    const noMatchMsg = document.getElementById("noSearchResults");

    if (!searchInput || rows.length === 0) {
        return;
    }

    searchInput.addEventListener("input", function () {
        const query = searchInput.value.trim().toLowerCase();
        let visibleCount = 0;

        rows.forEach(function (row) {
            const title = (row.getAttribute("data-title") || "").toLowerCase();
            const category = (row.getAttribute("data-category") || "").toLowerCase();
            const matches = title.includes(query) || category.includes(query);

            row.style.display = matches ? "" : "none";
            if (matches) {
                visibleCount++;
            }
        });

        if (noMatchMsg) {
            noMatchMsg.style.display = visibleCount === 0 ? "block" : "none";
        }
    });
}

// 2. Build a simple animated category breakdown bar chart from the table
function buildCategoryChart() {
    const chartContainer = document.getElementById("categoryChart");
    const rows = document.querySelectorAll("#expenseTableBody tr");

    if (!chartContainer || rows.length === 0) {
        return;
    }

    const totalsByCategory = {};
    let grandTotal = 0;

    rows.forEach(function (row) {
        const category = row.getAttribute("data-category") || "Other";
        const amount = parseFloat(row.getAttribute("data-amount") || "0");
        if (!isNaN(amount) && amount > 0) {
            totalsByCategory[category] = (totalsByCategory[category] || 0) + amount;
            grandTotal += amount;
        }
    });

    const entries = Object.entries(totalsByCategory).sort(function (a, b) {
        return b[1] - a[1];
    });

    if (entries.length === 0 || grandTotal === 0) {
        return;
    }

    const chartSection = document.getElementById("chartSection");
    if (chartSection) {
        chartSection.style.display = "block";
    }

    chartContainer.innerHTML = "";

    entries.forEach(function ([category, amount]) {
        const percent = Math.round((amount / grandTotal) * 100);

        const rowEl = document.createElement("div");
        rowEl.className = "chart-row";

        rowEl.innerHTML =
            '<div class="chart-label-row">' +
                '<span class="chart-category">' + escapeHtml(category) + '</span>' +
                '<span class="chart-value">&#8377;' + amount.toFixed(2) + ' (' + percent + '%)</span>' +
            '</div>' +
            '<div class="chart-track">' +
                '<div class="chart-fill" style="width: ' + percent + '%"></div>' +
            '</div>';

        chartContainer.appendChild(rowEl);
    });
}

// 3. Friendly validation before submitting the Add Expense form
function setupFormValidation() {
    const form = document.querySelector(".expense-form");
    const errorBox = document.getElementById("formError");

    if (!form) {
        return;
    }

    form.addEventListener("submit", function (event) {
        const titleInput = document.getElementById("title");
        const amountInput = document.getElementById("amount");
        const title = titleInput ? titleInput.value.trim() : "";
        const amount = amountInput ? parseFloat(amountInput.value) : 0;

        if (title === "") {
            event.preventDefault();
            showError(errorBox, "Please enter a title for your expense.");
            if (titleInput) titleInput.focus();
            return;
        }

        if (isNaN(amount) || amount <= 0) {
            event.preventDefault();
            showError(errorBox, "Please enter an amount greater than 0.");
            if (amountInput) amountInput.focus();
            return;
        }

        if (errorBox) {
            errorBox.style.display = "none";
        }

        // Prevent duplicate entries if the user double-clicks "Add Expense"
        const submitBtn = form.querySelector('button[type="submit"]');
        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.textContent = "Adding...";
        }
    });
}

function showError(box, message) {
    if (!box) {
        alert(message);
        return;
    }
    box.textContent = message;
    box.style.display = "block";
}

function confirmDelete() {
    return confirm("Are you sure you want to delete this expense?");
}

// 4. Show / Hide password eye button toggle
function togglePassword(inputId, btn) {
    const input = document.getElementById(inputId);
    if (!input) {
        return;
    }
    if (input.type === "password") {
        input.type = "text";
        btn.style.opacity = "1";
        btn.title = "Hide password";
    } else {
        input.type = "password";
        btn.style.opacity = "0.6";
        btn.title = "Show password";
    }
}

function escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
}
