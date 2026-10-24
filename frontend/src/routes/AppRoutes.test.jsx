import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, useLocation } from 'react-router-dom';
import AppRoutes from './AppRoutes';
import { useAuth } from '../context/AuthContext';
import { getCourses } from '../api/coursesApi';
import { getQaidaSections, getPublishedQaidaLessons, getAdminQaidaLessons, getQaidaSection, getPublishedQaidaLesson } from '../api/qaidaApi';

jest.mock('../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

jest.mock('../api/coursesApi', () => ({
    getCourses: jest.fn(),
}));

jest.mock('../api/qaidaApi', () => ({
    getQaidaSections: jest.fn(),
    getQaidaSection: jest.fn(),
    getPublishedQaidaLessons: jest.fn(),
    getPublishedQaidaLesson: jest.fn(),
    getAdminQaidaLessons: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderRoutes = (pathname) =>
    render(
        <MemoryRouter
            initialEntries={[pathname]}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <AppRoutes />
            <LocationProbe />
        </MemoryRouter>
    );

const signedOut = { isAuthenticated: false, role: null, loading: false, user: null, login: jest.fn(), register: jest.fn(), logout: jest.fn() };
const signedIn = { isAuthenticated: true, role: 'USER', loading: false, user: { name: 'Juber', username: 'juber', role: 'USER' }, login: jest.fn(), register: jest.fn(), logout: jest.fn() };
const signedInAdmin = { ...signedIn, role: 'ADMIN', user: { name: 'Admin', username: 'admin', role: 'ADMIN' } };

/**
 * Most of the route screens are loaded with `React.lazy`, so they arrive after
 * the first render rather than with it. `findByRole` waits for them, but its
 * default timeout of one second is tight on a machine that is running the
 * whole suite at once: resolving a lazy import has to go through the module
 * registry, and the first resolution of a given module is the slowest one.
 * The longer timeout below removes that timing luck from the result.
 */
const findRouteHeading = (name) =>
    screen.findByRole('heading', { name }, { timeout: 5000 });

describe('AppRoutes', () => {
    beforeEach(() => {
        getCourses.mockResolvedValue([]);
        getQaidaSections.mockResolvedValue([]);
        getQaidaSection.mockResolvedValue(null);
        getPublishedQaidaLessons.mockResolvedValue([]);
        getPublishedQaidaLesson.mockResolvedValue(null);
        getAdminQaidaLessons.mockResolvedValue([]);
    });

    describe('public routes', () => {
        it('renders the home page at the root path', () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/');

            expect(screen.getByRole('heading', { name: 'Darul Ilm' })).toBeInTheDocument();
            expect(screen.getByTestId('location')).toHaveTextContent('/');
        });

        it('renders the about page', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/about');

            // The about page is loaded lazily, so it arrives after the first
            // render rather than with it.
            expect(await findRouteHeading('About Darul Ilm')).toBeInTheDocument();
        });

        it('renders the login page for a signed-out user', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/login');

            expect(await findRouteHeading('Sign in')).toBeInTheDocument();
        });

        it('renders the register page', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/register');

            expect(await findRouteHeading('Create account')).toBeInTheDocument();
        });

        it('renders the forgot-password page', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/forgot-password');

            expect(await findRouteHeading('Reset your password')).toBeInTheDocument();
        });

        it('renders the reset-password page', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/reset-password');

            expect(await findRouteHeading('Choose a new password')).toBeInTheDocument();
        });
    });

    describe('protected routes for a signed-out user', () => {
        it.each([
            ['/dashboard', 'Sign in'],
            ['/courses', 'Sign in'],
            ['/learn', 'Sign in'],
            ['/profile', 'Sign in'],
            ['/progress', 'Sign in'],
        ])('redirects %s to the login screen', async (pathname, heading) => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes(pathname);

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/login')
            );
            expect(await findRouteHeading(heading)).toBeInTheDocument();
        });
    });

    describe('protected routes for a signed-in user', () => {
        it('renders the dashboard', async () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/dashboard');

            expect(await findRouteHeading('Today')).toBeInTheDocument();
            expect(screen.getByTestId('location')).toHaveTextContent('/dashboard');
        });

        it('renders the profile page', async () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/profile');

            expect(await findRouteHeading('About you')).toBeInTheDocument();
        });

        it('renders the learn page', async () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/learn');

            expect(await findRouteHeading('Learn')).toBeInTheDocument();
        });

        it.each([
            ['/coach', 'Coach'],
            ['/discover', 'Discover'],
            ['/progress', 'Progress'],
        ])('renders the %s section page', (pathname, title) => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes(pathname);

            expect(screen.getByRole('heading', { name: title })).toBeInTheDocument();
        });

        it('renders the lesson player', async () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/lesson');

            expect(await findRouteHeading('Lesson Player')).toBeInTheDocument();
        });

        it('renders the bottom navigation alongside the protected page', () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/dashboard');

            // The top Navbar and the BottomNavigation are two distinct landmarks:
            // they are named "Top navigation" and "Bottom navigation" so that a
            // screen reader user can tell them apart.
            const topNav = screen.getByRole('navigation', { name: 'Top navigation' });
            const bottomNav = screen.getByRole('navigation', { name: 'Bottom navigation' });
            expect(topNav).toBeInTheDocument();
            expect(bottomNav).toBeInTheDocument();
            expect(bottomNav).toHaveClass('bottom-nav');
            expect(screen.getByRole('link', { name: /Today/ })).toBeInTheDocument();
        });
    });

    describe('admin route', () => {
        it('renders the admin page for an ADMIN user', async () => {
            useAuth.mockReturnValue(signedInAdmin);
            getQaidaSections.mockResolvedValue([
                { id: 1, order: 1, title: 'Alphabet', description: 'The letters' },
            ]);
            renderRoutes('/admin/qaida');

            expect(await findRouteHeading('Noorani Qaida')).toBeInTheDocument();
            // Let the admin page's section/lesson requests settle so their
            // state updates happen inside `act`.
            await waitFor(() => expect(getAdminQaidaLessons).toHaveBeenCalledWith('1'));
        });

        it('redirects a non-admin user to the dashboard', async () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/admin/qaida');

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
            );
            expect(await findRouteHeading('Today')).toBeInTheDocument();
        });

        it('redirects a signed-out user to the login screen', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/admin/qaida');

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/login')
            );
        });
    });

    describe('catch-all route', () => {
        it('redirects an unknown path to the dashboard for a signed-in user', async () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/this-route-does-not-exist');

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
            );
        });

        it('redirects an unknown path to the login screen for a signed-out user', async () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/this-route-does-not-exist');

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/login')
            );
        });
    });

    describe('navbar', () => {
        it('shows the public links for a signed-out user', () => {
            useAuth.mockReturnValue(signedOut);
            renderRoutes('/');

            expect(screen.getByRole('link', { name: 'Home' })).toBeInTheDocument();
            expect(screen.getByRole('link', { name: 'Register' })).toBeInTheDocument();
        });

        it('shows the signed-in links for a signed-in user', () => {
            useAuth.mockReturnValue(signedIn);
            renderRoutes('/dashboard');

            expect(screen.getByRole('link', { name: 'Courses' })).toBeInTheDocument();
            expect(screen.getByRole('link', { name: 'Profile' })).toBeInTheDocument();
        });
    });
});
