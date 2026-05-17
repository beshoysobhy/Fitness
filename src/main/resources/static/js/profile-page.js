const token = localStorage.getItem("fittrackToken");

const accountForm = document.getElementById("accountForm");
const fitnessForm = document.getElementById("fitnessForm");
const passwordForm = document.getElementById("passwordForm");
const deleteAccountBtn = document.getElementById("deleteAccountBtn");

document.addEventListener("DOMContentLoaded", async function () {
    await loadAccountData();
    await loadFitnessProfile();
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

async function loadAccountData() {
    try {
        const user = await apiRequest("/api/auth/me");

        document.getElementById("username").value = user.username || "";
        document.getElementById("email").value = user.email || "";
        document.getElementById("avatarUrl").value = user.avatarUrl || "";

        document.getElementById("displayUsername").textContent = user.username || "User";
        document.getElementById("displayEmail").textContent = user.email || "";
        document.getElementById("displayRole").textContent = "Role: " + (user.role || "USER");

        updateAvatarPreview(user.avatarUrl);

    } catch (error) {
        showMessage("accountMessage", error.message, "error");
    }
}

async function loadFitnessProfile() {
    try {
        const profile = await apiRequest("/api/profile");

        document.getElementById("height").value = profile.height ?? "";
        document.getElementById("currentWeight").value = profile.currentWeight ?? "";
        document.getElementById("targetWeight").value = profile.targetWeight ?? "";
        document.getElementById("activityLevel").value = profile.activityLevel ?? "";
        document.getElementById("calorieGoal").value = profile.calorieGoal ?? "";

    } catch (error) {
        showMessage("fitnessMessage", error.message, "error");
    }
}

accountForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    clearMessage("accountMessage");

    const username = document.getElementById("username").value.trim();
    const email = document.getElementById("email").value.trim();
    const avatarUrl = document.getElementById("avatarUrl").value.trim();

    if (!username || !email) {
        showMessage("accountMessage", "Username and email are required", "error");
        return;
    }

    try {
        const updatedUser = await apiRequest("/api/users/me", {
            method: "PUT",
            body: JSON.stringify({
                username,
                email,
                avatarUrl
            })
        });

        document.getElementById("displayUsername").textContent = updatedUser.username;
        document.getElementById("displayEmail").textContent = updatedUser.email;
        document.getElementById("displayRole").textContent = "Role: " + updatedUser.role;

        updateAvatarPreview(updatedUser.avatarUrl);

        showMessage("accountMessage", "Account updated successfully", "success");

    } catch (error) {
        showMessage("accountMessage", error.message, "error");
    }
});

fitnessForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    clearMessage("fitnessMessage");

    const height = getNumberOrNull("height");
    const currentWeight = getNumberOrNull("currentWeight");
    const targetWeight = getNumberOrNull("targetWeight");
    const activityLevel = document.getElementById("activityLevel").value || null;
    const calorieGoal = getIntegerOrNull("calorieGoal");

    try {
        await apiRequest("/api/profile", {
            method: "PUT",
            body: JSON.stringify({
                height,
                currentWeight,
                targetWeight,
                activityLevel,
                calorieGoal
            })
        });

        showMessage("fitnessMessage", "Fitness profile saved successfully", "success");

    } catch (error) {
        showMessage("fitnessMessage", error.message, "error");
    }
});

passwordForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    clearMessage("passwordMessage");

    const oldPassword = document.getElementById("oldPassword").value;
    const newPassword = document.getElementById("newPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (!oldPassword || !newPassword || !confirmPassword) {
        showMessage("passwordMessage", "Please fill all password fields", "error");
        return;
    }

    if (newPassword !== confirmPassword) {
        showMessage("passwordMessage", "New password and confirm password do not match", "error");
        return;
    }

    if (!isStrongPassword(newPassword)) {
        showMessage(
            "passwordMessage",
            "Password must be at least 8 characters and contain uppercase, lowercase, and number",
            "error"
        );
        return;
    }

    try {
        await apiRequest("/api/auth/change-password", {
            method: "PUT",
            body: JSON.stringify({
                oldPassword,
                newPassword
            })
        });

        passwordForm.reset();
        showMessage("passwordMessage", "Password changed successfully", "success");

    } catch (error) {
        showMessage("passwordMessage", error.message, "error");
    }
});

deleteAccountBtn.addEventListener("click", async function () {
    clearMessage("deleteMessage");

    const confirmed = await FitTrackUI.confirm("Are you sure you want to delete your account?", {
        title: "Delete account",
        confirmText: "Delete",
        cancelText: "Cancel",
        type: "warning",
        danger: true
    });
    if (!confirmed) return;

    try {
        await apiRequest("/api/users/me", {
            method: "DELETE"
        });

        localStorage.removeItem("fittrackToken");
        await FitTrackUI.alert("Your account has been disabled.", "success");
        window.location.href = "Home.html";

    } catch (error) {
        showMessage("deleteMessage", error.message, "error");
    }
});

document.getElementById("avatarUrl").addEventListener("input", function () {
    updateAvatarPreview(this.value.trim());
});

function updateAvatarPreview(url) {
    const avatar = document.getElementById("avatarPreview");

    if (url && url.startsWith("http")) {
        avatar.src = url;
    } else {
        avatar.src = "https://ui-avatars.com/api/?name=Fitness+User&background=111827&color=fff";
    }
}

function getNumberOrNull(id) {
    const value = document.getElementById(id).value;
    return value === "" ? null : Number(value);
}

function getIntegerOrNull(id) {
    const value = document.getElementById(id).value;
    return value === "" ? null : parseInt(value, 10);
}

function showMessage(elementId, message, type) {
    const element = document.getElementById(elementId);
    element.textContent = message;
    element.className = "message " + type;
}

function clearMessage(elementId) {
    const element = document.getElementById(elementId);
    element.textContent = "";
    element.className = "message";
}

function isStrongPassword(password) {
    const hasLower = /[a-z]/.test(password);
    const hasUpper = /[A-Z]/.test(password);
    const hasDigit = /[0-9]/.test(password);

    return password.length >= 8 && hasLower && hasUpper && hasDigit;
}