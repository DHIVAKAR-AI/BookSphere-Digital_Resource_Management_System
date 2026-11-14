/**
 * Librarium Library Management System - REST API Client
 */
const API = {
  baseUrl: '',

  // Auth Storage Helpers
  getAuth() {
    try {
      const data = localStorage.getItem('librarium_auth');
      return data ? JSON.parse(data) : null;
    } catch (e) {
      return null;
    }
  },

  setAuth(authData) {
    localStorage.setItem('librarium_auth', JSON.stringify(authData));
  },

  clearAuth() {
    localStorage.removeItem('librarium_auth');
  },

  async request(endpoint, options = {}) {
    const url = `${this.baseUrl}${endpoint}`;
    const headers = {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
      ...options.headers
    };

    const auth = this.getAuth();
    if (auth && auth.token) {
      headers['Authorization'] = `Bearer ${auth.token}`;
    }

    try {
      const response = await fetch(url, { ...options, headers });
      
      if (response.status === 204) {
        return null;
      }

      const contentType = response.headers.get('content-type');
      const isJson = contentType && contentType.includes('application/json');
      const data = isJson ? await response.json() : await response.text();

      if (!response.ok) {
        let errorMsg = 'An error occurred';
        if (data && typeof data === 'object') {
          if (data.details && Array.isArray(data.details) && data.details.length > 0) {
            errorMsg = data.details.join(', ');
          } else if (data.message) {
            errorMsg = data.message;
          } else if (data.error) {
            errorMsg = data.error;
          }
        } else if (typeof data === 'string' && data) {
          errorMsg = data;
        }
        throw new Error(errorMsg);
      }

      return data;
    } catch (err) {
      console.error(`API Error [${endpoint}]:`, err);
      throw err;
    }
  },

  // ===== AUTHENTICATION APIS =====
  async login(usernameOrEmail, password) {
    const res = await this.request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ usernameOrEmail, password })
    });
    this.setAuth(res);
    return res;
  },

  async signup(fullName, username, email, password, role = 'STUDENT') {
    const res = await this.request('/api/auth/signup', {
      method: 'POST',
      body: JSON.stringify({ fullName, username, email, password, role })
    });
    this.setAuth(res);
    return res;
  },

  async getCurrentUser() {
    return this.request('/api/auth/me');
  },

  async logout() {
    try {
      await this.request('/api/auth/logout', { method: 'POST' });
    } catch (e) {
      // Ignore if session already expired
    } finally {
      this.clearAuth();
    }
  },

  // ===== DASHBOARD APIS =====
  getDashboardStats() {
    return this.request('/api/dashboard/stats');
  },

  getRecentActivity(limit = 8) {
    return this.request(`/api/dashboard/recent-activity?limit=${limit}`);
  },

  // ===== BOOKS APIS =====
  getBooks(search = '', status = '') {
    const params = new URLSearchParams();
    if (search) params.append('search', search);
    if (status) params.append('status', status);
    const queryString = params.toString();
    return this.request(`/api/books${queryString ? '?' + queryString : ''}`);
  },

  getBookById(id) {
    return this.request(`/api/books/${id}`);
  },

  createBook(bookData) {
    return this.request('/api/books', {
      method: 'POST',
      body: JSON.stringify(bookData)
    });
  },

  deleteBook(id) {
    return this.request(`/api/books/${id}`, {
      method: 'DELETE'
    });
  },

  searchBooks(query) {
    return this.request(`/api/books/search?query=${encodeURIComponent(query)}`);
  },

  // ===== CIRCULATION APIS =====
  issueBook(issueData) {
    return this.request('/api/circulation/issue', {
      method: 'POST',
      body: JSON.stringify(issueData)
    });
  },

  returnBook(returnData) {
    return this.request('/api/circulation/return', {
      method: 'POST',
      body: JSON.stringify(returnData)
    });
  },

  markDamaged(damageData) {
    return this.request('/api/circulation/damage', {
      method: 'POST',
      body: JSON.stringify(damageData)
    });
  },

  getCirculationHistory(type = '', query = '') {
    const params = new URLSearchParams();
    if (type) params.append('type', type);
    if (query) params.append('query', query);
    const queryString = params.toString();
    return this.request(`/api/circulation/history${queryString ? '?' + queryString : ''}`);
  }
};
