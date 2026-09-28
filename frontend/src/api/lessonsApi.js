import apiClient from './apiClient';

const API_URL = '/lessons';

export const getLessons = async () => {
    try {
        const response = await apiClient.get(API_URL);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const getLessonById = async (id) => {
    try {
        const response = await apiClient.get(`${API_URL}/${id}`);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const createLesson = async (lessonData) => {
    try {
        const response = await apiClient.post(API_URL, lessonData);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const updateLesson = async (id, lessonData) => {
    try {
        const response = await apiClient.put(`${API_URL}/${id}`, lessonData);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const deleteLesson = async (id) => {
    try {
        await apiClient.delete(`${API_URL}/${id}`);
    } catch (error) {
        throw error;
    }
};