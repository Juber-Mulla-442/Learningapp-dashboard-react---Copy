import { courseListReducer, courseListInitialState } from './CourseList';

/**
 * The three pieces of state on this screen describe one situation rather
 * than three independent ones: a request is either still running, or it
 * finished with a list of courses, or it finished with an error. The reducer
 * keeps those three values consistent with each other so they cannot disagree
 * in the UI — a list shown alongside an error, for example, was a regression
 * the previous four `useState` calls allowed.
 */
describe('courseListReducer', () => {
    it('starts in the loading state', () => {
        expect(courseListReducer(courseListInitialState, { type: 'anything' })).toEqual(
            courseListInitialState
        );
    });

    it('marks the request complete with its list on success', () => {
        const state = courseListReducer(courseListInitialState, {
            type: 'loaded',
            courses: [{ id: 1, title: 'Course 1' }],
        });

        expect(state).toEqual({ courses: [{ id: 1, title: 'Course 1' }], loading: false, error: null });
    });

    it('marks the request complete with an error on failure', () => {
        const state = courseListReducer(courseListInitialState, {
            type: 'failed',
            error: 'Network Error',
        });

        expect(state).toEqual({ courses: [], loading: false, error: 'Network Error' });
    });

    it('keeps the answer it already has when a later request fails', () => {
        // The screen shows the error instead of the list, but the reducer does
        // not throw the earlier answer away, so a later success can build on
        // it without a second round trip.
        const loaded = courseListReducer(courseListInitialState, {
            type: 'loaded',
            courses: [{ id: 2, title: 'Other' }],
        });

        const failed = courseListReducer(loaded, { type: 'failed', error: 'Network Error' });

        expect(failed.courses).toEqual([{ id: 2, title: 'Other' }]);
        expect(failed.loading).toBe(false);
        expect(failed.error).toBe('Network Error');
    });
});
