"use strict";
const X_VALUES = [-5, -4, -3, -2, -1, 0, 1, 2, 3];
const R_VALUES = [1, 1.5, 2, 2.5, 3];
const form = document.getElementById("point_form");
const canvas = document.getElementById("plane");
const ctx = canvas.getContext("2d");
const WORLD_MIN = -5, WORLD_MAX = 5, PADDING = 34;
const scale = (canvas.width - 2 * PADDING) / (WORLD_MAX - WORLD_MIN);
const toPx = x => PADDING + (x - WORLD_MIN) * scale;
const toPy = y => canvas.height - PADDING - (y - WORLD_MIN) * scale;
const records = [...document.querySelectorAll("#result_body tr")].map(row => ({ x: Number(row.dataset.x), y: Number(row.dataset.y), r: Number(row.dataset.r), hit: row.dataset.hit === "true" }));
// Точная проверка десятичного числа без округления Number.
function parseDecimal(raw) {
    const normalized = raw.trim().replace(",", ".");
    if (raw.length > 256 || !/^-?(?:\d+(?:\.\d*)?|\.\d+)$/.test(normalized))
        return null;
    const [whole, fraction = ""] = normalized.split(".");
    const significantFraction = fraction.replace(/0+$/, "");
    const magnitude = BigInt(whole.replace("-", "") + significantFraction || "0");
    return { normalized, coefficient: normalized.startsWith("-") ? -magnitude : magnitude, scale: significantFraction.length };
}
function inRange(value, min, max) {
    const factor = 10n ** BigInt(value.scale);
    return value.coefficient >= BigInt(min) * factor && value.coefficient <= BigInt(max) * factor;
}
function drawGrid() {
    ctx.strokeStyle = "rgba(100,100,100,.14)";
    ctx.lineWidth = 1;
    for (let v = WORLD_MIN; v <= WORLD_MAX; v++) {
        ctx.beginPath();
        ctx.moveTo(toPx(v), toPy(WORLD_MIN));
        ctx.lineTo(toPx(v), toPy(WORLD_MAX));
        ctx.moveTo(toPx(WORLD_MIN), toPy(v));
        ctx.lineTo(toPx(WORLD_MAX), toPy(v));
        ctx.stroke();
    }
}
function drawRegion(r, outline = false) {
    ctx.fillStyle = "rgba(255,20,147,.48)";
    ctx.strokeStyle = "#ff1493";
    ctx.lineWidth = 2;
    // II четверть: треугольник.
    ctx.beginPath();
    ctx.moveTo(toPx(-r / 2), toPy(0));
    ctx.lineTo(toPx(0), toPy(0));
    ctx.lineTo(toPx(0), toPy(r));
    ctx.closePath();
    if (!outline)
        ctx.fill();
    ctx.stroke();
    // III четверть: четверть круга (Canvas направляет Y вниз).
    ctx.beginPath();
    ctx.moveTo(toPx(0), toPy(0));
    ctx.arc(toPx(0), toPy(0), r * scale, Math.PI, Math.PI / 2, true);
    ctx.closePath();
    if (!outline)
        ctx.fill();
    ctx.stroke();
    // IV четверть: квадрат.
    ctx.beginPath();
    ctx.rect(toPx(0), toPy(0), r * scale, r * scale);
    if (!outline)
        ctx.fill();
    ctx.stroke();
}
function drawAxes(r) {
    ctx.strokeStyle = "#222";
    ctx.fillStyle = "#222";
    ctx.lineWidth = 1.5;
    ctx.font = "12px Arial,sans-serif";
    ctx.beginPath();
    ctx.moveTo(toPx(-5), toPy(0));
    ctx.lineTo(toPx(5), toPy(0));
    ctx.moveTo(toPx(0), toPy(-5));
    ctx.lineTo(toPx(0), toPy(5));
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(toPx(5), toPy(0));
    ctx.lineTo(toPx(5) - 10, toPy(0) - 5);
    ctx.lineTo(toPx(5) - 10, toPy(0) + 5);
    ctx.closePath();
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(toPx(0), toPy(5));
    ctx.lineTo(toPx(0) - 5, toPy(5) + 10);
    ctx.lineTo(toPx(0) + 5, toPy(5) + 10);
    ctx.closePath();
    ctx.fill();
    ctx.fillText("x", toPx(5) - 18, toPy(0) - 9);
    ctx.fillText("y", toPx(0) + 8, toPy(5) + 18);
    if (!r)
        return;
    [[-r, "-R"], [-r / 2, "-R/2"], [r / 2, "R/2"], [r, "R"]].forEach(([v, label]) => {
        ctx.beginPath();
        ctx.moveTo(toPx(v), toPy(0) - 4);
        ctx.lineTo(toPx(v), toPy(0) + 4);
        ctx.moveTo(toPx(0) - 4, toPy(v));
        ctx.lineTo(toPx(0) + 4, toPy(v));
        ctx.stroke();
        ctx.fillText(label, toPx(v) - 12, toPy(0) + 18);
        ctx.fillText(label, toPx(0) + 7, toPy(v) + 4);
    });
}
// Рисуем области всех выбранных радиусов и группируем точки.
function drawScene(radii) {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    drawGrid();
    const sorted = [...radii].sort((a, b) => b - a);
    sorted.forEach((r, i) => drawRegion(r, i > 0));
    drawAxes(sorted[0]);
    const groups = new Map();
    records.filter(p => radii.includes(p.r)).forEach(p => {
        const key = p.x + "," + p.y;
        if (!groups.has(key))
            groups.set(key, []);
        groups.get(key).push(p);
    });
    for (const points of groups.values()) {
        const p = points[0], mixed = points.some(q => q.hit !== p.hit);
        ctx.beginPath();
        ctx.arc(toPx(p.x), toPy(p.y), 6, 0, 2 * Math.PI);
        ctx.fillStyle = mixed ? "#d97706" : p.hit ? "#1a7f37" : "#c62828";
        ctx.fill();
        ctx.strokeStyle = "#fff";
        ctx.lineWidth = 2;
        ctx.stroke();
    }
}
if (form) {
    const xInput = document.getElementById("x_input"), yInput = document.getElementById("y_input"), rInput = document.getElementById("r_input");
    const xError = document.getElementById("x_error"), yError = document.getElementById("y_error"), rError = document.getElementById("r_error"), graphError = document.getElementById("graph_error");
    const buttons = [...document.querySelectorAll("#r_group button")];
    const selected = new Set(rInput.dataset.selected.split(",").filter(v => v !== "" && R_VALUES.includes(Number(v))));
    function currentR() { return [...selected].map(Number); }
    // Для каждого выбранного R создаём отдельное скрытое поле формы.
    function updateRadius() {
        buttons.forEach(b => { const active = selected.has(b.dataset.value); b.classList.toggle("active", active); b.setAttribute("aria-pressed", String(active)); });
        rInput.replaceChildren();
        selected.forEach(r => { const input = document.createElement("input"); input.type = "hidden"; input.name = "r"; input.value = r; rInput.append(input); });
        drawScene(currentR());
    }
    buttons.forEach(b => b.addEventListener("click", () => { const r = b.dataset.value; if (selected.has(r))
        selected.delete(r);
    else
        selected.add(r); rError.textContent = ""; graphError.textContent = ""; updateRadius(); }));
    function validateY() { const y = parseDecimal(yInput.value); const ok = y !== null && inRange(y, -3, 3); yError.textContent = ok ? "" : "Y должен быть числом от -3 до 3"; yInput.classList.toggle("invalid", !ok); return ok ? y : null; }
    yInput.addEventListener("input", () => { if (yInput.value.trim())
        validateY();
    else {
        yError.textContent = "";
        yInput.classList.remove("invalid");
    } });
    xInput.addEventListener("change", () => { xError.textContent = ""; });
    form.addEventListener("submit", event => {
        const xOk = xInput.value !== "" && X_VALUES.includes(Number(xInput.value));
        const y = validateY();
        const r = currentR();
        xError.textContent = xOk ? "" : "Выберите X";
        rError.textContent = r.length ? "" : "Выберите R";
        if (!xOk || !y || !r.length) {
            event.preventDefault();
            return;
        }
        yInput.value = y.normalized;
    });
    canvas.addEventListener("click", event => {
        const r = currentR();
        if (!r.length) {
            graphError.textContent = "Невозможно определить координаты: сначала выберите R";
            return;
        }
        const rect = canvas.getBoundingClientRect();
        const style = getComputedStyle(canvas);
        const left = parseFloat(style.borderLeftWidth), right = parseFloat(style.borderRightWidth), top = parseFloat(style.borderTopWidth), bottom = parseFloat(style.borderBottomWidth);
        const px = (event.clientX - rect.left - left) * canvas.width / (rect.width - left - right);
        const py = (event.clientY - rect.top - top) * canvas.height / (rect.height - top - bottom);
        const x = (px - PADDING) / scale + WORLD_MIN, y = (canvas.height - PADDING - py) / scale + WORLD_MIN;
        if (x < -5 || x > 5 || y < -5 || y > 5) {
            graphError.textContent = "Нажмите внутри координатной сетки";
            return;
        }
        const params = new URLSearchParams({ x: x.toFixed(6), y: y.toFixed(6), source: "graph" });
        r.forEach(value => params.append("r", String(value)));
        window.location.assign(form.action + "?" + params.toString());
    });
    updateRadius();
}
else
    drawScene(canvas.dataset.radius.split(",").map(Number).filter(r => R_VALUES.includes(r)));
for (const cell of document.querySelectorAll(".server_time")) {
    const date = new Date(cell.textContent);
    if (!Number.isNaN(date.getTime()))
        cell.textContent = date.toLocaleString("ru-RU");
}
