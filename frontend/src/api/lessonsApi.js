import apiClient from './apiClient';

const API_URL = '/lessons';

export const getLessons = async () => {
    const response = await apiClient.get(API_URL);
    return response.data;
};

export const getLessonsByCourseId = async (courseId) => {
    const response = await apiClient.get(`${API_URL}/by-course/${courseId}`);
    return response.data;
};

export const getLessonById = async (id) => {
    const response = await apiClient.get(`${API_URL}/${id}`);
    return response.data;
};

export const createLesson = async (lessonData) => {
    const response = await apiClient.post(API_URL, lessonData);
    return response.data;
};

export const updateLesson = async (id, lessonData) => {
    const response = await apiClient.put(`${API_URL}/${id}`, lessonData);
    return response.data;
};

export const deleteLesson = async (id) => {
    await apiClient.delete(`${API_URL}/${id}`);
};
