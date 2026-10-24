import apiClient from './apiClient';

const API_URL = '/progress';

export const getProgress = async (userId) => {
    const response = await apiClient.get(`${API_URL}/${userId}`);
    return response.data;
};

// Progress of a user within a single course, derived from the lessons of that course.
export const getProgressByCourse = async (userId, courseId) => {
    const response = await apiClient.get(`${API_URL}/${userId}/course/${courseId}`);
    return response.data;
};

export const updateProgress = async (progressId, progressData) => {
    const response = await apiClient.put(`${API_URL}/${progressId}`, progressData);
    return response.data;
};

export const deleteProgress = async (progressId) => {
    await apiClient.delete(`${API_URL}/${progressId}`);
};

export const createProgress = async (progressData) => {
    const response = await apiClient.post(API_URL, progressData);
    return response.data;
};
