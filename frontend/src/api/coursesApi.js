import apiClient from './apiClient';

const API_URL = '/courses';

export const getCourses = async (options = {}) => {
    // `options.include` may carry 'lessons' to receive the full lesson objects
    // alongside the lesson identifiers.
    const response = await apiClient.get(API_URL, {
        params: options.include ? { include: options.include } : undefined
    });
    return response.data;
};

export const getCourseById = async (courseId, options = {}) => {
    const response = await apiClient.get(`${API_URL}/${courseId}`, {
        params: options.include ? { include: options.include } : undefined
    });
    return response.data;
};

export const createCourse = async (courseData) => {
    const response = await apiClient.post(API_URL, courseData);
    return response.data;
};

export const updateCourse = async (courseId, courseData) => {
    const response = await apiClient.put(`${API_URL}/${courseId}`, courseData);
    return response.data;
};

export const deleteCourse = async (courseId) => {
    await apiClient.delete(`${API_URL}/${courseId}`);
};
