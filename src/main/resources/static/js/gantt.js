/**
 * proPlanner - Gantt Chart con HTML/CSS
 *
 * Implementacion usando elementos HTML y CSS para maxima calidad visual.
 * Muestra dos barras por tarea:
 * - Barra superior (azul): Tiempo estimado
 * - Barra inferior (verde/rojo): Tiempo real
 */

(function() {
    'use strict';

    // Estado global
    let zoom = 1;
    let minDate, maxDate;
    let dayWidth = 3; // rem por dia (base)

    // Elementos DOM
    let ganttChart, ganttDates, ganttBody, todayLine;

    /**
     * Inicializa el diagrama de Gantt.
     */
    function init() {
        ganttChart = document.getElementById('ganttChart');
        ganttDates = document.getElementById('ganttDates');
        ganttBody = document.getElementById('ganttBody');
        todayLine = document.getElementById('ganttTodayLine');

        if (!ganttChart || !ganttBody) return;

        // Calcular rango de fechas
        calculateDateRange();

        // Configurar controles de zoom
        setupZoomControls();

        // Renderizar el Gantt
        render();

        // Manejar resize
        window.addEventListener('resize', debounce(render, 250));
    }

    /**
     * Calcula el rango de fechas minimo y maximo.
     */
    function calculateDateRange() {
        const rows = ganttBody.querySelectorAll('.gantt-row-bars');
        const allDates = [];

        rows.forEach(row => {
            const inicioEst = row.dataset.inicioEst;
            const finEst = row.dataset.finEst;
            const inicioReal = row.dataset.inicioReal;
            const finReal = row.dataset.finReal;

            if (inicioEst) allDates.push(new Date(inicioEst));
            if (finEst) allDates.push(new Date(finEst));
            if (inicioReal) allDates.push(new Date(inicioReal));
            if (finReal) allDates.push(new Date(finReal));
        });

        if (allDates.length === 0) {
            minDate = new Date();
            maxDate = new Date();
            maxDate.setDate(maxDate.getDate() + 30);
            return;
        }

        minDate = new Date(Math.min(...allDates));
        maxDate = new Date(Math.max(...allDates));

        // Agregar margen de 2 dias a cada lado
        minDate.setDate(minDate.getDate() - 2);
        maxDate.setDate(maxDate.getDate() + 2);
    }

    /**
     * Configura los controles de zoom.
     */
    function setupZoomControls() {
        const zoomIn = document.getElementById('zoomIn');
        const zoomOut = document.getElementById('zoomOut');
        const zoomReset = document.getElementById('zoomReset');
        const zoomLevel = document.getElementById('zoomLevel');

        if (zoomIn) {
            zoomIn.addEventListener('click', () => {
                zoom = Math.min(zoom + 0.25, 3);
                updateZoomDisplay();
                render();
            });
        }

        if (zoomOut) {
            zoomOut.addEventListener('click', () => {
                zoom = Math.max(zoom - 0.25, 0.5);
                updateZoomDisplay();
                render();
            });
        }

        if (zoomReset) {
            zoomReset.addEventListener('click', () => {
                zoom = 1;
                updateZoomDisplay();
                render();
            });
        }

        function updateZoomDisplay() {
            if (zoomLevel) {
                zoomLevel.textContent = Math.round(zoom * 100) + '%';
            }
        }
    }

    /**
     * Renderiza todo el Gantt.
     */
    function render() {
        const currentDayWidth = dayWidth * zoom;
        const totalDays = getDaysBetween(minDate, maxDate);

        // Establecer variable CSS para el ancho de dia
        ganttChart.style.setProperty('--day-width', currentDayWidth + 'rem');
        ganttChart.style.setProperty('--total-days', totalDays);

        // Renderizar header con fechas
        renderDates(totalDays, currentDayWidth);

        // Renderizar barras de tareas
        renderBars(currentDayWidth);

        // Posicionar linea de hoy
        renderTodayLine(currentDayWidth);
    }

    /**
     * Renderiza el header con las fechas.
     */
    function renderDates(totalDays, currentDayWidth) {
        ganttDates.innerHTML = '';
        ganttDates.style.width = (totalDays * currentDayWidth) + 'rem';

        const currentDate = new Date(minDate);

        for (let i = 0; i < totalDays; i++) {
            const dayEl = document.createElement('div');
            dayEl.className = 'gantt-date-cell';
            dayEl.style.width = currentDayWidth + 'rem';

            const day = currentDate.getDate();
            const isFirstOfMonth = day === 1 || i === 0;

            dayEl.innerHTML = `
                <span class="gantt-date-day">${day}</span>
                ${isFirstOfMonth ? `<span class="gantt-date-month">${getMonthShortName(currentDate.getMonth())}</span>` : ''}
            `;

            // Marcar fin de semana
            const dayOfWeek = currentDate.getDay();
            if (dayOfWeek === 0 || dayOfWeek === 6) {
                dayEl.classList.add('gantt-weekend');
            }

            ganttDates.appendChild(dayEl);
            currentDate.setDate(currentDate.getDate() + 1);
        }
    }

    /**
     * Renderiza las barras de cada tarea.
     */
    function renderBars(currentDayWidth) {
        const rows = ganttBody.querySelectorAll('.gantt-row-bars');

        rows.forEach(row => {
            // Limpiar barras anteriores
            row.innerHTML = '';

            const inicioEst = row.dataset.inicioEst;
            const finEst = row.dataset.finEst;
            const inicioReal = row.dataset.inicioReal;
            const finReal = row.dataset.finReal;
            const diasEst = parseInt(row.dataset.diasEst) || 0;
            const diasReal = parseInt(row.dataset.diasReal) || 0;

            // Establecer ancho del contenedor de barras
            const totalDays = getDaysBetween(minDate, maxDate);
            row.style.width = (totalDays * currentDayWidth) + 'rem';

            // Barra estimada
            if (inicioEst && finEst) {
                const barEst = createBar(
                    inicioEst,
                    finEst,
                    'gantt-bar-estimated',
                    `Est: ${diasEst}d`,
                    currentDayWidth
                );
                row.appendChild(barEst);
            }

            // Barra real
            if (inicioReal) {
                const endDate = finReal || formatDate(new Date());
                const isDelayed = diasReal > diasEst;
                const barClass = isDelayed ? 'gantt-bar-delayed' : 'gantt-bar-real';

                const barReal = createBar(
                    inicioReal,
                    endDate,
                    barClass,
                    `Real: ${diasReal}d`,
                    currentDayWidth
                );
                barReal.classList.add('gantt-bar-bottom');
                row.appendChild(barReal);
            }
        });
    }

    /**
     * Crea un elemento de barra.
     */
    function createBar(startDate, endDate, className, label, currentDayWidth) {
        const start = new Date(startDate);
        const end = new Date(endDate);

        const startOffset = getDaysBetween(minDate, start);
        const duration = getDaysBetween(start, end) + 1;

        const bar = document.createElement('div');
        bar.className = `gantt-bar ${className}`;
        bar.style.left = (startOffset * currentDayWidth) + 'rem';
        bar.style.width = (duration * currentDayWidth) + 'rem';

        // Agregar label si la barra es suficientemente ancha
        if (duration >= 2) {
            bar.innerHTML = `<span class="gantt-bar-label">${label}</span>`;
        }

        return bar;
    }

    /**
     * Posiciona la linea del dia actual.
     */
    function renderTodayLine(currentDayWidth) {
        if (!todayLine) return;

        const today = new Date();
        today.setHours(0, 0, 0, 0);

        if (today < minDate || today > maxDate) {
            todayLine.style.display = 'none';
            return;
        }

        todayLine.style.display = 'block';
        const offset = getDaysBetween(minDate, today);
        // Posicion: label width + offset de dias + medio dia
        const labelWidth = 10; // rem (debe coincidir con CSS)
        todayLine.style.left = `calc(${labelWidth}rem + ${(offset + 0.5) * currentDayWidth}rem)`;
    }

    // ========================
    // Funciones auxiliares
    // ========================

    /**
     * Calcula los dias entre dos fechas.
     */
    function getDaysBetween(date1, date2) {
        const d1 = new Date(date1);
        const d2 = new Date(date2);
        d1.setHours(0, 0, 0, 0);
        d2.setHours(0, 0, 0, 0);
        return Math.round((d2 - d1) / (1000 * 60 * 60 * 24));
    }

    /**
     * Formatea una fecha como YYYY-MM-DD.
     */
    function formatDate(date) {
        return date.toISOString().split('T')[0];
    }

    /**
     * Obtiene el nombre corto del mes.
     */
    function getMonthShortName(monthIndex) {
        const months = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun',
                        'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];
        return months[monthIndex];
    }

    /**
     * Debounce para optimizar eventos de resize.
     */
    function debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }

    // Inicializar cuando el DOM este listo
    document.addEventListener('DOMContentLoaded', init);

})();
