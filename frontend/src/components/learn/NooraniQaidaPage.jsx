import React, { useReducer } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import {
    getPublishedQaidaSectionLearningData,
    getQaidaSections,
    parseLetterData,
} from '../../api/qaidaApi';
import useSafeEffect from '../../hooks/useSafeEffect';
import './learning.css';


const initialState = {
    section: null,
    lessons: [],
    loading: true,
    error: '',
};

const getLessonContentBlocks = (content) => {
    if (!content) return [];

    try {
        const parsedContent = JSON.parse(content);
        if (parsedContent && typeof parsedContent === 'object' && !Array.isArray(parsedContent)) {
            return [parsedContent.introduction, parsedContent.instructions]
                .filter((value) => typeof value === 'string' && value.trim());
        }
    } catch {
        return [content];
    }

    return [];
};


/**
 * The state of this screen is one situation, not four separate values: the
 * request is running, it failed, or it succeeded with a section and its
 * lessons. Keeping them in a reducer means the screen cannot end up showing
 * an error next to a stale list of lessons, which is what four independent
 * `useState` calls allowed.
 */
const nooraniQaidaReducer = (state, action) => {
    switch (action.type) {
        case 'loading':
            return { section: null, lessons: [], loading: true, error: '' };
        case 'loaded':
            return { section: action.section, lessons: action.lessons, loading: false, error: '' };
        case 'failed':
            return { section: null, lessons: [], loading: false, error: action.error };
        default:
            return state;
    }
};

export { nooraniQaidaReducer, initialState as nooraniQaidaInitialState };

const NooraniQaidaPage = () => {
    const { sectionId } = useParams();
    const [state, dispatch] = useReducer(nooraniQaidaReducer, initialState);
    const { section, lessons, loading, error } = state;

    useSafeEffect((isActive) => {
        dispatch({ type: 'loading' });
        const request = sectionId
    ? getPublishedQaidaSectionLearningData(sectionId)
    : getQaidaSections().then((sections) => ({ section: null, lessons: sections }));

request.then(({ section: sectionData, lessons: lessonData }) => {
    if (isActive()) {
        dispatch({ type: 'loaded', section: sectionData, lessons: lessonData });
    }
})
    .catch((requestError) => {
        if (isActive()) dispatch({ type: 'failed', error: getApiErrorMessage(requestError) });
    });}, [sectionId]);

    return (
        <main className="learn-page" id="main-content" tabIndex={-1}>
            <div className="learn-content">
                <Link className="learn-back" to={sectionId ? '/learn/noorani-qaida' : '/learn'}>
                    <span aria-hidden="true">←</span> {sectionId ? 'All sections' : 'Learn'}
                </Link>
                <header className="learn-heading section-list-heading">
                    <p className="learn-eyebrow">{section ? `NOORANI QAIDA · SECTION ${section.order}` : 'NOORANI QAIDA'}</p>
                    <h1>{section ? section.title : 'Sections'}</h1>
                    <p className="learn-intro">
    {section ? 'Learning content and exercises for this section.' : 'Choose a section to open its learning space.'}
</p>
                </header>

                {loading && <p className="learn-intro" role="status">Loading sections…</p>}
                {error && <p className="auth-error" role="alert">{error}</p>}
                {!loading && !error && section && (
                    <>
                        <p className="learn-intro">{section.description}</p>
                        {lessons.length ? (
    lessons.map((lesson) => {
        const letters = parseLetterData(lesson);
        const contentBlocks = getLessonContentBlocks(lesson.content);

        return (
            <React.Fragment key={lesson.id}>
                <article className="lesson-learning-content">
                    {lesson.description && (
                        <p className="learn-intro">{lesson.description}</p>
                    )}

                    <section aria-label={`${lesson.title} learning content`}>
                        {contentBlocks.map((block, index) => (
                            <p className="lesson-instructions-text" key={index}>{block}</p>
                        ))}

                        {letters.length > 0 && (
                            <div className="alphabet-grid" role="grid" aria-label={`${lesson.title} letters`}>
                                {letters.map((letter, index) => (
                                    <div className="alphabet-cell" role="gridcell" key={`${lesson.id}-${index}`}>
                                        {letter.transliteration && (
                                            <div className="alphabet-cell-transliteration">
                                                {letter.transliteration}
                                            </div>
                                        )}
                                        <div className="alphabet-cell-letter" dir="rtl">
                                            {letter.letter}
                                        </div>
                                        {letter.name && (
                                            <div className="alphabet-cell-transliteration">
                                                {letter.name}
                                            </div>
                                        )}
                                    </div>
                                ))}
                            </div>
                        )}
                    </section>
                </article>

                <section className="lesson-exercises" aria-label={`${lesson.title} exercises`}>
                    <h3 className="lesson-section-title">Exercises</h3>
                    {lesson.exercises.length > 0 ? (
                        <div className="lesson-exercise-list">
                            {lesson.exercises.map((exercise) => (
                                <article className="lesson-exercise-item" key={exercise.id}>
                                    <h4 className="lesson-section-title">
                                        Exercise {exercise.exerciseOrder}: {exercise.title}
                                    </h4>
                                    <p className="lesson-instructions-text">{exercise.instruction}</p>
                                    {exercise.content && (
                                        <p className="lesson-instructions-text">{exercise.content}</p>
                                    )}
                                </article>
                            ))}
                        </div>
                    ) : (
                        <p className="lesson-instructions-text">
                            Exercises are not available for this lesson yet.
                        </p>
                    )}
                </section>
            </React.Fragment>
        );
    })
) : (
    <p className="lesson-placeholder">No published lessons in this section yet.</p>
)}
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