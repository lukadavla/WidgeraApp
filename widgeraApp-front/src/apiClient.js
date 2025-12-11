const API_BASE =
  process.env.REACT_APP_API_BASE ||
  (typeof window !== 'undefined' && window.location?.port === '3000'
    ? 'http://localhost:8080/api'
    : '/api');
console.log('API_BASE', API_BASE);
console.log(process.env.REACT_APP_API_BASE);


let authToken = null;

export async function apiRequest(path, options = {}) {
  const url = `${API_BASE}${path}`;
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  };

  if (authToken) {
    headers.Authorization = `Bearer ${authToken}`;
  }

  const response = await fetch(url, { ...options, headers });
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const err = new Error(data?.message || response.statusText);
    err.status = response.status;
    err.body = data;
    throw err;
  }

  return data;
}

export function setAuthToken(token) {
  authToken = token;
}

export function clearAuthToken() {
  authToken = null;
}

export function getApiBase() {
  return API_BASE;
}

