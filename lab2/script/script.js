import { drawGraph } from './graph.js';
import { validate } from './validator.js';
import { getHistory, saveToHistory, clearHistory } from './history.js';

const canvas = document.getElementById('graph');
const ctx = canvas.getContext('2d');

const form = document.getElementById('graph-form');
const inputX = document.getElementById('x-select');
const inputY = document.getElementById('input-y');
const errorX = document.getElementById('error-x');
const errorY = document.getElementById('error-y');
const errorR = document.getElementById('error-r');

const resultsBody = document.getElementById('results-body');
const clearBtn = document.getElementById('clear-button');

function getR() {
    const selectedR = document.querySelector('input[name="r"]:checked');
    if (!selectedR) return null;
    return parseFloat(selectedR.value);
}

function refresh() {
    try {
        const history = getHistory();
        let currentR = getR();

        if (currentR == null) {
            currentR = 3;
        }

        ctx.fillStyle = 'red';
        ctx.fillRect(10, 10, 50, 50);

        drawGraph(ctx, canvas.width, canvas.height, currentR, history);
        
        resultsBody.innerHTML = '';
        history.forEach(dot => {
            const row = document.createElement('tr');
            row.innerHTML = `<td>${dot.x}</td>
            <td>${dot.y}</td>
            <td>${dot.r}</td>
            <td class="${dot.hit ? 'status-hit' : 'status-miss'}">${dot.hit ? 'Попадание' : 'Промах'}</td>
            <td>${dot.currentTime || '-'}</td>
            <td>${dot.executionTime || '-'}</td>`;
            resultsBody.appendChild(row);
        });
    } catch (e) {
        console.error("Ошибка обновления страницы: ", e);
    }
}

document.querySelectorAll('input[name="r"]').forEach(checkbox => {
    checkbox.addEventListener('change', function() {
        if (this.checked) {
            document.querySelectorAll('input[name="r"]').forEach(cb => {
                if (cb !== this) cb.checked = false;
            });
        }
        refresh();
    });
});

form.addEventListener('submit', async (e) => {
    e.preventDefault();
    errorX.textContent = '';
    errorY.textContent = '';
    errorR.textContent = '';

    const xVal = inputX.value;
    const yVal = inputY.value;
    const selectedR = document.querySelector('input[name="r"]:checked');

    if (!selectedR) {
        errorR.textContent = "Выберите R:";
        return;
    }

    const finalR = selectedR.value;
    const { isValid, errors } = validate(xVal, yVal, finalR);

    if (!isValid) {
        errorX.textContent = errors.x || "";
        errorY.textContent = errors.y || "";
        errorR.textContent = errors.r || "";
        return;
    }

    const params = new URLSearchParams({
        x: xVal,
        y: yVal,
        r: finalR
    });
    
    try {
        const response = await fetch(`/fcgi-bin/server.jar?${params.toString()}`, {
            method: 'GET',
            cache: 'no-store'
        });

        const data = await response.json();

        if (data.error) {
            alert("Ошибка сервера: " + data.error);
            return;
        }
        
        const record = {
            x: data.x,
            y: data.y,
            r: data.r,
            hit: data.hit,
            currentTime: data.currentTime,
            executionTime: data.executionTime
        };
        saveToHistory(record);
        refresh();
    } catch (error) {
        alert("Ошибка сети или сервера завис. Посмотрите консоль F12.");
        console.error("Ошибка AJAX-запроса: ", error);
    }
});

clearBtn.addEventListener('click', () => {
    clearHistory();
    refresh();
});

window.addEventListener('load', refresh);
refresh();