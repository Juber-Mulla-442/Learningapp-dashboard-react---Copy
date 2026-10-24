import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { AuthProvider, useAuth } from '../context/AuthContext';
import useAuthAlias from './useAuth';
import * as authApi from '../api/authApi';

jest.mock('../api/authApi', () => ({
    login: jest.fn(),
    register: jest.fn(),
    getCurrentUser: jest.fn(),
}));

const Probe = () => {
    const { isAuthenticated, role, loading, user } = useAuth();
    return (
        <div>
            <span data-testid="loading">{String(loading)}</span>
            <span data-testid="authenticated">{String(isAuthenticated)}</span>
            <span data-testid="role">{role || 'none'}</span>
            <span data-testid="user">{user ? user.username : 'none'}</span>
        </div>
    );
};

const TOKEN_KEY = 'learningapp.auth.token';

describe('useAuth', () => {
    beforeEach(() => {
        window.sessionStorage.clear();
        authApi.login.mockReset();
        authApi.register.mockReset();
        authApi.getCurrentUser.mockReset();
    });

    it('throws when used outside of an AuthProvider', () => {
        const consoleError = jest.spyOn(console, 'error').mockImplementation(() => {});

        expect(() => render(<Probe />)).toThrow(
            'useAuth must be used within an AuthProvider.'
        );

        consoleError.mockRestore();
    });

    it('reports a signed-out user when there is no stored token', async () => {
        render(
            <AuthProvider>
                <Probe />
            </AuthProvider>
        );

        await waitFor(() => expect(screen.getByTestId('loading')).toHaveTextContent('false'));
        expect(screen.getByTestId('authenticated')).toHaveTextContent('false');
        expect(screen.getByTestId('role')).toHaveTextContent('none');
        expect(authApi.getCurrentUser).not.toHaveBeenCalled();
    });

    it('restores the session from a stored token', async () => {
        window.sessionStorage.setItem(TOKEN_KEY, 'stored-token');
        authApi.getCurrentUser.mockResolvedValue({ username: 'juber', role: 'USER' });

        render(
            <AuthProvider>
                <Probe />
            </AuthProvider>
        );

        await waitFor(() => expect(screen.getByTestId('loading')).toHaveTextContent('false'));
        expect(authApi.getCurrentUser).toHaveBeenCalledTimes(1);
        expect(screen.getByTestId('authenticated')).toHaveTextContent('true');
        expect(screen.getByTestId('role')).toHaveTextContent('USER');
        expect(screen.getByTestId('user')).toHaveTextContent('juber');
    });

    it('clears the stored token when the stored session is rejected', async () => {
        window.sessionStorage.setItem(TOKEN_KEY, 'stale-token');
        authApi.getCurrentUser.mockRejectedValue(new Error('unauthorized'));

        render(
            <AuthProvider>
                <Probe />
            </AuthProvider>
        );

        await waitFor(() => expect(screen.getByTestId('loading')).toHaveTextContent('false'));
        expect(screen.getByTestId('authenticated')).toHaveTextContent('false');
        expect(window.sessionStorage.getItem(TOKEN_KEY)).toBeNull();
    });

    it('is also reachable through the old hook path', () => {
        // `hooks/useAuth` is kept as an alias of the canonical module, so the hook it exports
        // has to be the very same function rather than a copy of it.
        expect(useAuthAlias).toBe(useAuth);
    });
});
