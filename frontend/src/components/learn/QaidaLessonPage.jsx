import React, { useReducer, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import {
    getLessonExercises,
    getPublishedQaidaLesson,
    parseLetterData,
} from '../../api/qaidaApi';
import useSafeEffect from '../../hooks/useSafeEffect';
import './learning.css';

const initialState = {
    lesson: null,
    letters: [],
    loading: true,
    error: '',
};

/**
 * As on the section list, the three values describe one situation: the request
 * is running, it failed, or it succeeded with a lesson and its letter data. The
 * reducer keeps them consistent with each other so the screen cannot end up showing
 * an error next to a stale set of letters.
 */
const qaidaLessonReducer = (state, action) => {
    switch (action.type) {
        case 'loading':
            return { ...initialState, loading: true };
        case 'loaded':
            return {
                lesson: action.lesson,
                letters: parseLetterData(action.lesson),
                loading: false,
                error: '',
            };
        case 'failed':
            return {
                ...state,
                lesson: null,
                letters: [],
                loading: false,
                error: action.error,
            };
        default:
            return state;
    }
};

export { qaidaLessonReducer, initialState as qaidaLessonInitialState };

const getLessonInstructions = (content) => {
    if (!content) {
        return 'Practice each letter slowly. Identify the letter and its dot position, then read from right to left. Repeat each letter several times until you feel comfortable.';
    }

    try {
        const parsedContent = JSON.parse(content);
        return [parsedContent.introduction, parsedContent.instructions].filter(Boolean).join('\n\n') || content;
    } catch {
        return content;
    }
};

const QaidaLessonPage = () => {
    const { sectionId, lessonId } = useParams();
    const [state, dispatch] = useReducer(qaidaLessonReducer, initialState);
    const { lesson, letters, loading, error } = state;
    const [selectedLetterIndex, setSelectedLetterIndex] = useState(-1);
    const [exercises, setExercises] = useState([]);
    const [exercisesLoading, setExercisesLoading] = useState(true);
    const [exercisesError, setExercisesError] = useState('');

    // Reset selected letter index whenever the lesson loads
    React.useEffect(() => {
        setSelectedLetterIndex(-1);
    }, [lesson && lesson.id]);

    useSafeEffect((isActive) => {
        dispatch({ type: 'loading' });
        getPublishedQaidaLesson(lessonId)
            .then((data) => {
                if (isActive()) {
                    dispatch({ type: 'loaded', lesson: data });
                }
            })
            .catch((requestError) => {
                if (isActive()) {
                    dispatch({ type: 'failed', error: getApiErrorMessage(requestError) });
                }
            });
    }, [lessonId]);

    useSafeEffect((isActive) => {
    setExercises([]);
    setExercisesLoading(true);
    setExercisesError('');

    getLessonExercises(lessonId)
        .then((data) => {
            if (isActive()) {
                setExercises(data);
                setExercisesLoading(false);
            }
        })
        .catch((requestError) => {
            if (isActive()) {
                setExercisesError(getApiErrorMessage(requestError));
                setExercisesLoading(false);
            }
        });
}, [lessonId]);

    const handleLetterClick = (index) => {
        setSelectedLetterIndex(index);
    };

    const LETTERS_PER_ROW = 5;

    const bismillahText = "بسم الله الرحمن الرحيم";

    return (
        <main className="learn-page" id="main-content" tabIndex={-1}>
            <div className="learn-content">
                <Link className="learn-back" to={`/learn/noorani-qaida/${sectionId}`}>
                    <span aria-hidden="true">←</span> Back to lessons
                </Link>

                {loading && (
                    <>
                        <p className="learn-intro" role="status">Loading lesson…</p>
                        {bismillahText && <div className="lesson-bismillah">{bismillahText}</div>}
                    </>
                )}

                {error && (
                    <>
                        <p className="auth-error" role="alert">{error}</p>
                        <div className="lesson-bismillah" dir="rtl">{bismillahText}</div>
                    </>
                )}

                {!loading && !error && (
                    <>
                        <header className="learn-heading lesson-header">
                            <p className="learn-eyebrow">{sectionId ? `NOORANI QAIDA · SECTION ${sectionId}` : 'NOORANI QAIDA'}</p>
                            <h1>{lesson?.order ? `LESSON ${String(lesson.order).padStart(2, '0')}` : ''} · {lesson?.title || 'Lesson'}</h1>
                            {lesson?.description && <p className="learn-intro">{lesson.description}</p>}
                        </header>

                        <section className="lesson-learning-content" aria-label="Lesson learning content">
                            <section className="lesson-bismillah-section" aria-label="Bismillah">
                                <div className="lesson-bismillah">{bismillahText}</div>
                            </section>

                            <section className="lesson-instructions" aria-label="Instructions">
                                <h3 className="lesson-section-title">Instructions</h3>
                                <p className="lesson-instructions-text">
                                    {getLessonInstructions(lesson?.content)}
                                </p>
                            </section>

                            <section className="lesson-alphabet-section" aria-label="Arabic alphabet grid">
                                <h3 className="lesson-section-title">Explore the letters</h3>

                                {letters.length > 0 && (
                                    <div className="alphabet-grid" role="grid" aria-label="Arabic alphabet">
                                        {letters.map((letter, index) => {
                                            const isSelected = selectedLetterIndex === index;
                                            const isInCurrentRow = Math.floor(index / LETTERS_PER_ROW)
                                                === Math.floor(selectedLetterIndex / LETTERS_PER_ROW)
                                                && selectedLetterIndex >= 0;

                                            return (
                                                <div
                                                    key={index}
                                                    className={`alphabet-cell${isSelected ? ' alphabet-cell-selected' : ''}${isInCurrentRow && selectedLetterIndex >= 0 ? ' alphabet-cell-current-row' : ''}`}
                                                    role="gridcell"
                                                    tabIndex={isInCurrentRow && selectedLetterIndex >= 0 ? 0 : -1}
                                                    onClick={() => handleLetterClick(index)}
                                                >
                                                    {letter.transliteration ? (
                                                        <div className="alphabet-cell-transliteration">{letter.transliteration}</div>
                                                    ) : null}
                                                    <div className="alphabet-cell-letter" dir="rtl">{letter.letter}</div>
                                                </div>
                                            );
                                        })}
                                    </div>
                                )}

                                {selectedLetterIndex >= 0 && letters[selectedLetterIndex] && (
                                    <div className="lesson-selected-letter" role="status" aria-live="polite">
                                        <h4 className="lesson-selected-letter-label">Selected letter</h4>
                                        <div className="lesson-selected-letter-text">
                                            <span className="lesson-selected-letter-cell" dir="rtl">
                                                {letters[selectedLetterIndex].letter}
                                            </span>
                                            {letters[selectedLetterIndex].transliteration && (
                                                <span className="lesson-selected-letter-transliteration">
                                                    {letters[selectedLetterIndex].transliteration}
                                                </span>
                                            )}
                                            {letters[selectedLetterIndex].name && (
                                                <span className="lesson-selected-letter-name">
                                                    {letters[selectedLetterIndex].name}
                                                </span>
                                            )}
                                        </div>
                                        <p className="lesson-selected-letter-hint">
                                            Click another letter, or press back to continue.
                                        </p>
                                    </div>
                                )}
                            </section>
                        </section>

                        <section className="lesson-exercises" aria-labelledby="lesson-exercises-title">
                            <h2 className="lesson-section-title" id="lesson-exercises-title">Exercises</h2>

                            {exercisesLoading && (
                                <p className="learn-intro" role="status">Loading exercises…</p>
                            )}

                            {exercisesError && (
                                <p className="auth-error" role="alert">{exercisesError}</p>
                            )}

                            {!exercisesLoading && !exercisesError && exercises.length === 0 && (
                                <p className="lesson-instructions-text">
                                    Exercises are not available for this lesson yet.
                                </p>
                            )}

                            {!exercisesLoading && !exercisesError && exercises.length > 0 && (
                                <div className="lesson-exercise-list">
                                    {exercises.map((exercise) => (
                                        <article key={exercise.id} className="lesson-exercise-item">
                                            <h3 className="lesson-section-title">
                                                Exercise {exercise.exerciseOrder}: {exercise.title}
                                            </h3>
                                            <p className="lesson-instructions-text">{exercise.instruction}</p>
                                            {exercise.content && (
                                                <p className="lesson-instructions-text">{exercise.content}</p>
                                            )}
                                        </article>
                                    ))}
                                </div>
                            )}
                        </section>
                    </>
                )}
            </div>
        </main>
    );
};

export default QaidaLessonPage;
