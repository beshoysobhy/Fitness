(function () {
    const token = localStorage.getItem("fittrackToken");

    if (!token) {
        window.location.href = "sign.html";
        return;
    }

    fetch("/api/auth/me", {
        headers: {  
            "Authorization": "Bearer " + token
        }
    })
        .then(response => {
            if (!response.ok) {
                localStorage.removeItem("fittrackToken");
                window.location.href = "sign.html";
                throw new Error("Unauthorized");
            }

            return response.json();
        })
        .then(user => {
            window.currentUser = user;
        })
        .catch(() => {
            localStorage.removeItem("fittrackToken");
            window.location.href = "sign.html";
        });
})();