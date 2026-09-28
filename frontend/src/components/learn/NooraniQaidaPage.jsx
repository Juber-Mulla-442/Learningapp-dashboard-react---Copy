import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import { getPublishedQaidaLessons, getQaidaSection, getQaidaSections } from '../../api/qaidaApi';
import './learning.css';

const NooraniQaidaPage = () => {
    const { sectionId } = useParams();
    const [section, setSection] = useState(null);
    const [lessons, setLessons] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        let active = true;
        setLoading(true);
        setError('');
        const request = sectionId
            ? Promise.all([getQaidaSection(sectionId), getPublishedQaidaLessons(sectionId)])
            : getQaidaSections().then((sections) => [null, sections]);
        request.then(([sectionData, lessonData]) => {
                if (active) {
                    setSection(sectionData);
                    setLessons(lessonData);
                }
            })
            .catch((requestError) => {
                if (active) setError(getApiErrorMessage(requestError));
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => { active = false; };
    }, [sectionId]);

    return (
        <main className="learn-page">
            <div className="learn-content">
                <Link className="learn-back" to={sectionId ? '/learn/noorani-qaida' : '/learn'}>
                    <span aria-hidden="true">←</span> {sectionId ? 'All sections' : 'Learn'}
                </Link>
                <header className="learn-heading section-list-heading">
                    <p className="learn-eyebrow">{section ? `NOORANI QAIDA · SECTION ${section.order}` : 'NOORANI QAIDA'}</p>
                    <h1>{section ? section.title : 'Sections'}</h1>
                    <p className="learn-intro">{section ? 'Choose a lesson to continue.' : 'Choose a section to open its learning space.'}</p>
                </header>

                {loading && <p className="learn-intro" role="status">Loading sections…</p>}
                {error && <p className="auth-error" role="alert">{error}</p>}
                {!loading && !error && section && (
                    <>
                        <p className="learn-intro">{section.description}</p>
                        {lessons.length ? (
                            <nav className="qaida-section-list" aria-label={`${section.title} lessons`}>
                                {lessons.map((lesson) => (
                                    <Link className="qaida-section-row" key={lesson.id}
                                        to={`/learn/noorani-qaida/${section.id}/lesson/${lesson.id}`}>
                                        <span className="qaida-section-number">{String(lesson.order).padStart(2, '0')}</span>
                                        <span className="qaida-section-copy">
                                            <strong>{lesson.title}</strong>
                                            <small>{lesson.description}</small>
                                        </span>
                                        <span className="learn-arrow" aria-hidden="true">→</span>
                                    </Link>
                                ))}
                            </nav>
                            ) : <p className="lesson-placeholder">No published lessons in this section yet.</p>}
                    </>
                )}
                {!loading && !error && !section && (
                    <nav className="qaida-section-list" aria-label="Noorani Qaida sections">
                        {lessons.map((item) => (
                            <Link className="qaida-section-row" key={item.id} to={`/learn/noorani-qaida/${item.id}`}>
                                <span className="qaida-section-number">{String(item.order).padStart(2, '0')}</span>
                                <span className="qaida-section-copy">
                                    <strong>{item.title}</strong>
                                    <small>{item.description}</small>
                                </span>
                                <span className="learn-arrow" aria-hidden="true">→</span>
                            </Link>
                        ))}
                    </nav>
                )}
            </div>
        </main>
    );
};

export default NooraniQaidaPage;