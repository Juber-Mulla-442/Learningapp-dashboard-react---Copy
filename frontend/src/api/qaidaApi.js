import apiClient from './apiClient';

export const getQaidaSections = async () => {
    const response = await apiClient.get('/qaida/sections');
    return response.data;
};

export const getQaidaSection = async (sectionId) => {
    const response = await apiClient.get(`/qaida/sections/${sectionId}`);
    return response.data;
};

export const getPublishedQaidaLessons = async (sectionId) => {
    const response = await apiClient.get(`/qaida/sections/${sectionId}/lessons`);
    return response.data;
};

export const getPublishedQaidaLesson = async (lessonId) => {
    const response = await apiClient.get(`/qaida/lessons/${lessonId}`);
    return response.data;
};

export const getAdminQaidaLessons = async (sectionId) => {
    const response = await apiClient.get('/admin/qaida/lessons', { params: { sectionId } });
    return response.data;
};

export const createQaidaSection = async (section) => {
    const response = await apiClient.post('/admin/qaida/sections', section);
    return response.data;
};

export const updateQaidaSection = async (sectionId, section) => {
    const response = await apiClient.put(`/admin/qaida/sections/${sectionId}`, section);
    return response.data;
};

export const deleteQaidaSection = async (sectionId) => {
    await apiClient.delete(`/admin/qaida/sections/${sectionId}`);
};

export const createQaidaLesson = async (lesson) => {
    const response = await apiClient.post('/admin/qaida/lessons', lesson);
    return response.data;
};

export const updateQaidaLesson = async (lessonId, lesson) => {
    const response = await apiClient.put(`/admin/qaida/lessons/${lessonId}`, lesson);
    return response.data;
};

export const deleteQaidaLesson = async (lessonId) => {
    await apiClient.delete(`/admin/qaida/lessons/${lessonId}`);
};

