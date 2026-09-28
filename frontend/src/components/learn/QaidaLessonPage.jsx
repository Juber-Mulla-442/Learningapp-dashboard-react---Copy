import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import { getPublishedQaidaLesson } from '../../api/qaidaApi';
import './learning.css';

const QaidaLessonPage = () => {
    const { sectionId, lessonId } = useParams();
    const [lesson, setLesson] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        let active = true;
        setLoading(true);
        setError('');
        getPublishedQaidaLesson(lessonId)
            .then((data) => {
                if (active) setLesson(data);
            })
            .catch((requestError) => {
                if (active) setError(getApiErrorMessage(requestError));
            })
            .finally(() => {
                if (active) setLoading(false);
            });
        return () => { active = false; };
    }, [lessonId]);

    return (
        <main className="learn-page">
            <div className="learn-content">
                <Link className="learn-back" to={`/learn/noorani-qaida/${sectionId}`}>
                    <span aria-hidden="true">←</span> Back to lessons
                </Link>
                {loading && <p className="learn-intro" role="status">Loading lesson…</p>}
                {error && <p className="auth-error" role="alert">{error}</p>}
                {!loading && !error && lesson && (
                    <>
                        <header className="learn-heading section-detail-heading">
                            <p className="learn-eyebrow">NOORANI QAIDA · LESSON {lesson.order}</p>
                            <h1>{lesson.title}</h1>
                            <p className="learn-intro">{lesson.description}</p>
                        </header>
                        <section className="lesson-placeholder qaida-lesson-content" aria-label="Lesson content">
                            {lesson.content || 'Lesson content has not been added yet.'}
                        </section>
                    </>
                )}
            </div>
        </main>
    );
};

export default QaidaLessonPage;