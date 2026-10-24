import { adminQaidaReducer, adminQaidaInitialState } from './AdminQaidaPage';

/**
 * The administration screen has two forms and two lists, and the state of one
 * always depends on the state of another: which section is selected decides
 * which lessons are shown, and whether a section is being edited decides what
 * the section form holds. Nine separate `useState` calls allowed those to
 * drift apart, so the whole screen is now one reducer and every change goes
 * through an action. These tests pin down that the reducer reaches the same
 * answers the old code did.
 */
describe('adminQaidaReducer', () => {
    const alphabet = { id: 1, order: 1, title: 'Alphabet', description: 'The letters' };
    const harakat = { id: 2, order: 2, title: 'Harakat', description: 'The vowels' };

    describe('loading the sections', () => {
        it('selects the first section when nothing was selected before', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionsLoaded',
                sections: [alphabet, harakat],
            });

            expect(state.selectedSectionId).toBe('1');
            expect(state.sections).toEqual([alphabet, harakat]);
        });

        it('keeps the section that was selected before', () => {
            const selected = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionsLoaded',
                sections: [alphabet, harakat],
            });

            const again = adminQaidaReducer(selected, {
                type: 'sectionsLoaded',
                sections: [alphabet, harakat],
            });

            expect(again.selectedSectionId).toBe('1');
        });

        it('selects the preferred section when one is given', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionsLoaded',
                sections: [alphabet, harakat],
                preferredId: 2,
            });

            expect(state.selectedSectionId).toBe('2');
        });

        it('falls back to the first section when the preferred one has gone', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionsLoaded',
                sections: [alphabet, harakat],
                preferredId: 99,
            });

            expect(state.selectedSectionId).toBe('1');
        });

        it('selects nothing when there are no sections at all', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionsLoaded',
                sections: [],
            });

            expect(state.selectedSectionId).toBe('');
        });
    });

    describe('the forms', () => {
        it('records a change to the section form', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionFormChanged',
                name: 'title',
                value: 'Letters',
            });

            expect(state.sectionForm).toEqual({ title: 'Letters', description: '', order: '' });
        });

        it('records a change to the lesson form', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'lessonFormChanged',
                name: 'published',
                value: true,
            });

            expect(state.lessonForm.published).toBe(true);
        });

        it('fills the section form with the section being edited', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionEditing',
                section: alphabet,
            });

            expect(state.editingSectionId).toBe(1);
            expect(state.sectionForm).toEqual({
                title: 'Alphabet',
                description: 'The letters',
                order: 1,
            });
        });

        it('empties the section form when the edit is cancelled', () => {
            const editing = adminQaidaReducer(adminQaidaInitialState, {
                type: 'sectionEditing',
                section: alphabet,
            });

            const reset = adminQaidaReducer(editing, { type: 'sectionFormReset' });

            expect(reset.editingSectionId).toBeNull();
            expect(reset.sectionForm).toEqual({ title: '', description: '', order: '' });
        });

        it('fills the lesson form with the lesson being edited', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'lessonEditing',
                lesson: { id: 5, title: 'Lesson', description: 'One', content: 'Body', order: 1, published: true },
            });

            expect(state.editingLessonId).toBe(5);
            expect(state.lessonForm).toEqual({
                title: 'Lesson',
                description: 'One',
                content: 'Body',
                order: 1,
                published: true,
            });
        });

        it('empties the lesson form when the edit is cancelled', () => {
            const editing = adminQaidaReducer(adminQaidaInitialState, {
                type: 'lessonEditing',
                lesson: { id: 5, title: 'Lesson', description: 'One', content: 'Body', order: 1, published: true },
            });

            const reset = adminQaidaReducer(editing, { type: 'lessonFormReset' });

            expect(reset.editingLessonId).toBeNull();
            expect(reset.lessonForm).toEqual({
                title: '',
                description: '',
                content: '',
                order: '',
                published: false,
            });
        });
    });

    describe('the messages', () => {
        it('shows an error', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'message',
                error: 'Could not save',
            });

            expect(state.error).toBe('Could not save');
            expect(state.notice).toBe('');
        });

        it('shows a notice', () => {
            const state = adminQaidaReducer(adminQaidaInitialState, {
                type: 'message',
                notice: 'Section saved.',
            });

            expect(state.notice).toBe('Section saved.');
            expect(state.error).toBe('');
        });

        it('clears both when it is sent without either', () => {
            const failed = adminQaidaReducer(adminQaidaInitialState, {
                type: 'message',
                error: 'Could not save',
            });

            const cleared = adminQaidaReducer(failed, { type: 'message' });

            expect(cleared.error).toBe('');
            expect(cleared.notice).toBe('');
        });
    });

    it('ignores an action it does not know', () => {
        const state = adminQaidaReducer(adminQaidaInitialState, { type: 'something-else' });

        expect(state).toBe(adminQaidaInitialState);
    });
});
