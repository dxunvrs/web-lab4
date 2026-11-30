const modal = document.querySelector("#clear-modal");
const openButton = document.querySelector("#open-clear-modal");
const cancelButton = document.querySelector("#cancel-clear");

function openModal() {
    modal.classList.remove("hidden");
    cancelButton.focus();
}

function closeModal() {
    modal.classList.add("hidden");
    openButton.focus();
}

openButton.addEventListener("click", openModal);

cancelButton.addEventListener("click", closeModal);

modal.addEventListener("click", (event) => {
    if (event.target === modal) {
        closeModal();
    }
});

document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !modal.classList.contains("hidden")) {
        closeModal();
    }
});
