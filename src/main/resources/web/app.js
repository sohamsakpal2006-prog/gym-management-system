async function apiRequest(url, options = {}) {
    const response = await fetch(url, options);
    const result = await response.json();

    if (!response.ok) {
        throw new Error(result.error || result.message || "Request failed.");
    }

    return result;
}

function showSection(sectionName) {
    ["dashboard", "members", "trainers"].forEach((name) => {
        document.getElementById(name).classList.toggle("hide", name !== sectionName);
    });

    if (sectionName === "dashboard") loadDashboard();
    if (sectionName === "members") loadMembers();
    if (sectionName === "trainers") loadTrainers();
}

async function loadDashboard() {
    try {
        const [members, trainers] = await Promise.all([
            apiRequest("/api/members"),
            apiRequest("/api/trainers")
        ]);

        document.getElementById("memberCount").textContent = members.length;
        document.getElementById("trainerCount").textContent = trainers.length;
    } catch (error) {
        console.error(error);
    }
}

async function loadMembers() {
    const rows = document.getElementById("memberRows");
    rows.replaceChildren();

    try {
        const members = await apiRequest("/api/members");
        const search = document.getElementById("memberSearch").value.trim().toLowerCase();

        members
            .filter((member) => member.name.toLowerCase().includes(search)
                || String(member.id).includes(search))
            .forEach((member) => {
                const row = rows.insertRow();
                row.insertCell().textContent = member.id;
                row.insertCell().textContent = member.name;
                row.insertCell().textContent = member.phone;
                row.insertCell().textContent = member.plan;

                const actions = row.insertCell();
                const editButton = document.createElement("button");
                editButton.textContent = "Edit";
                editButton.addEventListener("click", () => editMember(member));
                const deleteButton = document.createElement("button");
                deleteButton.textContent = "Delete";
                deleteButton.className = "grey";
                deleteButton.addEventListener("click", () => deleteMember(member.id));
                actions.append(editButton, deleteButton);
            });

        await loadDashboard();
    } catch (error) {
        document.getElementById("memberMessage").textContent = error.message;
    }
}

async function saveMember() {
    const editId = document.getElementById("memberEditId").value;
    const formData = new URLSearchParams({
        name: document.getElementById("memberName").value.trim(),
        phone: document.getElementById("memberPhone").value.trim(),
        plan: document.getElementById("memberPlan").value
    });

    try {
        const url = editId ? `/api/members/${editId}` : "/api/members";
        const method = editId ? "PUT" : "POST";
        const result = await apiRequest(url, { method, body: formData });

        document.getElementById("memberMessage").textContent = result.message;
        clearMemberForm();
        await loadMembers();
    } catch (error) {
        document.getElementById("memberMessage").textContent = error.message;
    }
}

function editMember(member) {
    document.getElementById("memberEditId").value = member.id;
    document.getElementById("memberName").value = member.name;
    document.getElementById("memberPhone").value = member.phone;
    document.getElementById("memberPlan").value = member.plan;
    document.getElementById("memberTitle").textContent = "Update Member";
    showSection("members");
}

function clearMemberForm() {
    document.getElementById("memberEditId").value = "";
    document.getElementById("memberName").value = "";
    document.getElementById("memberPhone").value = "";
    document.getElementById("memberPlan").value = "Monthly";
    document.getElementById("memberTitle").textContent = "Add Member";
}

async function deleteMember(id) {
    if (!confirm("Do you want to delete this member?")) return;

    try {
        const result = await apiRequest(`/api/members/${id}`, { method: "DELETE" });
        document.getElementById("memberMessage").textContent = result.message;
        await loadMembers();
    } catch (error) {
        document.getElementById("memberMessage").textContent = error.message;
    }
}

async function saveTrainer() {
    const editId = document.getElementById("trainerEditId").value;
    const formData = new URLSearchParams({
        name: document.getElementById("trainerName").value.trim(),
        phone: document.getElementById("trainerPhone").value.trim(),
        speciality: document.getElementById("trainerSpeciality").value.trim()
    });

    try {
        const url = editId ? `/api/trainers/${editId}` : "/api/trainers";
        const method = editId ? "PUT" : "POST";
        const result = await apiRequest(url, { method, body: formData });

        document.getElementById("trainerMessage").textContent = result.message;
        clearTrainerForm();
        await loadTrainers();
    } catch (error) {
        document.getElementById("trainerMessage").textContent = error.message;
    }
}

function editTrainer(trainer) {
    document.getElementById("trainerEditId").value = trainer.id;
    document.getElementById("trainerName").value = trainer.name;
    document.getElementById("trainerPhone").value = trainer.phone;
    document.getElementById("trainerSpeciality").value = trainer.speciality;
    document.getElementById("trainerTitle").textContent = "Update Trainer";
    showSection("trainers");
}

function clearTrainerForm() {
    document.getElementById("trainerEditId").value = "";
    document.getElementById("trainerName").value = "";
    document.getElementById("trainerPhone").value = "";
    document.getElementById("trainerSpeciality").value = "";
    document.getElementById("trainerTitle").textContent = "Add Trainer";
}

async function deleteTrainer(id) {
    if (!confirm("Do you want to delete this trainer?")) return;

    try {
        const result = await apiRequest(`/api/trainers/${id}`, { method: "DELETE" });
        document.getElementById("trainerMessage").textContent = result.message;
        await loadTrainers();
    } catch (error) {
        document.getElementById("trainerMessage").textContent = error.message;
    }
}

async function loadTrainers() {
    const rows = document.getElementById("trainerRows");
    rows.replaceChildren();

    try {
        const trainers = await apiRequest("/api/trainers");
        const search = document.getElementById("trainerSearch").value.trim().toLowerCase();

        trainers
            .filter((trainer) => trainer.name.toLowerCase().includes(search)
                || String(trainer.id).includes(search))
            .forEach((trainer) => {
                const row = rows.insertRow();
                row.insertCell().textContent = trainer.id;
                row.insertCell().textContent = trainer.name;
                row.insertCell().textContent = trainer.phone;
                row.insertCell().textContent = trainer.speciality;

                const actions = row.insertCell();
                const editButton = document.createElement("button");
                editButton.textContent = "Edit";
                editButton.addEventListener("click", () => editTrainer(trainer));
                const deleteButton = document.createElement("button");
                deleteButton.textContent = "Delete";
                deleteButton.className = "grey";
                deleteButton.addEventListener("click", () => deleteTrainer(trainer.id));
                actions.append(editButton, deleteButton);
            });

        await loadDashboard();
    } catch (error) {
        document.getElementById("trainerMessage").textContent = error.message;
    }
}

async function makeBackup() {
    try {
        const result = await apiRequest("/api/backup", { method: "POST" });
        document.getElementById("backupMessage").textContent = result.message;
    } catch (error) {
        document.getElementById("backupMessage").textContent = error.message;
    }
}

loadDashboard();
loadMembers();
loadTrainers();
