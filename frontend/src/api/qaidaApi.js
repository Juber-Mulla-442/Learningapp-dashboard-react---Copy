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

export const getLessonExercises = async (lessonId) => {
    const response = await apiClient.get(`/qaida/lessons/${lessonId}/exercises`);
    return response.data;
};

export const getPublishedQaidaSectionLearningData = async (sectionId) => {
    const [section, lessons] = await Promise.all([
        getQaidaSection(sectionId),
        getPublishedQaidaLessons(sectionId),
    ]);

    const lessonsWithExercises = await Promise.all(
        lessons.map(async (lesson) => ({
            ...lesson,
            exercises: await getLessonExercises(lesson.id),
        }))
    );

    return {
        section,
        lessons: lessonsWithExercises,
    };
};

export const getExercise = async (exerciseId) => {
    const response = await apiClient.get(`/qaida/exercises/${exerciseId}`);
    return response.data;
};

export const getAdminLessonExercises = async (lessonId) => {
    const response = await apiClient.get(
        `/admin/qaida/lessons/${lessonId}/exercises`
    );
    return response.data;
};

export const createExercise = async (lessonId, exercise) => {
    const response = await apiClient.post(
        `/admin/qaida/lessons/${lessonId}/exercises`,
        exercise
    );
    return response.data;
};

export const updateExercise = async (exerciseId, exercise) => {
    const response = await apiClient.put(
        `/admin/qaida/exercises/${exerciseId}`,
        exercise
    );
    return response.data;
};

export const deleteExercise = async (exerciseId) => {
    await apiClient.delete(`/admin/qaida/exercises/${exerciseId}`);
};

export const getPublishedQaidaLesson = async (lessonId) => {
    const response = await apiClient.get(`/qaida/lessons/${lessonId}`);
    // The backend returns letters as an array within the content JSON, or as a top-level field
    // Either way we want to preserve the raw data for component-level parsing
    return response.data;
};

// Parse the letters data from a lesson API response.
// The backend returns either:
//   - letters array as part of the content JSON in the `content` field
//   - letters array as a separate `letters` field on the lesson object
export const parseLetterData = (response) => {
    if (!response) return [];

    if (Array.isArray(response.letters)) return response.letters;

    if (typeof response.letters === 'string') {
        try {
            const parsedLetters = JSON.parse(response.letters);
            if (Array.isArray(parsedLetters)) return parsedLetters;
        } catch {
            // Fall through to content parsing for older lesson responses.
        }
    }

    if (typeof response.content === 'string') {
        try {
            const parsedContent = JSON.parse(response.content);
            if (Array.isArray(parsedContent.letters)) return parsedContent.letters;
            if (Array.isArray(parsedContent)) return parsedContent;
        } catch {
            // Plain-text lesson content does not contain alphabet data.
        }
    }

    return [];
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
