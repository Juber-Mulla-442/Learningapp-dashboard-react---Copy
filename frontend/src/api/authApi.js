import apiClient from './apiClient';

export const login = async (credentials) => {
    const response = await apiClient.post('/auth/login', credentials);
    return response.data;
};

export const register = async (registrationData) => {
    const response = await apiClient.post('/auth/register', registrationData);
    return response.data;
};

export const getCurrentUser = async () => {
    const response = await apiClient.get('/auth/me');
    return response.data;
};

export const forgotPassword = async (email) => {
    const response = await apiClient.post('/auth/forgot-password', { email });
    return response.data;
};

export const resetPassword = async (payload) => {
    const response = await apiClient.post('/auth/reset-password', payload);
    return response.data;
};
