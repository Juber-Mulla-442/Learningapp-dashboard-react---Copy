import apiClient from './apiClient';

const API_URL = '/courses';

export const getCourses = async () => {
    try {
        const response = await apiClient.get(API_URL);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const getCourseById = async (courseId) => {
    try {
        const response = await apiClient.get(`${API_URL}/${courseId}`);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const createCourse = async (courseData) => {
    try {
        const response = await apiClient.post(API_URL, courseData);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const updateCourse = async (courseId, courseData) => {
    try {
        const response = await apiClient.put(`${API_URL}/${courseId}`, courseData);
        return response.data;
    } catch (error) {
        throw error;
    }
};

export const deleteCourse = async (courseId) => {
    try {
        await apiClient.delete(`${API_URL}/${courseId}`);
    } catch (error) {
        throw error;
    }
};