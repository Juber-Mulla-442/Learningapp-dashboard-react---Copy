import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, useLocation } from 'react-router-dom';
import Login from './Login';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderLogin = () =>
    render(
        <MemoryRouter
            initialEntries={['/login']}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <Login />
            <LocationProbe />
        </MemoryRouter>
    );

const signInButton = () => screen.getByRole('button', { name: 'Login' });

describe('Login', () => {
    let login;

    beforeEach(() => {
        login = jest.fn();
        useAuth.mockReturnValue({ login, loading: false, isAuthenticated: false });
    });

    describe('rendering', () => {
        it('renders the sign-in form with its labels and fields', () => {
            renderLogin();

            expect(screen.getByRole('heading', { name: 'Sign in' })).toBeInTheDocument();
            expect(screen.getByLabelText('Username')).toBeInTheDocument();
            expect(screen.getByLabelText('Password')).toBeInTheDocument();
            expect(screen.getByRole('button', { name: 'Login' })).toBeInTheDocument();
        });

        it('renders links to the other authentication screens', () => {
            renderLogin();

            expect(screen.getByRole('link', { name: 'Reset it' })).toHaveAttribute(
                'href',
                '/forgot-password'
            );
            expect(screen.getByRole('link', { name: 'Create new account' })).toHaveAttribute(
                'href',
                '/register'
            );
        });

        it('hides the password by default and reveals it with the toggle', async () => {
            const user = userEvent.setup();
            renderLogin();

            const password = screen.getByLabelText('Password');
            expect(password).toHaveAttribute('type', 'password');

            const toggle = screen.getByRole('button', { name: 'Show password' });
            await user.click(toggle);

            expect(password).toHaveAttribute('type', 'text');
            expect(screen.getByRole('button', { name: 'Hide password' })).toBeInTheDocument();
        });
    });

    describe('client-side validation', () => {
        it('does not call the API when the form is submitted empty', async () => {
            const user = userEvent.setup();
            renderLogin();

            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter your username and password to continue.'
            );
            expect(login).not.toHaveBeenCalled();
        });

        it('does not call the API when only the username is provided', async () => {
            const user = userEvent.setup();
            renderLogin();

            await user.type(screen.getByLabelText('Username'), 'juber');
            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter your username and password to continue.'
            );
            expect(login).not.toHaveBeenCalled();
        });

        it('does not call the API when only the password is provided', async () => {
            const user = userEvent.setup();
            renderLogin();

            await user.type(screen.getByLabelText('Password'), 'secret123');
            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter your username and password to continue.'
            );
            expect(login).not.toHaveBeenCalled();
        });

        it('treats a whitespace-only username as missing', async () => {
            const user = userEvent.setup();
            renderLogin();

            await user.type(screen.getByLabelText('Username'), '   ');
            await user.type(screen.getByLabelText('Password'), 'secret123');
            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter your username and password to continue.'
            );
            expect(login).not.toHaveBeenCalled();
        });
    });

    describe('successful submit', () => {
        it('calls login with the trimmed credentials and navigates to the dashboard', async () => {
            const user = userEvent.setup();
            login.mockResolvedValue({});
            renderLogin();

            await user.type(screen.getByLabelText('Username'), '  juber  ');
            await user.type(screen.getByLabelText('Password'), 'secret123');
            await user.click(signInButton());

            expect(login).toHaveBeenCalledTimes(1);
            expect(login).toHaveBeenCalledWith({ username: 'juber', password: 'secret123' });
            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
            );
        });

        it('disables the submit button while the request is in flight', async () => {
            const user = userEvent.setup();
            let resolveLogin;
            login.mockImplementation(
                () => new Promise((resolve) => {
                    resolveLogin = resolve;
                })
            );
            renderLogin();

            await user.type(screen.getByLabelText('Username'), 'juber');
            await user.type(screen.getByLabelText('Password'), 'secret123');
            await user.click(signInButton());

            const pending = await screen.findByRole('button', { name: /Signing in/ });
            expect(pending).toBeDisabled();

            resolveLogin({});
            await waitFor(() =>
                expect(screen.getByRole('button', { name: 'Login' })).toBeEnabled()
            );
        });
    });

    describe('failed submit', () => {
        it('shows a dedicated message when the server rejects the credentials with 401', async () => {
            const user = userEvent.setup();
            login.mockRejectedValue({ response: { status: 401, data: {} } });
            renderLogin();

            await user.type(screen.getByLabelText('Username'), 'juber');
            await user.type(screen.getByLabelText('Password'), 'wrong');
            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'That username and password do not match.'
            );
            expect(screen.getByTestId('location')).toHaveTextContent('/login');
        });

        it('shows the API error message for a server failure', async () => {
            const user = userEvent.setup();
            login.mockRejectedValue({ response: { status: 500, data: {} } });
            renderLogin();

            await user.type(screen.getByLabelText('Username'), 'juber');
            await user.type(screen.getByLabelText('Password'), 'secret123');
            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'The server encountered a problem. Please try again later.'
            );
        });

        it('shows a connection error message when the request never reaches the server', async () => {
            const user = userEvent.setup();
            login.mockRejectedValue(new Error('Network Error'));
            renderLogin();

            await user.type(screen.getByLabelText('Username'), 'juber');
            await user.type(screen.getByLabelText('Password'), 'secret123');
            await user.click(signInButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'The server could not be reached. Check your connection and try again.'
            );
        });
    });

    describe('already authenticated', () => {
        it('redirects to the dashboard instead of rendering the form', async () => {
            useAuth.mockReturnValue({
                login: jest.fn(),
                loading: false,
                isAuthenticated: true,
            });
            renderLogin();

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
            );
            expect(screen.queryByRole('heading', { name: 'Sign in' })).not.toBeInTheDocument();
        });
    });
});
