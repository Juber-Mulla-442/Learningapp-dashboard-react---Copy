import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom';
import ProtectedRoute from './ProtectedRoute';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderProtectedRoute = () =>
    render(
        <MemoryRouter
            initialEntries={['/dashboard']}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <Routes>
                <Route
                    path="/dashboard"
                    element={
                        <ProtectedRoute>
                            <p>Protected content</p>
                        </ProtectedRoute>
                    }
                />
                <Route path="/login" element={<p>Sign in screen</p>} />
            </Routes>
            <LocationProbe />
        </MemoryRouter>
    );

describe('ProtectedRoute', () => {
    beforeEach(() => {
        useAuth.mockReset();
    });

    it('renders the children for an authenticated user', () => {
        useAuth.mockReturnValue({ isAuthenticated: true, loading: false });

        renderProtectedRoute();

        expect(screen.getByText('Protected content')).toBeInTheDocument();
        expect(screen.getByTestId('location')).toHaveTextContent('/dashboard');
    });

    it('redirects a signed-out user to the login screen', async () => {
        useAuth.mockReturnValue({ isAuthenticated: false, loading: false });

        renderProtectedRoute();

        await waitFor(() =>
            expect(screen.getByTestId('location')).toHaveTextContent('/login')
        );
        expect(screen.getByText('Sign in screen')).toBeInTheDocument();
        expect(screen.queryByText('Protected content')).not.toBeInTheDocument();
    });

    it('shows the session check message while the auth state is still loading', () => {
        useAuth.mockReturnValue({ isAuthenticated: false, loading: true });

        renderProtectedRoute();

        expect(screen.getByText('Checking your session…')).toBeInTheDocument();
        expect(screen.queryByText('Protected content')).not.toBeInTheDocument();
        expect(screen.getByTestId('location')).toHaveTextContent('/dashboard');
    });

    it('shows the session check message for an authenticated user while loading', () => {
        useAuth.mockReturnValue({ isAuthenticated: true, loading: true });

        renderProtectedRoute();

        expect(screen.getByText('Checking your session…')).toBeInTheDocument();
        expect(screen.queryByText('Protected content')).not.toBeInTheDocument();
    });
});
