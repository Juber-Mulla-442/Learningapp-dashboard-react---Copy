import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Navbar from './Navbar';
import BottomNavigation from './BottomNavigation';
import HomePage from '../public/HomePage';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

/**
 * The accessibility work of this phase is the part that a screen reader and a
 * keyboard user actually meet, so it is worth pinning down in tests:
 *
 *   - a skip link that steps over the navigation bar,
 *   - two navigation landmarks that can be told apart by name,
 *   - exactly one `main` landmark per screen, with the id the skip link
 *     points at,
 *   - a focusable skip target, so that following the link really does move
 *     the keyboard focus rather than only scrolling the page.
 */
describe('accessibility landmarks', () => {
    beforeEach(() => {
        useAuth.mockReturnValue({
            isAuthenticated: true,
            role: 'USER',
            logout: jest.fn(),
        });
    });

    const renderShell = () =>
        render(
            <MemoryRouter
                initialEntries={['/']}
                future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
            >
                <Navbar />
                <HomePage />
            </MemoryRouter>
        );

    describe('the skip link', () => {
        it('is the first focusable element on the page', () => {
            renderShell();

            const skipLink = screen.getByRole('link', { name: 'Skip to main content' });
            const focusable = document.querySelectorAll(
                'a[href], button, input, select, textarea, [tabindex]:not([tabindex="-1"])'
            );

            expect(focusable[0]).toBe(skipLink);
        });

        it('points at the main region of the page', () => {
            renderShell();

            const skipLink = screen.getByRole('link', { name: 'Skip to main content' });
            expect(skipLink).toHaveAttribute('href', '#main-content');
            expect(document.querySelector('#main-content')).toBeInTheDocument();
        });

        it('can reach the main region with the keyboard', () => {
            renderShell();

            const main = document.querySelector('#main-content');
            // A fragment link only moves the keyboard focus when the target can
            // take focus, which is what `tabIndex={-1}` arranges.
            expect(main).toHaveAttribute('tabindex', '-1');
        });
    });

    describe('the navigation landmarks', () => {
        it('names the top and the bottom navigation differently', () => {
            render(
                <MemoryRouter
                    initialEntries={['/dashboard']}
                    future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
                >
                    <Navbar />
                    <BottomNavigation />
                </MemoryRouter>
            );

            // Both bars are `navigation` landmarks. Before this phase they
            // carried the same label, which left a screen reader user with two
            // identically named landmarks and no way to tell them apart.
            expect(screen.getByRole('navigation', { name: 'Top navigation' })).toBeInTheDocument();
            expect(screen.getByRole('navigation', { name: 'Bottom navigation' })).toBeInTheDocument();
        });

        it('still names the top navigation by its role, not by a label', () => {
            render(
                <MemoryRouter
                    initialEntries={['/']}
                    future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
                >
                    <Navbar />
                </MemoryRouter>
            );

            expect(screen.getByRole('navigation')).toBeInTheDocument();
        });
    });

    describe('the main region', () => {
        it('is a single main landmark on the page', () => {
            renderShell();

            expect(screen.getAllByRole('main')).toHaveLength(1);
        });

        it('is the element the skip link points at', () => {
            renderShell();

            const main = screen.getByRole('main');
            expect(main).toHaveAttribute('id', 'main-content');
        });
    });
});
