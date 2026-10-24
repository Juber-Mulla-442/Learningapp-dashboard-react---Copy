import React, { Suspense, lazy } from 'react';
import { render, screen, cleanup } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import AppRoutes from './AppRoutes';
import RouteFallback from '../components/common/RouteFallback';
import { useAuth } from '../context/AuthContext';

/**
 * The route screens are fetched the first time they are visited. These tests
 * pin down that the splitting actually happens: the module of a screen that
 * has not been visited yet must not have been loaded.
 *
 * They also pin down the thing that is easy to break: a screen that is loaded
 * late must still render exactly what it rendered before it was split out.
 */

// `jest.mock` factories run the first time the module is actually required,
// so the array below records exactly when a route module was pulled in. The
// variable name has to start with "mock" for Jest to allow the factory to
// close over it.
//
// The array is never emptied. A module is required only once for the whole
// test file, so emptying it would lose the record of that one load. The
// single test that checks the order therefore walks through the routes in
// one go, and each assertion is about everything that has been loaded up to
// that point.
const mockLoadedModules = [];

jest.mock('../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

jest.mock('../components/public/AboutPage', () => {
    mockLoadedModules.push('about');
    return {
        __esModule: true,
        default: () => require('react').createElement('div', null, 'About screen'),
    };
});

jest.mock('../components/dashboard/Dashboard', () => {
    mockLoadedModules.push('dashboard');
    return {
        __esModule: true,
        default: () => require('react').createElement('div', null, 'Dashboard screen'),
    };
});

jest.mock('../components/courses/CourseList', () => {
    mockLoadedModules.push('courses');
    return {
        __esModule: true,
        default: () => require('react').createElement('div', null, 'Courses screen'),
    };
});

const signedOut = { isAuthenticated: false, role: null, loading: false, user: null, login: jest.fn(), register: jest.fn(), logout: jest.fn() };
const signedIn = { isAuthenticated: true, role: 'USER', loading: false, user: { name: 'Juber', username: 'juber', role: 'USER' }, login: jest.fn(), register: jest.fn(), logout: jest.fn() };

const renderRoutes = (pathname) =>
    render(
        <MemoryRouter
            initialEntries={[pathname]}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <AppRoutes />
        </MemoryRouter>
    );

describe('lazy route loading', () => {
    beforeEach(() => {
        useAuth.mockReturnValue(signedOut);
    });

    /**
     * The order of the visits matters here and is the point of the test: the
     * landing page must not pull in any of the screens behind the other
     * routes, and visiting one route must not pull in the modules of the
     * others.
     */
    it('fetches a screen only when its own route is visited', async () => {
        // The landing page is eager, so it is on screen straight away and
        // nothing else has been fetched to draw it.
        renderRoutes('/');
        expect(screen.getByRole('heading', { name: 'Darul Ilm' })).toBeInTheDocument();
        expect(mockLoadedModules).toEqual([]);

        cleanup();

        // Visiting the about route fetches that screen and nothing else.
        renderRoutes('/about');
        expect(await screen.findByText('About screen')).toBeInTheDocument();
        expect(mockLoadedModules).toEqual(['about']);

        cleanup();

        // The dashboard is behind the sign-in check, so it is only fetched
        // once the user is signed in.
        useAuth.mockReturnValue(signedIn);
        renderRoutes('/dashboard');
        expect(await screen.findByText('Dashboard screen')).toBeInTheDocument();
        expect(mockLoadedModules).toEqual(['about', 'dashboard']);
    });

    it('keeps the navigation bar on screen while a screen is being fetched', async () => {
        useAuth.mockReturnValue(signedIn);
        renderRoutes('/courses');

        // The navigation bar sits outside the loading boundary, so it is
        // there before the screen arrives and it is still there afterwards.
        expect(screen.getByRole('navigation', { name: 'Top navigation' })).toBeInTheDocument();
        expect(await screen.findByText('Courses screen')).toBeInTheDocument();
        expect(screen.getByRole('navigation', { name: 'Top navigation' })).toBeInTheDocument();
    });
});

describe('the loading placeholder', () => {
    it('is shown while a screen is still being fetched', () => {
        // A component that never resolves stands in for a screen whose chunk
        // is still on its way.
        const NeverArrives = lazy(() => new Promise(() => {}));

        render(
            <Suspense fallback={<RouteFallback />}>
                <NeverArrives />
            </Suspense>
        );

        expect(screen.getByText('Loading…')).toBeInTheDocument();
    });

    it('is replaced by the screen once it arrives', async () => {
        const Arriving = lazy(() =>
            Promise.resolve({ __esModule: true, default: () => <div>Arrived screen</div> })
        );

        render(
            <Suspense fallback={<RouteFallback />}>
                <Arriving />
            </Suspense>
        );

        expect(await screen.findByText('Arrived screen')).toBeInTheDocument();
        expect(screen.queryByText('Loading…')).not.toBeInTheDocument();
    });
});
