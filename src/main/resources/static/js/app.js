/**
 * Librarium Library Management System - Frontend Application Logic
 */

let pendingDeleteId = null;
let currentPreviewBook = null;
let searchDebounceTimeout = null;
let previewDebounceTimeout = null;

// ===== NAVIGATION =====
function showView(name) {
  document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
  document.querySelectorAll('nav a').forEach(a => a.classList.remove('active'));
  
  const targetView = document.getElementById('view-' + name);
  if (targetView) targetView.classList.add('active');
  
  const navEl = document.getElementById('nav-' + name);
  if (navEl) navEl.classList.add('active');

  const titles = {
    dashboard: 'Dashboard',
    books: 'All Books',
    issue: 'Issue Book',
    return: 'Return Book',
    history: 'Circulation Log',
    damaged: 'Damaged / Lost',
    search: 'Search Results'
  };
  document.getElementById('topbar-title').textContent = titles[name] || 'Librarium';

  if (name === 'dashboard') loadDashboard();
  if (name === 'books') loadBooks();
  if (name === 'history') loadHistory();
}

// ===== TOAST NOTIFICATIONS =====
function toast(msg, type = 'success') {
  const container = document.getElementById('toastContainer');
  const icons = {
    success: 'fa-circle-check',
    error: 'fa-circle-xmark',
    warning: 'fa-triangle-exclamation'
  };
  const t = document.createElement('div');
  t.className = `toast ${type}`;
  t.innerHTML = `<i class="fas ${icons[type] || icons.success}"></i> <span>${msg}</span>`;
  container.appendChild(t);
  setTimeout(() => t.remove(), 4000);
}

// ===== MODAL CONTROLS =====
function openModal(id) {
  const modal = document.getElementById('modal-' + id);
  if (modal) modal.classList.add('open');
}

function closeModal(id) {
  const modal = document.getElementById('modal-' + id);
  if (modal) modal.classList.remove('open');
  if (id === 'addBook') {
    ['add-id', 'add-name', 'add-author', 'add-copies'].forEach(i => {
      const el = document.getElementById(i);
      if (el) el.value = '';
    });
    const genreEl = document.getElementById('add-genre');
    if (genreEl) genreEl.value = '';
  }
}

// ===== STATS & DASHBOARD =====
async function updateStats() {
  try {
    const stats = await API.getDashboardStats();
    document.getElementById('stat-titles').textContent = stats.totalTitles;
    document.getElementById('stat-avail').textContent = stats.totalAvailableCopies;
    document.getElementById('stat-issued').textContent = stats.totalIssuedCopies;
    document.getElementById('stat-lost').textContent = stats.totalDamagedLostCopies;

    document.getElementById('sb-total').textContent = stats.totalTitles;
    document.getElementById('sb-copies').textContent = stats.totalCopies;
    document.getElementById('sb-issued').textContent = stats.totalIssuedCopies;
    document.getElementById('sb-lost').textContent = stats.totalDamagedLostCopies;

    setConnectionStatus(true);
  } catch (err) {
    setConnectionStatus(false);
  }
}

function setConnectionStatus(connected) {
  const pill = document.getElementById('backendStatusPill');
  if (!pill) return;
  if (connected) {
    pill.style.background = '#ecfdf5';
    pill.style.color = '#065f46';
    pill.style.borderColor = '#a7f3d0';
    pill.innerHTML = `<span class="pulse-dot" style="background:#10b981;"></span> Spring Boot Connected`;
  } else {
    pill.style.background = '#fef2f2';
    pill.style.color = '#991b1b';
    pill.style.borderColor = '#fecaca';
    pill.innerHTML = `<span class="pulse-dot" style="background:#ef4444;"></span> Server Offline`;
  }
}

async function loadDashboard() {
  await updateStats();
  
  // Load recent activity
  const recentContainer = document.getElementById('recentActivity');
  recentContainer.innerHTML = `<div style="text-align:center;padding:2rem;"><span class="spinner"></span> Loading activity...</div>`;
  
  try {
    const recent = await API.getRecentActivity(8);
    if (!recent || !recent.length) {
      recentContainer.innerHTML = `
        <div class="empty-state">
          <i class="fas fa-clock-rotate-left"></i>
          <h3>No activity yet</h3>
          <p>Issue or return books to see circulation history.</p>
        </div>`;
    } else {
      recentContainer.innerHTML = `
        <table>
          <thead>
            <tr><th>Event</th><th>Book</th><th>Student</th><th>Date & Time</th></tr>
          </thead>
          <tbody>
            ${recent.map(h => `
              <tr>
                <td>${typeTag(h.type)}</td>
                <td>${escapeHtml(h.bookTitle)} <span style="color:var(--brown-light);font-size:0.78rem;">#${h.bookId}</span></td>
                <td>${escapeHtml(h.studentName || '—')}</td>
                <td style="color:var(--brown-light);font-size:0.82rem;">${fmtDate(h.timestamp)}</td>
              </tr>
            `).join('')}
          </tbody>
        </table>`;
    }
  } catch (err) {
    recentContainer.innerHTML = `<div class="empty-state"><p style="color:var(--rust);">Failed to load recent activity.</p></div>`;
  }

  // Load preview of books
  const booksContainer = document.getElementById('dashBooksTable');
  booksContainer.innerHTML = `<div style="text-align:center;padding:2rem;"><span class="spinner"></span> Loading books...</div>`;

  try {
    const books = await API.getBooks();
    const previewBooks = books.slice(0, 5);
    if (!previewBooks.length) {
      booksContainer.innerHTML = `
        <div class="empty-state">
          <i class="fas fa-book"></i>
          <h3>No books yet</h3>
          <p>Add your first book to get started.</p>
        </div>`;
    } else {
      booksContainer.innerHTML = `
        <table>
          <thead>
            <tr><th>ID</th><th>Title</th><th>Author</th><th>Available</th><th>Status</th></tr>
          </thead>
          <tbody>
            ${previewBooks.map(b => `
              <tr>
                <td style="color:var(--brown-light);">#${b.id}</td>
                <td style="font-weight:500;">${escapeHtml(b.title)}</td>
                <td style="color:var(--brown-mid);">${escapeHtml(b.author || '—')}</td>
                <td><strong>${b.availableCopies}</strong></td>
                <td>${availBadge(b)}</td>
              </tr>
            `).join('')}
          </tbody>
        </table>`;
    }
  } catch (err) {
    booksContainer.innerHTML = `<div class="empty-state"><p style="color:var(--rust);">Failed to load books catalog.</p></div>`;
  }
}

// ===== ALL BOOKS TABLE =====
async function loadBooks() {
  const filter = (document.getElementById('bookFilter')?.value || '').trim();
  const statusFilter = document.getElementById('bookStatusFilter')?.value || '';
  const tbody = document.getElementById('booksTableBody');

  tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;padding:2rem;"><span class="spinner"></span> Loading books...</td></tr>`;

  try {
    const books = await API.getBooks(filter, statusFilter);
    if (!books || !books.length) {
      tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;padding:3rem;color:var(--brown-light);">No books found matching your criteria.</td></tr>`;
      return;
    }

    tbody.innerHTML = books.map(b => `
      <tr>
        <td style="color:var(--brown-light);font-size:0.82rem;">#${b.id}</td>
        <td>
          <div style="font-weight:500;">${escapeHtml(b.title)}</div>
          <div style="font-size:0.75rem;color:var(--brown-light);">${escapeHtml(b.author || 'Unknown')}${b.genre ? ' · ' + escapeHtml(b.genre) : ''}</div>
        </td>
        <td><span style="font-weight:600;color:var(--sage);">${b.availableCopies}</span></td>
        <td><span style="font-weight:600;color:var(--slate);">${b.issuedCopies}</span></td>
        <td><span style="font-weight:600;color:${b.damagedLostCopies > 0 ? 'var(--rust)' : 'var(--brown-light)'};">${b.damagedLostCopies}</span></td>
        <td>${availBadge(b)}</td>
        <td>
          <div class="action-row">
            <button class="btn btn-ghost btn-sm" onclick="viewBookDetail(${b.id})" title="View Details"><i class="fas fa-eye"></i></button>
            <button class="btn btn-ghost btn-sm" onclick="quickIssue(${b.id})" title="Issue Book" ${b.availableCopies <= 0 ? 'disabled style="opacity:0.4;cursor:not-allowed;"' : ''}><i class="fas fa-arrow-right-from-bracket"></i></button>
            <button class="btn btn-danger btn-sm" onclick="confirmDeleteBook(${b.id}, '${escapeHtml(b.title).replace(/'/g, "\\'")}')" title="Delete"><i class="fas fa-trash"></i></button>
          </div>
        </td>
      </tr>
    `).join('');
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;padding:2rem;color:var(--rust);">Error: ${escapeHtml(err.message)}</td></tr>`;
  }
}

// ===== BOOK DETAIL MODAL =====
async function viewBookDetail(id) {
  const body = document.getElementById('bookDetailBody');
  body.innerHTML = `<div style="text-align:center;padding:3rem;"><span class="spinner"></span> Loading book details...</div>`;
  openModal('bookDetail');

  try {
    const b = await API.getBookById(id);
    const hist = b.history || [];

    body.innerHTML = `
      <div class="detail-hero">
        <div style="font-size:0.72rem;letter-spacing:2px;color:var(--brown-light);margin-bottom:4px;text-transform:uppercase;">${escapeHtml(b.genre || 'General')} · ID #${b.id}</div>
        <h2>${escapeHtml(b.title)}</h2>
        <p>${escapeHtml(b.author || 'Unknown Author')}</p>
      </div>
      <div class="detail-stats">
        <div class="detail-stat"><div class="val" style="color:var(--sage);">${b.availableCopies}</div><div class="lbl">Available</div></div>
        <div class="detail-stat"><div class="val" style="color:var(--slate);">${b.issuedCopies}</div><div class="lbl">Issued</div></div>
        <div class="detail-stat"><div class="val" style="color:var(--rust);">${b.damagedLostCopies}</div><div class="lbl">Dmg/Lost</div></div>
      </div>
      <div class="timeline">
        <div style="font-size:0.75rem;font-weight:500;color:var(--brown-mid);text-transform:uppercase;letter-spacing:1px;margin-bottom:0.8rem;">Circulation History</div>
        ${hist.length ? hist.map(h => timelineItem(h)).join('') : '<p style="color:var(--brown-light);font-size:0.85rem;text-align:center;padding:1rem;">No circulation history yet.</p>'}
      </div>`;

    const issueBtn = document.getElementById('detail-issue-btn');
    issueBtn.onclick = () => { closeModal('bookDetail'); quickIssue(id); };
    if (b.availableCopies === 0) {
      issueBtn.disabled = true;
      issueBtn.style.opacity = '0.5';
      issueBtn.title = 'No copies available';
    } else {
      issueBtn.disabled = false;
      issueBtn.style.opacity = '1';
    }
  } catch (err) {
    body.innerHTML = `<div style="padding:2rem;text-align:center;color:var(--rust);">${escapeHtml(err.message)}</div>`;
  }
}

function timelineItem(h) {
  let iconClass = 'issued', icon = 'fa-arrow-right';
  if (h.type === 'RETURNED') { iconClass = 'returned'; icon = 'fa-check'; }
  else if (h.type === 'DAMAGED') { iconClass = 'damaged'; icon = 'fa-exclamation'; }

  let meta = '';
  if (h.studentName) meta += `<span>${escapeHtml(h.studentName)}</span>`;
  if (h.phoneNumber) meta += ` · <span>${escapeHtml(h.phoneNumber)}</span>`;
  if (h.returnCondition && h.returnCondition !== 'good') meta += ` · Condition: <span style="text-transform:capitalize;">${escapeHtml(h.returnCondition)}</span>`;
  if (h.reason) meta += ` · ${escapeHtml(h.reason)}`;
  if (h.copiesAffected && h.copiesAffected > 1) meta += ` · ${h.copiesAffected} copies`;
  if (h.notes) meta += ` · <em>${escapeHtml(h.notes)}</em>`;

  return `
    <div class="timeline-item">
      <div class="timeline-icon ${iconClass}"><i class="fas ${icon}"></i></div>
      <div class="timeline-content">
        <div class="type">${h.type === 'DAMAGED' ? 'Damaged / Lost' : h.type.charAt(0) + h.type.slice(1).toLowerCase()}</div>
        ${meta ? `<div class="meta">${meta}</div>` : ''}
        <div class="date">${fmtDate(h.timestamp)}</div>
      </div>
    </div>`;
}

function quickIssue(id) {
  showView('issue');
  const input = document.getElementById('issue-id');
  if (input) {
    input.value = id;
    previewBook('issue');
  }
}

// ===== ADD BOOK =====
async function addBook() {
  const idVal = document.getElementById('add-id').value.trim();
  const title = document.getElementById('add-name').value.trim();
  const author = document.getElementById('add-author').value.trim();
  const genre = document.getElementById('add-genre').value;
  const copies = parseInt(document.getElementById('add-copies').value);

  if (!title || isNaN(copies) || copies < 1) {
    toast('Please enter a valid book title and number of copies.', 'error');
    return;
  }

  const payload = {
    title,
    author,
    genre,
    copies
  };
  if (idVal) {
    payload.id = parseInt(idVal);
  }

  try {
    const newBook = await API.createBook(payload);
    toast(`"${newBook.title}" added successfully!`);
    closeModal('addBook');
    updateStats();
    if (document.getElementById('view-books').classList.contains('active')) loadBooks();
    if (document.getElementById('view-dashboard').classList.contains('active')) loadDashboard();
  } catch (err) {
    toast(err.message, 'error');
  }
}

// ===== DELETE BOOK =====
function confirmDeleteBook(id, title) {
  pendingDeleteId = id;
  document.getElementById('delete-book-name').textContent = `"${title}"`;
  openModal('deleteConfirm');
}

async function confirmDelete() {
  if (!pendingDeleteId) return;
  try {
    await API.deleteBook(pendingDeleteId);
    toast('Book deleted successfully.', 'success');
    closeModal('deleteConfirm');
    pendingDeleteId = null;
    updateStats();
    if (document.getElementById('view-books').classList.contains('active')) loadBooks();
    if (document.getElementById('view-dashboard').classList.contains('active')) loadDashboard();
  } catch (err) {
    toast(err.message, 'error');
  }
}

// ===== REAL-TIME BOOK PREVIEW =====
function previewBook(ctx) {
  clearTimeout(previewDebounceTimeout);
  previewDebounceTimeout = setTimeout(async () => {
    const idInput = document.getElementById(ctx + '-id');
    const preview = document.getElementById(ctx + '-preview');
    const id = parseInt(idInput?.value);

    if (!id || isNaN(id)) {
      if (preview) preview.style.display = 'none';
      return;
    }

    try {
      const book = await API.getBookById(id);
      currentPreviewBook = book;
      if (preview) {
        preview.style.display = 'block';
        document.getElementById(ctx + '-book-name').textContent = `${book.title}${book.author ? ' — ' + book.author : ''}`;
        if (ctx === 'issue') document.getElementById('issue-avail-tag').innerHTML = availBadge(book);
        if (ctx === 'return') document.getElementById('return-issued-tag').innerHTML = `<span class="badge blue">${book.issuedCopies} currently issued</span>`;
        if (ctx === 'dmg') document.getElementById('dmg-avail-tag').innerHTML = availBadge(book);
      }
    } catch (err) {
      if (preview) {
        preview.style.display = 'block';
        document.getElementById(ctx + '-book-name').textContent = `Book #${id} not found in catalog`;
        const tag = document.getElementById(ctx + '-avail-tag') || document.getElementById('return-issued-tag');
        if (tag) tag.innerHTML = `<span class="badge red">Not Found</span>`;
      }
    }
  }, 250);
}

// ===== CIRCULATION: ISSUE =====
async function issueBook() {
  const bookId = parseInt(document.getElementById('issue-id').value);
  const studentName = document.getElementById('issue-student').value.trim();
  const phoneNumber = document.getElementById('issue-phone').value.trim();
  const email = document.getElementById('issue-email').value.trim();

  if (!bookId) { toast('Please enter a valid Book ID.', 'error'); return; }
  if (!studentName) { toast('Please enter student name.', 'error'); return; }

  try {
    const res = await API.issueBook({ bookId, studentName, phoneNumber, email });
    toast(`Book issued to ${studentName} successfully!`);
    ['issue-id', 'issue-student', 'issue-phone', 'issue-email'].forEach(id => {
      const el = document.getElementById(id);
      if (el) el.value = '';
    });
    const prev = document.getElementById('issue-preview');
    if (prev) prev.style.display = 'none';
    updateStats();
  } catch (err) {
    toast(err.message, 'error');
  }
}

// ===== CIRCULATION: RETURN =====
async function returnBook() {
  const bookId = parseInt(document.getElementById('return-id').value);
  const studentName = document.getElementById('return-student').value.trim();
  const condition = document.getElementById('return-condition').value;
  const notes = document.getElementById('return-notes').value.trim();

  if (!bookId) { toast('Please enter a valid Book ID.', 'error'); return; }

  try {
    await API.returnBook({ bookId, studentName, condition, notes });
    toast('Book return confirmed successfully!');
    ['return-id', 'return-student', 'return-notes'].forEach(id => {
      const el = document.getElementById(id);
      if (el) el.value = '';
    });
    document.getElementById('return-condition').value = 'good';
    const prev = document.getElementById('return-preview');
    if (prev) prev.style.display = 'none';
    updateStats();
  } catch (err) {
    toast(err.message, 'error');
  }
}

// ===== CIRCULATION: DAMAGED / LOST =====
async function markDamaged() {
  const bookId = parseInt(document.getElementById('dmg-id').value);
  const copies = parseInt(document.getElementById('dmg-count').value);
  const reason = document.getElementById('dmg-reason').value;
  const notes = document.getElementById('dmg-notes').value.trim();

  if (!bookId) { toast('Please enter a Book ID.', 'error'); return; }
  if (!copies || copies < 1) { toast('Please enter a valid number of copies.', 'error'); return; }

  try {
    await API.markDamaged({ bookId, copies, reason, notes });
    toast(`${copies} copy marked as ${reason}.`, 'warning');
    ['dmg-id', 'dmg-count', 'dmg-notes'].forEach(id => {
      const el = document.getElementById(id);
      if (el) el.value = '';
    });
    document.getElementById('dmg-reason').value = 'Damaged';
    const prev = document.getElementById('dmg-preview');
    if (prev) prev.style.display = 'none';
    updateStats();
  } catch (err) {
    toast(err.message, 'error');
  }
}

// ===== CIRCULATION LOG VIEW =====
async function loadHistory() {
  const query = (document.getElementById('historyFilter')?.value || '').trim();
  const type = document.getElementById('historyTypeFilter')?.value || '';
  const container = document.getElementById('historyList');

  container.innerHTML = `<div style="text-align:center;padding:2rem;"><span class="spinner"></span> Loading circulation records...</div>`;

  try {
    const logs = await API.getCirculationHistory(type, query);
    if (!logs || !logs.length) {
      container.innerHTML = `
        <div class="empty-state">
          <i class="fas fa-clock-rotate-left"></i>
          <h3>No records found</h3>
          <p>Try adjusting your search filters.</p>
        </div>`;
      return;
    }

    container.innerHTML = `
      <div class="table-wrap">
        <table>
          <thead>
            <tr><th>Event</th><th>Book</th><th>Student / Detail</th><th>Date & Time</th></tr>
          </thead>
          <tbody>
            ${logs.map(h => `
              <tr>
                <td>${typeTag(h.type)}</td>
                <td>
                  <div style="font-weight:500;">${escapeHtml(h.bookTitle)}</div>
                  <div style="font-size:0.75rem;color:var(--brown-light);">#${h.bookId}</div>
                </td>
                <td style="font-size:0.85rem;color:var(--brown-mid);">
                  ${escapeHtml(h.studentName || (h.reason ? h.reason + (h.copiesAffected > 1 ? ' · ' + h.copiesAffected + ' copies' : '') : '—'))}
                </td>
                <td style="color:var(--brown-light);font-size:0.82rem;">${fmtDate(h.timestamp)}</td>
              </tr>
            `).join('')}
          </tbody>
        </table>
      </div>`;
  } catch (err) {
    container.innerHTML = `<div class="empty-state"><p style="color:var(--rust);">Error loading history: ${escapeHtml(err.message)}</p></div>`;
  }
}

// ===== GLOBAL SEARCH =====
function globalSearchHandler(query) {
  clearTimeout(searchDebounceTimeout);
  const q = query.trim();
  if (!q) return;

  searchDebounceTimeout = setTimeout(async () => {
    document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
    document.querySelectorAll('nav a').forEach(a => a.classList.remove('active'));
    document.getElementById('view-search').classList.add('active');
    document.getElementById('topbar-title').textContent = 'Search Results';

    const container = document.getElementById('searchResultsContent');
    container.innerHTML = `<div style="text-align:center;padding:3rem;"><span class="spinner"></span> Searching catalog for "${escapeHtml(q)}"...</div>`;

    try {
      const results = await API.searchBooks(q);
      document.getElementById('searchResultTitle').textContent = `Search: "${q}" — ${results.length} result(s)`;

      if (!results || !results.length) {
        container.innerHTML = `
          <div class="empty-state">
            <i class="fas fa-magnifying-glass"></i>
            <h3>No results found</h3>
            <p>No books match "${escapeHtml(q)}".</p>
          </div>`;
        return;
      }

      container.innerHTML = `
        <div class="table-wrap">
          <table>
            <thead>
              <tr><th>ID</th><th>Title</th><th>Author</th><th>Genre</th><th>Available</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
              ${results.map(b => `
                <tr>
                  <td style="color:var(--brown-light);">#${b.id}</td>
                  <td style="font-weight:500;">${highlight(b.title, q)}</td>
                  <td style="color:var(--brown-mid);">${highlight(b.author || '—', q)}</td>
                  <td style="color:var(--brown-mid);">${escapeHtml(b.genre || '—')}</td>
                  <td><strong>${b.availableCopies}</strong></td>
                  <td>${availBadge(b)}</td>
                  <td>
                    <div class="action-row">
                      <button class="btn btn-ghost btn-sm" onclick="viewBookDetail(${b.id})"><i class="fas fa-eye"></i></button>
                      <button class="btn btn-ghost btn-sm" onclick="quickIssue(${b.id})" ${b.availableCopies <= 0 ? 'disabled style="opacity:0.4;"' : ''}><i class="fas fa-arrow-right-from-bracket"></i></button>
                    </div>
                  </td>
                </tr>
              `).join('')}
            </tbody>
          </table>
        </div>`;
    } catch (err) {
      container.innerHTML = `<div class="empty-state"><p style="color:var(--rust);">Search failed: ${escapeHtml(err.message)}</p></div>`;
    }
  }, 300);
}

// ===== BADGES & FORMATTING =====
function typeTag(type) {
  if (type === 'ISSUED') return `<span class="badge blue"><i class="fas fa-arrow-right" style="font-size:0.65rem;margin-right:4px;"></i>Issued</span>`;
  if (type === 'RETURNED') return `<span class="badge green"><i class="fas fa-check" style="font-size:0.65rem;margin-right:4px;"></i>Returned</span>`;
  return `<span class="badge red"><i class="fas fa-exclamation" style="font-size:0.65rem;margin-right:4px;"></i>Damaged</span>`;
}

function availBadge(b) {
  if (b.availableCopies > 0) return `<span class="badge green">Available</span>`;
  if (b.issuedCopies > 0) return `<span class="badge amber">All Issued</span>`;
  return `<span class="badge red">None</span>`;
}

function fmtDate(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  return d.toLocaleString('en-US', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit', hour12: true });
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

function highlight(text, q) {
  if (!text || !q) return escapeHtml(text);
  const lowerText = text.toLowerCase();
  const lowerQ = q.toLowerCase();
  const idx = lowerText.indexOf(lowerQ);
  if (idx === -1) return escapeHtml(text);
  
  const before = text.slice(0, idx);
  const match = text.slice(idx, idx + q.length);
  const after = text.slice(idx + q.length);
  return `${escapeHtml(before)}<mark style="background:#fff3cd;padding:1px 2px;border-radius:3px;">${escapeHtml(match)}</mark>${escapeHtml(after)}`;
}

// ===== CLOSE MODAL ON OVERLAY CLICK & ESC =====
document.querySelectorAll('.modal-overlay').forEach(overlay => {
  overlay.addEventListener('click', e => {
    if (e.target === overlay) overlay.classList.remove('open');
  });
});

document.addEventListener('keydown', e => {
  if (e.key === 'Escape') {
    document.querySelectorAll('.modal-overlay.open').forEach(m => m.classList.remove('open'));
  }
});

// ===== AUTHENTICATION STATE & PROFILE =====
function checkAuthState() {
  const profileArea = document.getElementById('userProfileArea');
  const navAuthLink = document.getElementById('nav-auth-link');
  const navAuthText = document.getElementById('nav-auth-text');
  const auth = API.getAuth();

  if (auth && auth.token) {
    if (profileArea) {
      profileArea.innerHTML = `
        <div style="display:flex; align-items:center; gap:8px; background:var(--cream); padding:5px 12px; border-radius:100px; border:1px solid var(--parchment);">
          <i class="fas fa-circle-user" style="color:var(--gold); font-size:1.15rem;"></i>
          <span style="font-size:0.83rem; font-weight:600; color:var(--brown-dark);">${escapeHtml(auth.fullName || auth.username)}</span>
          <span class="badge ${auth.role === 'LIBRARIAN' ? 'amber' : 'green'}" style="font-size:0.65rem; padding:2px 7px;">${escapeHtml(auth.role || 'MEMBER')}</span>
          <button class="btn btn-ghost btn-sm" onclick="handleLogout()" title="Sign Out" style="padding:2px 6px; margin-left:4px; border:none; background:transparent; cursor:pointer;">
            <i class="fas fa-right-from-bracket" style="color:var(--rust);"></i>
          </button>
        </div>`;
    }
    if (navAuthLink && navAuthText) {
      navAuthLink.href = 'javascript:void(0)';
      navAuthLink.onclick = handleLogout;
      navAuthText.innerHTML = `${escapeHtml(auth.fullName || auth.username)} &nbsp;<span style="color:var(--rust); font-size:0.75rem;"><i class="fas fa-right-from-bracket"></i> Sign Out</span>`;
    }
  } else {
    if (profileArea) {
      profileArea.innerHTML = `
        <a href="/login.html" class="btn btn-ghost btn-sm">
          <i class="fas fa-arrow-right-to-bracket"></i> Sign In
        </a>
        <a href="/login.html?tab=signup" class="btn btn-ghost btn-sm" style="border-style:dashed;">
          <i class="fas fa-user-plus"></i> Register
        </a>`;
    }
    if (navAuthLink && navAuthText) {
      navAuthLink.href = '/login.html';
      navAuthLink.onclick = null;
      navAuthText.textContent = 'Sign In / Register';
    }
  }
}

async function handleLogout() {
  await API.logout();
  toast('Signed out successfully. Redirecting to login...', 'success');
  setTimeout(() => {
    window.location.href = '/login.html';
  }, 400);
}

// ===== INITIALIZE APPLICATION =====
window.addEventListener('DOMContentLoaded', () => {
  checkAuthState();
  showView('dashboard');
});

