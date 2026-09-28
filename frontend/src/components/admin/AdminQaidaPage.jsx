import React, { useEffect, useState } from 'react';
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
import './adminQaida.css';

const emptySection = { title: '', description: '', order: '' };
const emptyLesson = { title: '', description: '', content: '', order: '', published: false };

const AdminQaidaPage = () => {
    const [sections, setSections] = useState([]);
    const [selectedSectionId, setSelectedSectionId] = useState('');
    const [lessons, setLessons] = useState([]);
    const [sectionForm, setSectionForm] = useState(emptySection);
    const [lessonForm, setLessonForm] = useState(emptyLesson);
    const [editingSectionId, setEditingSectionId] = useState(null);
    const [editingLessonId, setEditingLessonId] = useState(null);
    const [error, setError] = useState('');
    const [notice, setNotice] = useState('');

    const refreshSections = async (preferredId) => {
        const data = await getQaidaSections();
        setSections(data);
        setSelectedSectionId((currentId) => {
            const nextId = preferredId || currentId;
            return data.some((item) => String(item.id) === String(nextId))
                ? String(nextId)
                : data.length ? String(data[0].id) : '';
        });
        return data;
    };

    useEffect(() => {
        refreshSections().catch((requestError) => setError(getApiErrorMessage(requestError)));
    }, []);

    useEffect(() => {
        if (!selectedSectionId) {
            setLessons([]);
            return undefined;
        }
        let active = true;
        getAdminQaidaLessons(selectedSectionId)
            .then((data) => { if (active) setLessons(data); })
            .catch((requestError) => { if (active) setError(getApiErrorMessage(requestError)); });
        return () => { active = false; };
    }, [selectedSectionId]);

    const handleSectionChange = (event) => {
        setSectionForm((form) => ({ ...form, [event.target.name]: event.target.value }));
    };

    const handleLessonChange = (event) => {
        const { name, value, checked, type } = event.target;
        setLessonForm((form) => ({ ...form, [name]: type === 'checkbox' ? checked : value }));
    };

    const saveSection = async (event) => {
        event.preventDefault();
        setError('');
        setNotice('');
        const request = { ...sectionForm, order: Number(sectionForm.order) };
        try {
            const saved = editingSectionId
                ? await updateQaidaSection(editingSectionId, request)
                : await createQaidaSection(request);
            await refreshSections(saved.id);
            setSectionForm(emptySection);
            setEditingSectionId(null);
            setNotice('Section saved.');
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        }
    };

    const editSection = (section) => {
        setEditingSectionId(section.id);
        setSectionForm({ title: section.title, description: section.description, order: section.order });
        setError('');
        setNotice('');
    };

    const removeSection = async (section) => {
        if (!window.confirm(`Delete "${section.title}" and its lessons?`)) return;
        setError('');
        setNotice('');
        try {
            await deleteQaidaSection(section.id);
            await refreshSections();
            setNotice('Section deleted.');
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        }
    };

    const saveLesson = async (event) => {
        event.preventDefault();
        setError('');
        setNotice('');
        const request = { ...lessonForm, sectionId: Number(selectedSectionId), order: Number(lessonForm.order) };
        try {
            if (editingLessonId) await updateQaidaLesson(editingLessonId, request);
            else await createQaidaLesson(request);
            setLessonForm(emptyLesson);
            setEditingLessonId(null);
            setLessons(await getAdminQaidaLessons(selectedSectionId));
            setNotice('Lesson saved.');
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        }
    };

    const editLesson = (lesson) => {
        setEditingLessonId(lesson.id);
        setLessonForm({
            title: lesson.title,
            description: lesson.description,
            content: lesson.content || '',
            order: lesson.order,
            published: lesson.published,
        });
        setError('');
        setNotice('');
    };

    const removeLesson = async (lesson) => {
        if (!window.confirm(`Delete "${lesson.title}"?`)) return;
        setError('');
        setNotice('');
        try {
            await deleteQaidaLesson(lesson.id);
            setLessons(await getAdminQaidaLessons(selectedSectionId));
            setNotice('Lesson deleted.');
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        }
    };

    return (
        <main className="learn-page admin-qaida-page">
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
                                <button className="admin-section-select" type="button" onClick={() => setSelectedSectionId(String(section.id))}>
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
                            {editingSectionId && <button type="button" onClick={() => { setEditingSectionId(null); setSectionForm(emptySection); }}>Cancel</button>}
                        </div>
                    </form>
                </section>

                <section className="admin-qaida-panel">
                    <h2>Lessons</h2>
                    <label className="admin-section-picker">Section
                        <select value={selectedSectionId} onChange={(event) => setSelectedSectionId(event.target.value)}>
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
                        <label>Content<textarea value={lessonForm.content} name="content" onChange={handleLessonChange} /></label>
                        <label>Order<input required type="number" min="1" value={lessonForm.order} name="order" onChange={handleLessonChange} /></label>
                        <label className="admin-published-toggle"><input type="checkbox" checked={lessonForm.published} name="published" onChange={handleLessonChange} /> Published</label>
                        <div className="admin-form-actions">
                            <button className="public-button public-button-primary" type="submit">{editingLessonId ? 'Save lesson' : 'Add lesson'}</button>
                            {editingLessonId && <button type="button" onClick={() => { setEditingLessonId(null); setLessonForm(emptyLesson); }}>Cancel</button>}
                        </div>
                    </form>}
                </section>
            </div>
        </main>
    );
};

export default AdminQaidaPage;