import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, useLocation } from 'react-router-dom';
import Register from './Register';
import { useAuth } from '../../context/AuthContext';

jest.mock('../../context/AuthContext', () => ({
    useAuth: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderRegister = () =>
    render(
        <MemoryRouter
            initialEntries={['/register']}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <Register />
            <LocationProbe />
        </MemoryRouter>
    );

const validFields = {
    'First name': 'Juber',
    'Last name': 'Mulla',
    Username: 'juber',
    Email: 'juber@example.com',
    'Mobile number': '9876543210',
    Password: 'secret123',
    'Confirm password': 'secret123',
};

const fillValidForm = async (user, overrides = {}) => {
    const fields = { ...validFields, ...overrides };
    for (const [label, value] of Object.entries(fields)) {
        // An empty override means "leave this field blank".
        if (value === '') continue;
        await user.type(screen.getByLabelText(label), value);
    }
};

describe('Register', () => {
    let register;

    beforeEach(() => {
        register = jest.fn();
        useAuth.mockReturnValue({ register, loading: false, isAuthenticated: false });
    });

    describe('rendering', () => {
        it('renders every field of the registration form', () => {
            renderRegister();

            expect(screen.getByRole('heading', { name: 'Create account' })).toBeInTheDocument();
            ['First name', 'Last name', 'Username', 'Email', 'Mobile number', 'Password', 'Confirm password']
                .forEach((label) => {
                    expect(screen.getByLabelText(label)).toBeInTheDocument();
                });
            expect(screen.getByRole('button', { name: 'Create account' })).toBeInTheDocument();
        });

        it('links back to the login screen', () => {
            renderRegister();

            expect(screen.getByRole('link', { name: 'Sign in' })).toHaveAttribute('href', '/login');
        });
    });

    describe('client-side validation', () => {
        it('does not call the API when the form is submitted empty', async () => {
            const user = userEvent.setup();
            renderRegister();

            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Complete every field to create your account.'
            );
            expect(register).not.toHaveBeenCalled();
        });

        it('does not call the API when a single field is left blank', async () => {
            const user = userEvent.setup();
            renderRegister();

            await fillValidForm(user, { 'Last name': '' });
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Complete every field to create your account.'
            );
            expect(register).not.toHaveBeenCalled();
        });

        it('rejects a malformed email address', async () => {
            const user = userEvent.setup();
            renderRegister();

            await fillValidForm(user, { Email: 'not-an-email' });
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter a valid email address.'
            );
            expect(register).not.toHaveBeenCalled();
        });

        it('rejects a password shorter than 8 characters', async () => {
            const user = userEvent.setup();
            renderRegister();

            await fillValidForm(user, { Password: 'short7c', 'Confirm password': 'short7c' });
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Choose a password with at least 8 characters.'
            );
            expect(register).not.toHaveBeenCalled();
        });

        it('rejects mismatched passwords', async () => {
            const user = userEvent.setup();
            renderRegister();

            await fillValidForm(user, { 'Confirm password': 'different123' });
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'The passwords do not match.'
            );
            expect(register).not.toHaveBeenCalled();
        });
    });

    describe('successful submit', () => {
        it('calls register with every field and navigates to the dashboard', async () => {
            const user = userEvent.setup();
            register.mockResolvedValue({});
            renderRegister();

            await fillValidForm(user);
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(register).toHaveBeenCalledTimes(1);
            expect(register).toHaveBeenCalledWith({
                firstName: 'Juber',
                lastName: 'Mulla',
                username: 'juber',
                email: 'juber@example.com',
                mobileNumber: '9876543210',
                password: 'secret123',
                confirmPassword: 'secret123',
            });
            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
            );
        });

        it('disables the submit button while the request is in flight', async () => {
            const user = userEvent.setup();
            let resolveRegister;
            register.mockImplementation(
                () => new Promise((resolve) => {
                    resolveRegister = resolve;
                })
            );
            renderRegister();

            await fillValidForm(user);
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('button', { name: /Creating account/ })).toBeDisabled();

            resolveRegister({});
            await waitFor(() =>
                expect(screen.getByRole('button', { name: 'Create account' })).toBeEnabled()
            );
        });
    });

    describe('failed submit', () => {
        it('shows the API error message and stays on the register screen', async () => {
            const user = userEvent.setup();
            register.mockRejectedValue({ response: { status: 400, data: { message: 'Username is taken.' } } });
            renderRegister();

            await fillValidForm(user);
            await user.click(screen.getByRole('button', { name: 'Create account' }));

            expect(await screen.findByRole('alert')).toHaveTextContent('Username is taken.');
            expect(screen.getByTestId('location')).toHaveTextContent('/register');
        });
    });

    describe('already authenticated', () => {
        it('redirects to the dashboard instead of rendering the form', async () => {
            useAuth.mockReturnValue({
                register: jest.fn(),
                loading: false,
                isAuthenticated: true,
            });
            renderRegister();

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/dashboard')
            );
            expect(screen.queryByRole('heading', { name: 'Create account' })).not.toBeInTheDocument();
        });
    });
});
