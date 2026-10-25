import React, { useEffect, useReducer } from 'react';
import { getApiErrorMessage } from '../../api/apiClient';
import {
    createQaidaLesson,
    createQaidaSection,
    deleteQaidaLesson,
    deleteQaidaSection,
    getAdminQaidaLessons,
    getQaidaSections,
    updateQaidaLesson,
    updateQaidaSection,
} from '../../api/qaidaApi';
import useSafeEffect from '../../hooks/useSafeEffect';
import './adminQaida.css';

const emptySection = { title: '', description: '', order: '' };
const emptyLesson = { title: '', description: '', content: '', letters: '', order: '', published: false };

const initialState = {
    sections: [],
    selectedSectionId: '',
    lessons: [],
    sectionForm: emptySection,
    lessonForm: emptyLesson,
    editingSectionId: null,
    editingLessonId: null,
    error: '',
    notice: '',
};

/**
 * This screen has two forms and two lists, and the state of one always depends
 * on the state of another: which section is selected decides which lessons are
 * shown, and whether a section is being edited decides what the section form
 * holds. Nine separate `useState` calls allowed those to drift apart, so the
 * whole screen is now one reducer and every change goes through an action.
 */

const formatLettersForForm = (letters) => {
    if (!letters) return '';

    try {
        const parsed = JSON.parse(letters);
        if (Array.isArray(parsed)) {
            return parsed.map((item) => item.letter).filter(Boolean).join(' ');
        }
    } catch {
        // Keep unparsed saved text visible so it can be corrected in the form.
    }

    return letters;
};
const adminQaidaReducer = (state, action) => {
    switch (action.type) {
        case 'sectionsLoaded': {
            const { sections, preferredId } = action;
            const nextId = preferredId || state.selectedSectionId;
            const selectedSectionId = sections.some((item) => String(item.id) === String(nextId))
                ? String(nextId)
                : sections.length ? String(sections[0].id) : '';
            return { ...state, sections, selectedSectionId };
        }
        case 'lessonsLoaded':
            return { ...state, lessons: action.lessons };
        case 'sectionSelected':
            return { ...state, selectedSectionId: action.selectedSectionId };
        case 'sectionFormChanged':
            return { ...state, sectionForm: { ...state.sectionForm, [action.name]: action.value } };
        case 'lessonFormChanged':
            return { ...state, lessonForm: { ...state.lessonForm, [action.name]: action.value } };
        case 'sectionEditing':
            return {
                ...state,
                editingSectionId: action.section ? action.section.id : null,
                sectionForm: action.section
                    ? { title: action.section.title, description: action.section.description, order: action.section.order }
                    : emptySection,
                error: '',
                notice: '',
            };
        case 'lessonEditing':
            return {
                ...state,
                editingLessonId: action.lesson ? action.lesson.id : null,
                lessonForm: action.lesson
                    ? {
                        title: action.lesson.title,
                        description: action.lesson.description,
                        content: action.lesson.content || '',
                        letters: formatLettersForForm(action.lesson.letters),
                        order: action.lesson.order,
                        published: action.lesson.published,
                    }
                    : emptyLesson,
                error: '',
                notice: '',
            };
        case 'sectionFormReset':
            return { ...state, editingSectionId: null, sectionForm: emptySection };
        case 'lessonFormReset':
            return { ...state, editingLessonId: null, lessonForm: emptyLesson };
        case 'message':
            return { ...state, error: action.error || '', notice: action.notice || '' };
        default:
            return state;
    }
};

export { adminQaidaReducer, initialState as adminQaidaInitialState };

const AdminQaidaPage = () => {
    const [state, dispatch] = useReducer(adminQaidaReducer, initialState);
    const {
        sections,
        selectedSectionId,
        lessons,
        sectionForm,
        lessonForm,
        editingSectionId,
        editingLessonId,
        error,
        notice,
    } = state;

    const refreshSections = async (preferredId) => {
        const data = await getQaidaSections();
        dispatch({ type: 'sectionsLoaded', sections: data, preferredId });
        return data;
    };

    useEffect(() => {
        refreshSections().catch((requestError) =>
            dispatch({ type: 'message', error: getApiErrorMessage(requestError) })
        );
    }, []);

    useSafeEffect((isActive) => {
        if (!selectedSectionId) {
            dispatch({ type: 'lessonsLoaded', lessons: [] });
            return undefined;
        }
        getAdminQaidaLessons(selectedSectionId)
            .then((data) => { if (isActive()) dispatch({ type: 'lessonsLoaded', lessons: data }); })
            .catch((requestError) => {
                if (isActive()) dispatch({ type: 'message', error: getApiErrorMessage(requestError) });
            });
        return undefined;
    }, [selectedSectionId]);

    const handleSectionChange = (event) => {
        dispatch({ type: 'sectionFormChanged', name: event.target.name, value: event.target.value });
    };

    const handleLessonChange = (event) => {
        const { name, value, checked, type } = event.target;
        dispatch({ type: 'lessonFormChanged', name, value: type === 'checkbox' ? checked : value });
    };

    const saveSection = async (event) => {
        event.preventDefault();
        dispatch({ type: 'message' });
        const request = { ...sectionForm, order: Number(sectionForm.order) };;
        try {
            const saved = editingSectionId
                ? await updateQaidaSection(editingSectionId, request)
                : await createQaidaSection(request);
            await refreshSections(saved.id);
            dispatch({ type: 'sectionFormReset' });
            dispatch({ type: 'message', notice: 'Section saved.' });
        } catch (requestError) {
            dispatch({ type: 'message', error: getApiErrorMessage(requestError) });
        }
    };

    const editSection = (section) => {
        dispatch({ type: 'sectionEditing', section });
    };

    const removeSection = async (section) => {
        if (!window.confirm(`Delete "${section.title}" and its lessons?`)) return;
        dispatch({ type: 'message' });
        try {
            await deleteQaidaSection(section.id);
            await refreshSections();
            dispatch({ type: 'message', notice: 'Section deleted.' });
        } catch (requestError) {
            dispatch({ type: 'message', error: getApiErrorMessage(requestError) });
        }
    };

    const saveLesson = async (event) => {
        event.preventDefault();
        dispatch({ type: 'message' });
        const request = {
    ...lessonForm,
    content: lessonForm.description,
    letters: JSON.stringify(
        lessonForm.letters.trim().split(/\s+/).filter(Boolean).map((letter) => ({ letter }))
    ),
    sectionId: Number(selectedSectionId),
    order: Number(lessonForm.order),
};
        try {
            if (editingLessonId) await updateQaidaLesson(editingLessonId, request);
            else await createQaidaLesson(request);
            dispatch({ type: 'lessonFormReset' });
            dispatch({ type: 'lessonsLoaded', lessons: await getAdminQaidaLessons(selectedSectionId) });
            dispatch({ type: 'message', notice: 'Lesson saved.' });
        } catch (requestError) {
            dispatch({ type: 'message', error: getApiErrorMessage(requestError) });
        }
    };

    const editLesson = (lesson) => {
        dispatch({ type: 'lessonEditing', lesson });
    };

    const removeLesson = async (lesson) => {
        if (!window.confirm(`Delete "${lesson.title}"?`)) return;
        dispatch({ type: 'message' });
        try {
            await deleteQaidaLesson(lesson.id);
            dispatch({ type: 'lessonsLoaded', lessons: await getAdminQaidaLessons(selectedSectionId) });
            dispatch({ type: 'message', notice: 'Lesson deleted.' });
        } catch (requestError) {
            dispatch({ type: 'message', error: getApiErrorMessage(requestError) });
        }
    };

    return (
        <main className="learn-page admin-qaida-page" id="main-content" tabIndex={-1}>
            <div className="learn-content">
                <header className="learn-heading">
                    <p className="learn-eyebrow">CONTENT MANAGEMENT</p>
                    <h1>Noorani Qaida</h1>
                    <p className="learn-intro">Manage section order and lesson publication.</p>
                </header>
                {error && <p className="auth-error" role="alert">{error}</p>}
                {notice && <p className="admin-notice" role="status">{notice}</p>}

                <section className="admin-qaida-panel">
                    <h2>Sections</h2>
                    <div className="admin-section-list">
                        {sections.map((section) => (
                            <div className={`admin-section-row${String(section.id) === selectedSectionId ? ' selected' : ''}`} key={section.id}>
                                <button className="admin-section-select" type="button" onClick={() => dispatch({ type: 'sectionSelected', selectedSectionId: String(section.id) })}>
                                    <span className="qaida-section-number">{String(section.order).padStart(2, '0')}</span>
                                    <span className="qaida-section-copy"><strong>{section.title}</strong><small>{section.description}</small></span>
                                </button>
                                <div className="admin-actions">
                                    <button type="button" onClick={() => editSection(section)}>Edit</button>
                                    <button type="button" onClick={() => removeSection(section)}>Delete</button>
                                </div>
                            </div>
                        ))}
                    </div>
                    <form className="admin-content-form" onSubmit={saveSection}>
                        <h3>{editingSectionId ? 'Edit section' : 'Add section'}</h3>
                        <label>Title<input required maxLength="255" value={sectionForm.title} name="title" onChange={handleSectionChange} /></label>
                        <label>Description<textarea required maxLength="1000" value={sectionForm.description} name="description" onChange={handleSectionChange} /></label>
                        <label>Order<input required type="number" min="1" value={sectionForm.order} name="order" onChange={handleSectionChange} /></label>
                        <div className="admin-form-actions">
                            <button className="public-button public-button-primary" type="submit">{editingSectionId ? 'Save section' : 'Add section'}</button>
                            {editingSectionId && <button type="button" onClick={() => dispatch({ type: 'sectionFormReset' })}>Cancel</button>}
                        </div>
                    </form>
                </section>

                <section className="admin-qaida-panel">
                    <h2>Lessons</h2>
                    <label className="admin-section-picker">Section
                        <select value={selectedSectionId} onChange={(event) => dispatch({ type: 'sectionSelected', selectedSectionId: event.target.value })}>
                            {sections.map((section) => <option value={section.id} key={section.id}>{section.order}. {section.title}</option>)}
                        </select>
                    </label>
                    <div className="admin-section-list">
                        {lessons.map((lesson) => (
                            <div className="admin-section-row" key={lesson.id}>
                                <div className="qaida-section-copy">
                                    <strong>{lesson.order}. {lesson.title}</strong>
                                    <small>{lesson.description} · {lesson.published ? 'Published' : 'Draft'}</small>
                                </div>
                                <div className="admin-actions">
                                    <button type="button" onClick={() => editLesson(lesson)}>Edit</button>
                                    <button type="button" onClick={() => removeLesson(lesson)}>Delete</button>
                                </div>
                            </div>
                        ))}
                    </div>
                    {selectedSectionId && <form className="admin-content-form" onSubmit={saveLesson}>
                        <h3>{editingLessonId ? 'Edit lesson' : 'Add lesson'}</h3>
                        <label>Title<input required maxLength="255" value={lessonForm.title} name="title" onChange={handleLessonChange} /></label>
                        <label>Description<textarea required maxLength="1000" value={lessonForm.description} name="description" onChange={handleLessonChange} /></label>
                        <label>Letters<textarea value={lessonForm.letters} name="letters" onChange={handleLessonChange} placeholder="Enter letters separated by spaces, e.g. لا با را لب كت كا" /></label>
                        <label>Order<input required type="number" min="1" value={lessonForm.order} name="order" onChange={handleLessonChange} /></label>
                        <label className="admin-published-toggle"><input type="checkbox" checked={lessonForm.published} name="published" onChange={handleLessonChange} /> Published</label>
                        <div className="admin-form-actions">
                            <button className="public-button public-button-primary" type="submit">{editingLessonId ? 'Save lesson' : 'Add lesson'}</button>
                            {editingLessonId && <button type="button" onClick={() => dispatch({ type: 'lessonFormReset' })}>Cancel</button>}
                        </div>
                    </form>}
                </section>
            </div>
        </main>
    );
};

export default AdminQaidaPage;
