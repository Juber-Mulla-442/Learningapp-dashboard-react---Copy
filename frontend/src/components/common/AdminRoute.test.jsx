import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom';
import AdminRoute from './AdminRoute';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderAdminRoute = () =>
    render(
        <MemoryRouter
            initialEntries={['/admin/qaida']}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <Routes>
                <Route
                    path="/admin/qaida"
                    element={
                        <AdminRoute>
                            <p>Admin content</p>
                        </AdminRoute>
                    }
                />
                <Route path="/dashboard" element={<p>Dashboard screen</p>} />
            </Routes>
            <LocationProbe />
        </MemoryRouter>
    );

describe('AdminRoute', () => {
    beforeEach(() => {
        useAuth.mockReset();
    });

    it('renders the children for a user with the ADMIN role', () => {
        useAuth.mockReturnValue({ role: 'ADMIN', loading: false });

        renderAdminRoute();

        expect(screen.getByText('Admin content')).toBeInTheDocument();
        expect(screen.getByTestId('location')).toHaveTextContent('/admin/qaida');
    });

    it('redirects a non-admin user to the dashboard', async () => {
        useAuth.mockReturnValue({ role: 'USER', loading: false });

        renderAdminRoute();

        await waitFor(() =>
            expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
        );
        expect(screen.getByText('Dashboard screen')).toBeInTheDocument();
        expect(screen.queryByText('Admin content')).not.toBeInTheDocument();
    });

    it('redirects a user with no role to the dashboard', async () => {
        useAuth.mockReturnValue({ role: null, loading: false });

        renderAdminRoute();

        await waitFor(() =>
            expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
        );
        expect(screen.queryByText('Admin content')).not.toBeInTheDocument();
    });

    it('shows the session check message while the auth state is still loading', () => {
        useAuth.mockReturnValue({ role: 'ADMIN', loading: true });

        renderAdminRoute();

        expect(screen.getByText('Checking your session…')).toBeInTheDocument();
        expect(screen.queryByText('Admin content')).not.toBeInTheDocument();
        expect(screen.getByTestId('location')).toHaveTextContent('/admin/qaida');
    });
});
