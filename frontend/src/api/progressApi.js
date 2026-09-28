import apiClient from './apiClient';

const API_URL = '/progress';

export const getProgress = async (userId) => {
    try {
        const response = await apiClient.get(`${API_URL}/${userId}`);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const updateProgress = async (progressId, progressData) => {
    try {
        const response = await apiClient.put(`${API_URL}/${progressId}`, progressData);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const deleteProgress = async (progressId) => {
    try {
        await apiClient.delete(`${API_URL}/${progressId}`);
    } catch (error) {
        throw error;
    }
};

export const createProgress = async (progressData) => {
    try {
        const response = await apiClient.post(API_URL, progressData);
        return response.data;
    } catch (error) {
        throw error;
    }
};