const canvas = document.querySelector(".graph-canvas");
const ctx = canvas.getContext("2d");

const form = document.querySelector(".point-form");
const xInputs = document.querySelectorAll('input[name="x"]');
const graphXInput = document.querySelector(".graph-x-input");
const yInput = document.querySelector(".y-input");
const rInputs = document.querySelectorAll('input[name="r"]');
const historyBody = document.querySelector(".history-body");

const xError = document.querySelector("#x-error");
const yError = document.querySelector("#y-error");
const rError = document.querySelector("#r-error");
const serverError = document.querySelector("#server-error");

const allowedX = ["-2", "-1.5", "-1", "-0.5", "0", "0.5", "1", "1.5", "2"];
const allowedR = ["1", "1.5", "2", "2.5", "3"];
const areaColors = {
    "1": "#e40303",
    "1.5": "#ff8c00",
    "2": "#ffed00",
    "2.5": "#008026",
    "3": "#732982",
};
const areaFillColors = {
    "1": "rgba(228, 3, 3, 0.30)",
    "1.5": "rgba(255, 140, 0, 0.30)",
    "2": "rgba(255, 237, 0, 0.30)",
    "2.5": "rgba(0, 128, 38, 0.30)",
    "3": "rgba(115, 41, 130, 0.30)",
};

const history = Array.from(historyBody.querySelectorAll("tr[data-x]")).map(row => ({
    x: Number(row.dataset.x),
    y: Number(row.dataset.y),
    r: Number(row.dataset.r),
    hit: row.dataset.hit === "true",
}));

function normalize(raw) {
    return raw.trim().replace(",", ".");
}

function selectedX() {
    if (!graphXInput.disabled) {
        return graphXInput.value;
    }

    const checked = document.querySelector('input[name="x"]:checked');
    return checked ? checked.value : "";
}

function selectedR() {
    return Array.from(rInputs)
        .filter(input => input.checked)
        .map(input => input.value);
}

function clearErrors() {
    xError.textContent = "";
    yError.textContent = "";
    rError.textContent = "";
    serverError.textContent = "";
}

function validateY(raw) {
    const numberRegex = /^-?\d+(\.\d+)?$/;
    const rangeRegex = /^(?:0*[0-4](?:\.\d+)?|-0*[0-2](?:\.\d+)?|-0*3(?:\.0+)?)$/;

    if (raw === "") return "Заполните поле Y";
    if (!numberRegex.test(raw)) return "Y должен быть действительным числом";
    if (!rangeRegex.test(raw)) return "Y должен принадлежать интервалу (-3; 5)";
    return "";
}

function validateForm() {
    clearErrors();

    const x = selectedX();
    const y = normalize(yInput.value);
    const radii = selectedR();

    const graphXSelected = !graphXInput.disabled;
    const numericX = Number(x);

    if (graphXSelected) {
        if (x === "" || !Number.isFinite(numericX) || numericX < -5 || numericX > 5) {
            xError.textContent = "X должен принадлежать диапазону [-5; 5]";
        }
    } else if (!allowedX.includes(x)) {
        xError.textContent = "Выберите X";
    }
    const yMessage = validateY(y);
    if (yMessage) yError.textContent = yMessage;
    if (radii.length === 0 || !radii.every(r => allowedR.includes(r))) {
        rError.textContent = "Выберите хотя бы один R";
    }

    yInput.value = y;
    return !xError.textContent && !yError.textContent && !rError.textContent;
}

form.addEventListener("submit", event => {
    if (!validateForm()) event.preventDefault();
});

async function drawCanvas() {
    const width = canvas.width;
    const height = canvas.height;
    const centerX = width / 2;
    const centerY = height / 2;
    const scale = (centerX - 30) / 5;

    ctx.clearRect(0, 0, width, height);

    const radii = selectedR()
        .sort((left, right) => Number(right) - Number(left));

    radii.forEach(radius => {
        drawArea(centerX, centerY, scale, Number(radius), radius);
    });
    drawAxes(centerX, centerY, scale, width, height);

    const hitsByRadius = new Map();

    if (radii.length > 0 && history.length > 0) {
        try {
            const responses = await Promise.all(radii.map(async radius => {
                const body = new URLSearchParams({r: radius});
                const response = await fetch(form.dataset.recalculateUrl, {
                    method: "POST",
                    body,
                });

                if (!response.ok) throw new Error(`Ошибка HTTP: ${response.status}`);

                const hits = await response.json();
                if (!Array.isArray(hits) || hits.length !== history.length
                    || !hits.every(hit => typeof hit === "boolean")) {
                    throw new Error("Некорректный ответ сервера");
                }

                return [radius, hits];
            }));

            responses.forEach(([radius, hits]) => hitsByRadius.set(radius, hits));
        } catch (error) {
            serverError.textContent = error.message;
        }
    }

    const uniquePoints = new Map();
    history.forEach((point, index) => {
        const key = `${point.x}:${point.y}`;
        if (!uniquePoints.has(key)) uniquePoints.set(key, {point, index});
    });

    uniquePoints.forEach(({point, index}) => {
        const hitRadii = radii.filter(radius => hitsByRadius.get(radius)?.[index]);
        drawPoint(
            centerX + point.x * scale,
            centerY - point.y * scale,
            hitRadii
        );
    });
}

function drawArea(centerX, centerY, scale, r, radiusKey) {
    const size = r * scale;

    ctx.save();
    ctx.fillStyle = areaFillColors[radiusKey];
    ctx.strokeStyle = areaColors[radiusKey];
    ctx.lineWidth = 2;

    // Первая четверть: прямоугольник [0; R/2] × [0; R].
    ctx.fillRect(centerX, centerY - size, size / 2, size);
    ctx.strokeRect(centerX, centerY - size, size / 2, size);

    // Третья четверть: четверть круга радиуса R.
    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.arc(centerX, centerY, size, Math.PI / 2, Math.PI);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    // Четвёртая четверть: треугольник.
    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.lineTo(centerX + size, centerY);
    ctx.lineTo(centerX, centerY + size / 2);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();
    ctx.restore();
}

function drawPoint(x, y, hitRadii) {
    const pointRadius = 6;

    if (hitRadii.length === 0) {
        ctx.beginPath();
        ctx.moveTo(x - pointRadius, y - pointRadius);
        ctx.lineTo(x + pointRadius, y + pointRadius);
        ctx.moveTo(x + pointRadius, y - pointRadius);
        ctx.lineTo(x - pointRadius, y + pointRadius);
        ctx.strokeStyle = "red";
        ctx.lineWidth = 2;
        ctx.stroke();
        return;
    } else {
        const sectorSize = Math.PI * 2 / hitRadii.length;

        hitRadii.forEach((radius, index) => {
            const start = -Math.PI / 2 + index * sectorSize;
            const end = start + sectorSize;

            ctx.beginPath();
            ctx.moveTo(x, y);
            ctx.arc(x, y, pointRadius, start, end);
            ctx.closePath();
            ctx.fillStyle = areaColors[radius];
            ctx.fill();
        });
    }

    ctx.beginPath();
    ctx.arc(x, y, pointRadius, 0, Math.PI * 2);
    ctx.strokeStyle = "white";
    ctx.lineWidth = 1;
    ctx.stroke();
}

function drawAxes(centerX, centerY, scale, width, height) {
    ctx.strokeStyle = "black";
    ctx.fillStyle = "black";
    ctx.lineWidth = 1;

    ctx.beginPath();
    ctx.moveTo(15, centerY);
    ctx.lineTo(width - 15, centerY);
    ctx.lineTo(width - 25, centerY - 5);
    ctx.moveTo(width - 15, centerY);
    ctx.lineTo(width - 25, centerY + 5);
    ctx.moveTo(centerX, height - 15);
    ctx.lineTo(centerX, 15);
    ctx.lineTo(centerX - 5, 25);
    ctx.moveTo(centerX, 15);
    ctx.lineTo(centerX + 5, 25);
    ctx.stroke();

    ctx.font = "14px sans-serif";
    ctx.fillText("X", width - 25, centerY - 15);
    ctx.fillText("Y", centerX + 12, 20);

    for (let value = -5; value <= 5; value++) {
        if (value === 0) continue;
        const x = centerX + value * scale;
        const y = centerY - value * scale;
        ctx.beginPath();
        ctx.moveTo(x, centerY - 4);
        ctx.lineTo(x, centerY + 4);
        ctx.moveTo(centerX - 4, y);
        ctx.lineTo(centerX + 4, y);
        ctx.stroke();
        ctx.fillText(String(value), x - 5, centerY + 18);
        ctx.fillText(String(value), centerX + 8, y + 4);
    }
    ctx.fillText("0", centerX + 7, centerY + 18);
}

rInputs.forEach(input => input.addEventListener("change", () => {
    rError.textContent = "";
    serverError.textContent = "";
    drawCanvas();
}));

xInputs.forEach(input => input.addEventListener("change", () => {
    graphXInput.disabled = true;
    graphXInput.removeAttribute("name");
    xError.textContent = "";
}));

canvas.addEventListener("click", event => {
    clearErrors();

    const radii = selectedR();
    if (radii.length === 0) {
        rError.textContent = "Для клика выберите хотя бы один R";
        return;
    }

    const rect = canvas.getBoundingClientRect();
    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;
    const scale = (centerX - 30) / 5;
    const pixelX = (event.clientX - rect.left) * canvas.width / rect.width;
    const pixelY = (event.clientY - rect.top) * canvas.height / rect.height;
    const mathX = (pixelX - centerX) / scale;
    const mathY = (centerY - pixelY) / scale;

    if (mathY <= -3 || mathY >= 5 || mathX < -5 || mathX > 5) {
        serverError.textContent = "Точка находится вне допустимого диапазона";
        return;
    }

    xInputs.forEach(input => input.checked = false);
    graphXInput.name = "x";
    graphXInput.value = mathX.toFixed(3);
    graphXInput.disabled = false;
    yInput.value = mathY.toFixed(3);
    form.requestSubmit();
});

window.addEventListener("pageshow", drawCanvas);
