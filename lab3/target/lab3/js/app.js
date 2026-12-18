(function () {
    const form = document.getElementById("graph-form");
    const yInput = document.getElementById("input-y");
    const rInput = document.getElementById("input-r");
    const errorX = document.getElementById("error-x");
    const errorY = document.getElementById("error-y");
    const errorR = document.getElementById("error-r");
    const canvas = document.getElementById("graph");

    if (!canvas) return;
    const ctx = canvas.getContext("2d");
    if (!ctx) return;

    const WIDTH = canvas.width;
    const HEIGHT = canvas.height;
    const CX = WIDTH / 2;
    const CY = HEIGHT / 2;
    const SCALE = 45;

    function parseNum(raw) {
        if (typeof raw !== "string") return NaN;
        const normalized = raw.trim().replace(",", ".");
        if (normalized === "" || !/^[+-]?(\d+(\.\d*)?|\.\d+)$/.test(normalized)) {
            return NaN;
        }
        return Number(normalized);
    }

    function getValidR() {
        if (!rInput) return null;
        const r = parseNum(rInput.value);
        if (Number.isNaN(r) || r <= 2 || r >= 5) {
            return null;
        }
        return r;
    }

    function clearErrors() {
        if (errorX) errorX.textContent = "";
        if (errorY) errorY.textContent = "";
        if (errorR) errorR.textContent = "";
    }

    function validateForm() {
        clearErrors();
        let valid = true;

        const checkedX = form ? form.querySelectorAll("input[name='x']:checked") : [];
        if (!checkedX || checkedX.length === 0) {
            if (errorX) errorX.textContent = "Выберите хотя бы одно значение X";
            valid = false;
        }

        const y = yInput ? parseNum(yInput.value) : NaN;
        if (Number.isNaN(y) || y <= -3 || y >= 3) {
            if (errorY) errorY.textContent = "Y должен быть числом от -3 до 3 (не вкл.)";
            valid = false;
        }

        const r = getValidR();
        if (r === null) {
            if (errorR) errorR.textContent = "R должен быть числом от 2 до 5 (не вкл.)";
            valid = false;
        }

        if (valid) {
            yInput.value = String(y);
            rInput.value = String(r);
        }
        return valid;
    }

    function drawGraph(r) {
        ctx.clearRect(0, 0, WIDTH, HEIGHT);

        ctx.fillStyle = "#ffffff";
        ctx.fillRect(0, 0, WIDTH, HEIGHT);

        const displayR = (r !== null) ? r : 3;
        const pxR = displayR * SCALE;
        const pxHalfR = (displayR / 2) * SCALE;

        ctx.fillStyle = "rgba(30, 144, 255, 0.8)";

        ctx.fillRect(CX - pxR, CY - pxHalfR, pxR, pxHalfR);

        ctx.beginPath();
        ctx.moveTo(CX, CY);
        ctx.arc(CX, CY, pxR, -Math.PI / 2, 0, false);
        ctx.closePath();
        ctx.fill();

        ctx.beginPath();
        ctx.moveTo(CX, CY);
        ctx.lineTo(CX - pxHalfR, CY);
        ctx.lineTo(CX, CY + pxHalfR);
        ctx.closePath();
        ctx.fill();

        ctx.strokeStyle = "#000000";
        ctx.lineWidth = 1.8;

        ctx.beginPath();
        ctx.moveTo(10, CY);
        ctx.lineTo(WIDTH - 10, CY);
        ctx.lineTo(WIDTH - 20, CY - 6);
        ctx.moveTo(WIDTH - 10, CY);
        ctx.lineTo(WIDTH - 20, CY + 6);
        ctx.stroke();

        ctx.beginPath();
        ctx.moveTo(CX, HEIGHT - 10);
        ctx.lineTo(CX, 10);
        ctx.lineTo(CX - 6, 20);
        ctx.moveTo(CX, 10);
        ctx.lineTo(CX + 6, 20);
        ctx.stroke();

        ctx.fillStyle = "#000000";
        ctx.font = "14px Arial";
        ctx.fillText("x", WIDTH - 16, CY - 12);
        ctx.fillText("y", CX + 12, 18);

        const labelPrefix = (r !== null) ? "" : "";
        const rText = String(displayR);
        const halfRText = String(displayR/2);

        const ticksX = [
            { pos: CX - pxR, text: "-" + rText },
            { pos: CX - pxHalfR, text: "-" + halfRText },
            { pos: CX + pxHalfR, text: halfRText },
            { pos: CX + pxR, text: rText }
        ];
        for (const t of ticksX) {
            ctx.beginPath();
            ctx.moveTo(t.pos, CY - 5);
            ctx.lineTo(t.pos, CY + 5);
            ctx.stroke();
            ctx.fillText(labelPrefix + t.text, t.pos - 12, CY + 20);
        }

        const ticksY = [
            { pos: CY - pxR, text: rText },
            { pos: CY - pxHalfR, text: halfRText },
            { pos: CY + pxHalfR, text: "-" + halfRText },
            { pos: CY + pxR, text: "-" + rText }
        ];
        for (const t of ticksY) {
            ctx.beginPath();
            ctx.moveTo(CX - 5, t.pos);
            ctx.lineTo(CX + 5, t.pos);
            ctx.stroke();
            ctx.fillText(labelPrefix + t.text, CX + 10, t.pos + 5);
        }

        const points = Array.isArray(window.SAVED_POINTS) ? window.SAVED_POINTS : [];
        for (const pt of points) {
            const px = CX + Number(pt.x) * SCALE;
            const py = CY - Number(pt.y) * SCALE;

            ctx.beginPath();
            ctx.arc(px, py, 5, 0, Math.PI * 2);
            ctx.fillStyle = pt.hit ? "#11b800" : "#e02424";
            ctx.fill();
            ctx.strokeStyle = "#000000";
            ctx.lineWidth = 1;
            ctx.stroke();
        }
    }

    function submitPost(params) {
        const tempForm = document.createElement("form");
        tempForm.method = "POST";
        tempForm.action = window.CONTROLLER_URL || "controller";

        for (const [key, value] of Object.entries(params)) {
            const input = document.createElement("input");
            input.type = "hidden";
            input.name = key;
            input.value = value;
            tempForm.appendChild(input);
        }

        document.body.appendChild(tempForm);
        tempForm.submit();
    }

    if (form) {
        form.addEventListener("submit", (e) => {
            if (!validateForm()) {
                e.preventDefault();
            }
        });
    }

    canvas.addEventListener("click", (e) => {
        clearErrors();
        const r = getValidR();
        if (r === null) {
            if (errorR) {
                errorR.textContent = "Невозможно определить координаты: задайте радиус R";
            }
            return;
        }

        const rect = canvas.getBoundingClientRect();
        const scaleX = canvas.width / rect.width;
        const scaleY = canvas.height / rect.height;
        const clickX = (e.clientX - rect.left) * scaleX;
        const clickY = (e.clientY - rect.top) * scaleY;

        const mathX = ((clickX - CX) / SCALE).toFixed(2);
        const mathY = ((CY - clickY) / SCALE).toFixed(2);

        submitPost({
            x: mathX,
            y: mathY,
            r: String(r),
            fromGraph: "true"
        });
    });

    if (rInput) {
        rInput.addEventListener("input", () => {
            drawGraph(getValidR());
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", () => drawGraph(getValidR()));
    } else {
        drawGraph(getValidR());
    }
})();
