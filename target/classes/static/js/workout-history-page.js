const token = localStorage.getItem("fittrackToken");

const workoutForm = document.getElementById("workoutForm");
const workoutTableBody = document.getElementById("workoutTableBody");
const formMessage = document.getElementById("formMessage");

document.addEventListener("DOMContentLoaded", function () {
    setTodayDate();
    loadWorkoutLogs();
});

function setTodayDate() {
    const dateInput = document.getElementById("workoutDate");
    const today = new Date().toISOString().split("T")[0];
    dateInput.value = today;
    dateInput.max = today;
}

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

    const text = await response.text();
    if (!text) {
        return null;
    }

    const contentType = response.headers.get("content-type") || "";
    return contentType.includes("application/json") ? JSON.parse(text) : text;
}

workoutForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    formMessage.textContent = "";
    formMessage.className = "message";

    const workoutName = document.getElementById("workoutName").value.trim();
    const workoutDate = document.getElementById("workoutDate").value;
    const durationMinutes = Number(document.getElementById("durationMinutes").value);
    const caloriesInput = document.getElementById("caloriesBurned").value;
    const notes = document.getElementById("notes").value.trim();

    const caloriesBurned = caloriesInput ? Number(caloriesInput) : null;

    if (!workoutName || !workoutDate || !durationMinutes) {
        showMessage("Please fill required fields", "error");
        return;
    }

    try {
        await apiRequest("/api/workout-logs", {
            method: "POST",
            body: JSON.stringify({
                workoutName,
                workoutDate,
                durationMinutes,
                caloriesBurned,
                notes
            })
        });

        showMessage("Workout saved successfully", "success");
        workoutForm.reset();
        setTodayDate();
        await loadWorkoutLogs();

    } catch (error) {
        showMessage(error.message, "error");
    }
});

async function loadWorkoutLogs() {
    workoutTableBody.innerHTML = `
        <tr>
            <td colspan="6">Loading...</td>
        </tr>
    `;

    try {
        const logs = await apiRequest("/api/workout-logs");

        if (!logs || logs.length === 0) {
            workoutTableBody.innerHTML = `
                <tr>
                    <td colspan="6">No workout history yet.</td>
                </tr>
            `;
            return;
        }

        workoutTableBody.innerHTML = logs.map(log => `
            <tr>
                <td>${escapeHtml(log.workoutDate)}</td>
                <td>${escapeHtml(log.workoutName)}</td>
                <td>${log.durationMinutes} min</td>
                <td>${log.caloriesBurned ?? "-"}</td>
                <td>${escapeHtml(log.notes || "-")}</td>
                <td>
                    <button class="delete-btn" onclick="deleteWorkoutLog(${log.id})">
                        Delete
                    </button>
                </td>
            </tr>
        `).join("");

    } catch (error) {
        workoutTableBody.innerHTML = `
            <tr>
                <td colspan="6">${escapeHtml(error.message)}</td>
            </tr>
        `;
    }
}

async function deleteWorkoutLog(id) {
    const confirmed = await FitTrackUI.confirm("Are you sure you want to delete this workout?", {
        title: "Delete workout",
        confirmText: "Delete",
        cancelText: "Cancel",
        type: "warning",
        danger: true
    });
    if (!confirmed) return;

    try {
        await apiRequest(`/api/workout-logs/${id}`, {
            method: "DELETE"
        });

        FitTrackUI.toast("Workout deleted successfully", "success");
        await loadWorkoutLogs();

    } catch (error) {
        FitTrackUI.toast(error.message, 'error');
    }
}

function showMessage(message, type) {
    formMessage.textContent = message;
    formMessage.className = `message ${type}`;
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
