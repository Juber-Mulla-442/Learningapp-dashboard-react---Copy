import { nooraniQaidaReducer, nooraniQaidaInitialState } from './NooraniQaidaPage';

/**
 * The state of this screen is one situation, not four separate values: the
 * request is running, it failed, or it succeeded with a section and its
 * lessons. The reducer keeps them consistent, so the screen cannot end up
 * showing an error next to a stale list of lessons — which is exactly what
 * four independent `useState` calls allowed.
 */
describe('nooraniQaidaReducer', () => {
    const section = { id: 3, order: 3, title: 'Letters', description: 'The letters' };
    const lessons = [{ id: 7, order: 1, title: 'Lesson 1' }];

    it('starts with the request running', () => {
        expect(nooraniQaidaInitialState).toEqual({
            section: null,
            lessons: [],
            loading: true,
            error: '',
        });
    });

    it('holds the section and its lessons once the request has succeeded', () => {
        const state = nooraniQaidaReducer(nooraniQaidaInitialState, {
            type: 'loaded',
            section,
            lessons,
        });

        expect(state).toEqual({ section, lessons, loading: false, error: '' });
    });

    it('clears a previous answer when the request fails', () => {
        const loaded = nooraniQaidaReducer(nooraniQaidaInitialState, {
            type: 'loaded',
            section,
            lessons,
        });

        const failed = nooraniQaidaReducer(loaded, { type: 'failed', error: 'Server error' });

        expect(failed).toEqual({ section: null, lessons: [], loading: false, error: 'Server error' });
    });

    it('clears a previous error when the request is retried', () => {
        const failed = nooraniQaidaReducer(nooraniQaidaInitialState, {
            type: 'failed',
            error: 'Server error',
        });

        const retrying = nooraniQaidaReducer(failed, { type: 'loading' });

        expect(retrying).toEqual({ section: null, lessons: [], loading: true, error: '' });
    });

    it('ignores an action it does not know', () => {
        const state = nooraniQaidaReducer(nooraniQaidaInitialState, { type: 'something-else' });

        expect(state).toBe(nooraniQaidaInitialState);
    });
});
