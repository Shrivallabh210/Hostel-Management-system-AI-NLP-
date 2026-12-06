import axios from 'axios';

export const TOKEN_KEY = 'hostelease_token';
const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080' });

api.interceptors.request.use((cfg) => {
  const t = localStorage.getItem(TOKEN_KEY);
  if (t) cfg.headers.Authorization = `Bearer ${t}`;
  return cfg;
});

api.interceptors.response.use(
  (r) => r,
  (err) => {
    const url = err.config?.url || '';
    if (err.response?.status === 401 && !url.includes('/api/auth/login')) {
      localStorage.removeItem(TOKEN_KEY);
      window.dispatchEvent(new CustomEvent('hostelease:session-expired'));
    }
    return Promise.reject(err);
  }
);

export function errorMessage(err, fallback = 'Something went wrong') {
  const d = err?.response?.data;
  if (d?.errors) return Object.values(d.errors).join(' ');
  return d?.message || (err?.message === 'Network Error' ? 'Cannot reach the server. Is the backend running?' : fallback);
}

export default api;
