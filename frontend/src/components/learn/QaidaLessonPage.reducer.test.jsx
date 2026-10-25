import { qaidaLessonReducer, qaidaLessonInitialState } from './QaidaLessonPage';
import { parseLetterData } from '../../api/qaidaApi';

/**
 * As on the section list, the three values describe one situation: the
 * request is running, it failed, or it succeeded with a lesson. The reducer
 * keeps them consistent with each other.
 */
describe('qaidaLessonReducer', () => {
    const letterData = [{ letter: 'ا', name: 'Alif', transliteration: 'A' }];
    const lesson = {
        id: 11,
        order: 2,
        title: 'Lesson 2',
        description: 'Second',
        content: 'Body',
        letters: JSON.stringify(letterData),
    };

    it('starts with the request running', () => {
        expect(qaidaLessonInitialState).toEqual({ lesson: null, letters: [], loading: true, error: '' });
    });

    describe('parseLetterData', () => {
        it('reads lesson letters from the dedicated letters field', () => {
            const letters = [{ letter: 'لا' }, { letter: 'با' }];

            expect(parseLetterData({ letters: JSON.stringify(letters) })).toEqual(letters);
        });

        it('does not use legacy content as a letters fallback', () => {
            expect(parseLetterData({
                content: JSON.stringify({ letters: [{ letter: 'لا' }] }),
            })).toEqual([]);
        });
    });

    it('holds the lesson once the request has succeeded', () => {
        const state = qaidaLessonReducer(qaidaLessonInitialState, { type: 'loaded', lesson });

        expect(state).toEqual({ lesson, letters: letterData, loading: false, error: '' });
    });

    it('clears the lesson when the request fails', () => {
        const loaded = qaidaLessonReducer(qaidaLessonInitialState, { type: 'loaded', lesson });

        const failed = qaidaLessonReducer(loaded, { type: 'failed', error: 'Not found' });

        expect(failed).toEqual({ lesson: null, letters: [], loading: false, error: 'Not found' });
    });

    it('clears a previous error when the request is retried', () => {
        const failed = qaidaLessonReducer(qaidaLessonInitialState, {
            type: 'failed',
            error: 'Not found',
        });

        const retrying = qaidaLessonReducer(failed, { type: 'loading' });

        expect(retrying).toEqual({ lesson: null, letters: [], loading: true, error: '' });
    });

    it('ignores an action it does not know', () => {
        const state = qaidaLessonReducer(qaidaLessonInitialState, { type: 'something-else' });

        expect(state).toBe(qaidaLessonInitialState);
    });
});
