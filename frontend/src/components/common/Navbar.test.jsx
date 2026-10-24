import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, useLocation } from 'react-router-dom';
import Navbar from './Navbar';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderNavbar = (pathname = '/') =>
    render(
        <MemoryRouter
            initialEntries={[pathname]}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <Navbar />
            <LocationProbe />
        </MemoryRouter>
    );

describe('Navbar', () => {
    let logout;

    beforeEach(() => {
        logout = jest.fn();
        useAuth.mockReset();
    });

    describe('signed-out user', () => {
        beforeEach(() => {
            useAuth.mockReturnValue({ isAuthenticated: false, role: null, logout });
        });

        it('renders the public navigation links', () => {
            renderNavbar();

            expect(screen.getByRole('link', { name: 'Home' })).toHaveAttribute('href', '/');
            expect(screen.getByRole('link', { name: 'About' })).toHaveAttribute('href', '/about');
            expect(screen.getByRole('link', { name: 'Login' })).toHaveAttribute('href', '/login');
            expect(screen.getByRole('link', { name: 'Register' })).toHaveAttribute('href', '/register');
        });

        it('does not render the signed-in links or the logout button', () => {
            renderNavbar();

            expect(screen.queryByRole('link', { name: 'Dashboard' })).not.toBeInTheDocument();
            expect(screen.queryByRole('link', { name: 'Courses' })).not.toBeInTheDocument();
            expect(screen.queryByRole('link', { name: 'Profile' })).not.toBeInTheDocument();
            expect(screen.queryByRole('button', { name: 'Logout' })).not.toBeInTheDocument();
        });
    });

    describe('signed-in user', () => {
        beforeEach(() => {
            useAuth.mockReturnValue({ isAuthenticated: true, role: 'USER', logout });
        });

        it('renders the signed-in navigation links and hides the public ones', () => {
            renderNavbar();

            expect(screen.getByRole('link', { name: 'Dashboard' })).toHaveAttribute('href', '/dashboard');
            expect(screen.getByRole('link', { name: 'Courses' })).toHaveAttribute('href', '/courses');
            expect(screen.getByRole('link', { name: 'Profile' })).toHaveAttribute('href', '/profile');
            expect(screen.queryByRole('link', { name: 'Home' })).not.toBeInTheDocument();
            expect(screen.queryByRole('link', { name: 'Register' })).not.toBeInTheDocument();
        });

        it('shows the user role', () => {
            renderNavbar();

            expect(screen.getByText('USER')).toBeInTheDocument();
        });

        it('marks the current page with aria-current', () => {
            renderNavbar('/courses');

            expect(screen.getByRole('link', { name: 'Courses' })).toHaveAttribute(
                'aria-current',
                'page'
            );
            expect(screen.getByRole('link', { name: 'Dashboard' })).not.toHaveAttribute(
                'aria-current'
            );
        });

        it('logs the user out and navigates to the login screen', async () => {
            const user = userEvent.setup();
            renderNavbar('/dashboard');

            await user.click(screen.getByRole('button', { name: 'Logout' }));

            expect(logout).toHaveBeenCalledTimes(1);
            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/login')
            );
        });
    });

    it('always renders the brand', () => {
        useAuth.mockReturnValue({ isAuthenticated: false, role: null, logout });

        renderNavbar();

        expect(screen.getByText('Darul Ilm')).toBeInTheDocument();
    });
});
