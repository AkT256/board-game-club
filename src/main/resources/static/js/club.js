'use strict';

document.addEventListener('submit', (event) => {
    const message = event.target.dataset.confirm;
    if (message && !window.confirm(message)) {
        event.preventDefault();
    }
});

function markActivePage() {
    const path = window.location.pathname;
    const section = path.startsWith('/manage/games/') ? '/games'
        : path.startsWith('/manage/events/') ? '/events' : path;
    document.querySelectorAll('.nav-links a').forEach((link) => {
        if (new URL(link.href).pathname === section) {
            link.setAttribute('aria-current', 'page');
        }
    });
}

function setupCatalog() {
    const layout = document.getElementById('catalog-layout');
    if (!layout) return;
    const rows = Array.from(layout.querySelectorAll('.game-row'));
    if (!rows.length) return;

    const details = document.getElementById('game-details');
    const eventsLink = document.getElementById('detail-events');
    const eventsUrl = new URL(eventsLink.href);
    function selectGame(row) {
        rows.forEach((item) => {
            item.classList.toggle('selected', item === row);
            item.querySelector('.game-select').setAttribute('aria-pressed', String(item === row));
        });
        const title = row.querySelector('.game-title').textContent.trim();
        document.getElementById('detail-title').textContent = title;
        document.getElementById('detail-category').textContent = row.querySelector('.game-category').textContent;
        document.getElementById('detail-players').textContent = row.querySelector('.game-players').textContent;
        document.getElementById('detail-duration').textContent = row.querySelector('.game-duration').textContent;
        document.getElementById('detail-description').textContent = row.querySelector('.row-description').textContent;
        eventsUrl.searchParams.set('q', title);
        eventsLink.href = eventsUrl.href;
    }

    rows.forEach((row) => {
        const button = row.querySelector('.game-select');
        button.hidden = false;
        button.addEventListener('click', () => {
            selectGame(row);
            if (window.innerWidth < 1200) details.scrollIntoView({block: 'nearest'});
        });
        row.addEventListener('click', (event) => {
            if (!event.target.closest('button, a, form, input, select')) selectGame(row);
        });
    });
    selectGame(rows[0]);
    details.hidden = false;
    layout.classList.add('catalog-enhanced');
}

function setupCalendar() {
    const table = document.getElementById('schedule-table');
    if (!table) return;
    const panel = document.getElementById('calendar-panel');
    const grid = document.getElementById('calendar-grid');
    const listButton = document.getElementById('list-view');
    const calendarButton = document.getElementById('calendar-view');
    const rows = Array.from(table.querySelectorAll('.event-row'));
    const dates = rows.map((row) => row.dataset.date).sort();
    const todayParts = new Intl.DateTimeFormat('en-CA', {
        timeZone: 'Europe/Moscow', year: 'numeric', month: '2-digit', day: '2-digit'
    }).formatToParts(new Date());
    const part = (type) => todayParts.find((p) => p.type === type).value;
    const today = `${part('year')}-${part('month')}-${part('day')}`;
    const initial = dates.some((date) => date.startsWith(today.slice(0, 7))) ? today
        : (dates.find((date) => date >= today) || dates.at(-1) || today);
    let month = new Date(Number(initial.slice(0, 4)), Number(initial.slice(5, 7)) - 1, 1);
    const monthFormat = new Intl.DateTimeFormat('ru-RU', {month: 'long', year: 'numeric'});
    const fullDate = new Intl.DateTimeFormat('ru-RU', {day: 'numeric', month: 'long', year: 'numeric'});

    function setView(calendar) {
        panel.hidden = !calendar;
        table.hidden = calendar;
        listButton.setAttribute('aria-pressed', String(!calendar));
        calendarButton.setAttribute('aria-pressed', String(calendar));
        if (calendar) renderMonth();
    }

    function renderMonth() {
        grid.replaceChildren();
        const year = month.getFullYear();
        const m = month.getMonth();
        document.getElementById('calendar-month').textContent = monthFormat.format(month);
        const offset = (month.getDay() + 6) % 7;
        const days = new Date(year, m + 1, 0).getDate();
        const count = Math.ceil((offset + days) / 7) * 7;
        let hasEvents = false;
        for (let i = 0; i < count; i++) {
            const day = i - offset + 1;
            const cell = document.createElement('div');
            cell.className = 'calendar-day';
            grid.append(cell);
            if (day < 1 || day > days) {
                cell.classList.add('outside-month');
                cell.setAttribute('aria-hidden', 'true');
                continue;
            }
            const date = `${year}-${String(m + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
            const number = document.createElement('span');
            number.className = 'calendar-day-number';
            number.textContent = String(day);
            cell.append(number);
            if (date === today) cell.classList.add('today');
            const meetings = rows.filter((row) => row.dataset.date === date)
                .sort((a, b) => a.dataset.time.localeCompare(b.dataset.time));
            meetings.forEach((row) => {
                hasEvents = true;
                const button = document.createElement('button');
                button.type = 'button';
                button.className = 'calendar-event';
                const cancelled = row.dataset.cancelled === 'true';
                if (cancelled) button.classList.add('cancelled');
                button.textContent = `${row.dataset.time} ${row.dataset.title}${cancelled ? ' (отменена)' : ''}`;
                button.setAttribute('aria-label', `${fullDate.format(new Date(year, m, day))}, ${button.textContent}`);
                button.addEventListener('click', () => {
                    setView(false);
                    row.focus();
                    row.scrollIntoView({block: 'center'});
                });
                cell.append(button);
            });
        }
        document.getElementById('calendar-empty').hidden = hasEvents;
    }

    function moveMonth(amount) {
        month = new Date(month.getFullYear(), month.getMonth() + amount, 1);
        renderMonth();
    }

    document.getElementById('month-prev').addEventListener('click', () => moveMonth(-1));
    document.getElementById('month-next').addEventListener('click', () => moveMonth(1));
    document.getElementById('month-today').addEventListener('click', () => {
        month = new Date(Number(today.slice(0, 4)), Number(today.slice(5, 7)) - 1, 1);
        renderMonth();
    });
    listButton.addEventListener('click', () => setView(false));
    calendarButton.addEventListener('click', () => setView(true));
    document.getElementById('schedule-tools').hidden = false;
}

markActivePage();
setupCatalog();
setupCalendar();
