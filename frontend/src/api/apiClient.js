import axios from 'axios';

export const AUTH_TOKEN_KEY = 'learningapp.auth.token';

const apiOrigin = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');

const apiClient = axios.create({
    baseURL: `${apiOrigin}/api`,
});

apiClient.interceptors.request.use((config) => {
    const token = window.sessionStorage.getItem(AUTH_TOKEN_KEY);
    if (token) {
        config.headers = config.headers || {};
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

apiClient.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401 && typeof window !== 'undefined') {
            window.dispatchEvent(new Event('learningapp:unauthorized'));
        }
        return Promise.reject(error);
    }
);

export const getApiErrorMessage = (error) => {
    if (!error.response) {
        return 'The server could not be reached. Check your connection and try again.';
    }

    const { status, data } = error.response;
    if (status === 401) return 'Invalid username or password, or your session has expired.';
    if (status === 403) return 'You do not have permission to perform this action.';
    if (status === 404) return 'The requested service could not be found.';
    if (status >= 500) return 'The server encountered a problem. Please try again later.';
    return data?.message || 'Please check your information and try again.';
};

export default apiClient;