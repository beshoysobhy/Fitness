const token = localStorage.getItem("fittrackToken");

const foodDiaryForm = document.getElementById("foodDiaryForm");
const diaryDateInput = document.getElementById("diaryDate");
const foodSelect = document.getElementById("foodId");
const gramsInput = document.getElementById("grams");
const diaryTableBody = document.getElementById("diaryTableBody");
const totalCaloriesElement = document.getElementById("totalCalories");

document.addEventListener("DOMContentLoaded", async function () {
    setTodayDate();
    await loadFoods();
    await loadDiary();
});

async function apiRequest(url, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    const response = await fetch(url, {
        ...options,
        headers
    });

    if (!response.ok) {
        let message = "Something went wrong";

        try {
            const error = await response.json();
            message = error.message || message;
        } catch {}

        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

function setTodayDate() {
    const today = new Date().toISOString().split("T")[0];
    diaryDateInput.value = today;
    diaryDateInput.max = today;
}

async function loadFoods() {
    try {
        const foods = await apiRequest("/api/foods");

        if (!foods || foods.length === 0) {
            foodSelect.innerHTML = `<option value="">No foods found. Add seed data first.</option>`;
            return;
        }

        foodSelect.innerHTML = `<option value="">Select food</option>` + foods.map(food => `
            <option value="${food.id}">
                ${escapeHtml(food.name)} - ${food.caloriesPer100g} cal / 100g
            </option>
        `).join("");

    } catch (error) {
        foodSelect.innerHTML = `<option value="">Could not load foods</option>`;
        showMessage(error.message, "error");
    }
}

foodDiaryForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const foodId = Number(foodSelect.value);
    const diaryDate = diaryDateInput.value;
    const grams = Number(gramsInput.value);

    if (!foodId || !diaryDate || !grams) {
        showMessage("Please fill all fields", "error");
        return;
    }

    try {
        await apiRequest("/api/food-diary", {
            method: "POST",
            body: JSON.stringify({
                foodId,
                diaryDate,
                grams
            })
        });

        gramsInput.value = "";
        showMessage("Food added successfully", "success");
        await loadDiary();

    } catch (error) {
        showMessage(error.message, "error");
    }
});

diaryDateInput.addEventListener("change", loadDiary);

async function loadDiary() {
    diaryTableBody.innerHTML = `
        <tr>
            <td colspan="4">Loading...</td>
        </tr>
    `;

    try {
        const date = diaryDateInput.value;
        const items = await apiRequest(`/api/food-diary?date=${encodeURIComponent(date)}`);

        if (!items || items.length === 0) {
            diaryTableBody.innerHTML = `
                <tr>
                    <td colspan="4">No food added for this day.</td>
                </tr>
            `;
            totalCaloriesElement.textContent = "0";
            return;
        }

        let total = 0;

        diaryTableBody.innerHTML = items.map(item => {
            total += Number(item.totalCalories || 0);

            return `
                <tr>
                    <td>${escapeHtml(item.foodName)}</td>
                    <td>${item.grams} g</td>
                    <td>${item.totalCalories}</td>
                    <td>
                        <button class="delete-btn" onclick="deleteDiaryItem(${item.id})">
                            Delete
                        </button>
                    </td>
                </tr>
            `;
        }).join("");

        totalCaloriesElement.textContent = total.toFixed(2);

    } catch (error) {
        diaryTableBody.innerHTML = `
            <tr>
                <td colspan="4">${escapeHtml(error.message)}</td>
            </tr>
        `;
    }
}

async function deleteDiaryItem(id) {
    const confirmed = await FitTrackUI.confirm("Delete this food item?", {
        title: "Delete food item",
        confirmText: "Delete",
        cancelText: "Cancel",
        type: "warning",
        danger: true
    });
    if (!confirmed) return;

    try {
        await apiRequest(`/api/food-diary/${id}`, {
            method: "DELETE"
        });

        await loadDiary();

    } catch (error) {
        FitTrackUI.toast(error.message, 'error');
    }
}

function showMessage(message, type) {
    const element = document.getElementById("foodMessage");
    element.textContent = message;
    element.className = "message " + type;
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}