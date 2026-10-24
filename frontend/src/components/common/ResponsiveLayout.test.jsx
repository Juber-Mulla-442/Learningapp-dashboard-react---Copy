import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Navbar from './Navbar';
import BottomNavigation from './BottomNavigation';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

/**
 * The responsive behaviour of the navigation is implemented purely in CSS
 * (`src/components/dashboard/dashboard.css` and `src/components/common/auth.css`):
 *
 *   - `.bottom-nav` is a fixed bar shown at every width; at `min-width: 921px`
 *     it only gains rounded top corners.
 *   - `.app-navigation` shrinks at `max-width: 600px` and the `.app-role` chip
 *     is hidden entirely at `max-width: 420px`.
 *
 * Neither `BottomNavigation` nor `Navbar` reads the viewport width, uses
 * `matchMedia`, or renders a different set of elements per breakpoint, so the
 * breakpoints themselves cannot be asserted from a jsdom unit test. These
 * tests pin down the structural facts that hold at every width, which is what
 * makes the CSS-only behaviour safe to rely on.
 */
describe('responsive navigation structure', () => {
    beforeEach(() => {
        useAuth.mockReturnValue({
            isAuthenticated: true,
            role: 'USER',
            logout: jest.fn(),
        });
    });

    const renderBoth = () =>
        render(
            <MemoryRouter
                initialEntries={['/dashboard']}
                future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
            >
                <Navbar />
                <BottomNavigation />
            </MemoryRouter>
        );

    it('renders the bottom navigation bar regardless of viewport width', () => {
        renderBoth();

        const bottomNav = document.querySelector('nav.bottom-nav');
        expect(bottomNav).toBeInTheDocument();
        expect(bottomNav).toHaveAttribute('aria-label', 'Bottom navigation');
    });

    it('renders all five bottom-navigation tabs on mobile and desktop alike', () => {
        renderBoth();

        ['Today', 'Learn', 'Coach', 'Discover', 'Progress'].forEach((label) => {
            expect(screen.getByRole('link', { name: new RegExp(label) })).toBeInTheDocument();
        });
    });

    it('renders the top navigation bar with the brand and all signed-in links', () => {
        renderBoth();

        const topNav = document.querySelector('nav.app-navigation');
        expect(topNav).toBeInTheDocument();
        expect(screen.getByText('Darul Ilm')).toBeInTheDocument();
        expect(screen.getByRole('link', { name: 'Dashboard' })).toBeInTheDocument();
        expect(screen.getByRole('link', { name: 'Courses' })).toBeInTheDocument();
        expect(screen.getByRole('link', { name: 'Profile' })).toBeInTheDocument();
    });

    it('keeps the role chip in the markup, which CSS hides only below 420px', () => {
        renderBoth();

        const roleChip = document.querySelector('.app-role');
        expect(roleChip).toBeInTheDocument();
        expect(roleChip).toHaveTextContent('USER');
    });

    it('renders both navigation bars side by side on protected pages', () => {
        renderBoth();

        expect(document.querySelectorAll('nav')).toHaveLength(2);
    });
});
