const API = '/api/v1';
const app = document.getElementById('app');

document.querySelectorAll('nav a').forEach(link => {
    link.addEventListener('click', (e) => {
        e.preventDefault();
        const page = e.target.dataset.page;
        if (page === 'books') loadBooks();
        if (page === 'authors') loadAuthors();
        if (page === 'genres') loadGenres();
    });
});

async function loadBooks() {
    const books = await fetch(`${API}/books`).then(r => r.json());
    app.innerHTML = `
        <h1>Список книг</h1>
        <p>
            <button class="btn" onclick="showBookForm()">Добавить книгу</button>
        </p>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Название</th>
                    <th>Автор</th>
                    <th>Жанры</th>
                    <th>Действия</th>
                </tr>
            </thead>
            <tbody>
                ${books.map(b => `
                    <tr>
                        <td>${b.id}</td>
                        <td><a href="#" onclick="event.preventDefault(); viewBook(${b.id})">${escapeHtml(b.title)}</a></td>
                        <td>${escapeHtml(b.author.fullName)}</td>
                        <td>${b.genres.map(g => escapeHtml(g.name)).join(', ')}</td>
                        <td>
                            <div class="actions">
                                <button class="btn icon-btn edit" onclick="showBookForm(${b.id})">✏️</button>
                                <button class="btn icon-btn" onclick="deleteBook(${b.id})">🗑️</button>
                            </div>
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function viewBook(id) {
    const book = await fetch(`${API}/books/${id}`).then(r => r.json());
    const comments = book.comments || [];

    app.innerHTML = `
        <h1>${escapeHtml(book.title)}</h1>
        <p><strong>Автор:</strong> ${escapeHtml(book.author.fullName)}</p>
        <p><strong>Жанры:</strong> ${book.genres.map(g => escapeHtml(g.name)).join(', ')}</p>

        <h2>Комментарии</h2>
        ${comments.length
            ? `<ul>${comments.map(c => `<li>${escapeHtml(c.text)}</li>`).join('')}</ul>`
            : '<p>Комментариев пока нет</p>'
        }

        <button class="btn" onclick="showBookForm(${book.id})">Редактировать</button>
        <button class="btn" onclick="loadBooks()">Назад</button>
    `;
}

async function showBookForm(id = null) {
    const [authors, genres, book] = await Promise.all([
        fetch(`${API}/authors`).then(r => r.json()),
        fetch(`${API}/genres`).then(r => r.json()),
        id ? fetch(`${API}/books/${id}`).then(r => r.json()) : Promise.resolve(null)
    ]);

    const selectedGenreIds = new Set(book ? book.genres.map(g => g.id) : []);

    app.innerHTML = `
        <h1>${id ? 'Редактирование книги' : 'Создание книги'}</h1>
        <form id="book-form">
            <p>
                <label for="title">Название</label><br>
                <input id="title" type="text" value="${book ? escapeHtml(book.title) : ''}" required>
            </p>
            <p>
                <label for="authorId">Автор</label><br>
                <select id="authorId">
                    ${authors.map(a => `<option value="${a.id}" ${book && book.author.id === a.id ? 'selected' : ''}>${escapeHtml(a.fullName)}</option>`).join('')}
                </select>
            </p>
            <fieldset>
                <legend>Жанры</legend>
                ${genres.map(g => `
                    <div>
                        <label>
                            <input type="checkbox" name="genreIds" value="${g.id}" ${selectedGenreIds.has(g.id) ? 'checked' : ''}>
                            <span>${escapeHtml(g.name)}</span>
                        </label>
                    </div>
                `).join('')}
            </fieldset>
            <p>
                <button class="btn" type="submit">Сохранить</button>
                <button class="btn" type="button" onclick="loadBooks()">Отмена</button>
            </p>
        </form>
    `;

    document.getElementById('book-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            title: document.getElementById('title').value,
            authorId: Number(document.getElementById('authorId').value),
            genreIds: Array.from(document.querySelectorAll('input[name="genreIds"]:checked')).map(cb => Number(cb.value))
        };

        await fetch(id ? `${API}/books/${id}` : `${API}/books`, {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        loadBooks();
    });
}

async function deleteBook(id) {
    await fetch(`${API}/books/${id}`, { method: 'DELETE' });
    loadBooks();
}

async function loadAuthors() {
    const authors = await fetch(`${API}/authors`).then(r => r.json());
    app.innerHTML = `
        <h1>Авторы</h1>
        <ul>${authors.map(a => `<li>${a.id}: ${escapeHtml(a.fullName)}</li>`).join('')}</ul>
    `;
}

async function loadGenres() {
    const genres = await fetch(`${API}/genres`).then(r => r.json());
    app.innerHTML = `
        <h1>Жанры</h1>
        <ul>${genres.map(g => `<li>${g.id}: ${escapeHtml(g.name)}</li>`).join('')}</ul>
    `;
}

function escapeHtml(str) {
    return String(str).replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

loadBooks();