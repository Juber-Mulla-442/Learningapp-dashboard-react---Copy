import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, useLocation } from 'react-router-dom';
import ForgotPassword from './ForgotPassword';
import { forgotPassword } from '../../api/authApi';

jest.mock('../../api/authApi', () => ({
    forgotPassword: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderForgotPassword = () =>
    render(
        <MemoryRouter
            initialEntries={['/forgot-password']}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <ForgotPassword />
            <LocationProbe />
        </MemoryRouter>
    );

describe('ForgotPassword', () => {
    beforeEach(() => {
        forgotPassword.mockReset();
    });

    describe('rendering', () => {
        it('renders the email field and the submit button', () => {
            renderForgotPassword();

            expect(screen.getByRole('heading', { name: 'Reset your password' })).toBeInTheDocument();
            expect(screen.getByLabelText('Email')).toBeInTheDocument();
            expect(screen.getByRole('button', { name: 'Send reset link' })).toBeInTheDocument();
        });

        it('links back to the login screen', () => {
            renderForgotPassword();

            expect(screen.getByRole('link', { name: 'Sign in' })).toHaveAttribute('href', '/login');
        });
    });

    describe('client-side validation', () => {
        it('does not call the API when the form is submitted empty', async () => {
            const user = userEvent.setup();
            renderForgotPassword();

            await user.click(screen.getByRole('button', { name: 'Send reset link' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter the email address you registered with.'
            );
            expect(forgotPassword).not.toHaveBeenCalled();
        });

        it('does not call the API for a malformed email address', async () => {
            const user = userEvent.setup();
            renderForgotPassword();

            await user.type(screen.getByLabelText('Email'), 'not-an-email');
            await user.click(screen.getByRole('button', { name: 'Send reset link' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Enter a valid email address.'
            );
            expect(forgotPassword).not.toHaveBeenCalled();
        });
    });

    describe('successful submit', () => {
        it('calls forgotPassword with the trimmed email and shows the confirmation', async () => {
            const user = userEvent.setup();
            forgotPassword.mockResolvedValue({});
            renderForgotPassword();

            await user.type(screen.getByLabelText('Email'), '  juber@example.com  ');
            await user.click(screen.getByRole('button', { name: 'Send reset link' }));

            expect(forgotPassword).toHaveBeenCalledTimes(1);
            expect(forgotPassword).toHaveBeenCalledWith('juber@example.com');
            expect(await screen.findByRole('status')).toHaveTextContent(
                'If an account exists for that email, a password reset link has been sent.'
            );
        });

        it('replaces the form with a sign-in button after the link is sent', async () => {
            const user = userEvent.setup();
            forgotPassword.mockResolvedValue({});
            renderForgotPassword();

            await user.type(screen.getByLabelText('Email'), 'juber@example.com');
            await user.click(screen.getByRole('button', { name: 'Send reset link' }));

            await screen.findByRole('button', { name: 'Back to sign in' });
            expect(screen.queryByRole('button', { name: 'Send reset link' })).not.toBeInTheDocument();
            expect(screen.queryByLabelText('Email')).not.toBeInTheDocument();
        });

        it('navigates to the login screen when the back button is used', async () => {
            const user = userEvent.setup();
            forgotPassword.mockResolvedValue({});
            renderForgotPassword();

            await user.type(screen.getByLabelText('Email'), 'juber@example.com');
            await user.click(screen.getByRole('button', { name: 'Send reset link' }));

            await user.click(await screen.findByRole('button', { name: 'Back to sign in' }));

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/login')
            );
        });
    });

    describe('failed submit', () => {
        it('shows the API error message and keeps the form on screen', async () => {
            const user = userEvent.setup();
            forgotPassword.mockRejectedValue({ response: { status: 500, data: {} } });
            renderForgotPassword();

            await user.type(screen.getByLabelText('Email'), 'juber@example.com');
            await user.click(screen.getByRole('button', { name: 'Send reset link' }));

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'The server encountered a problem. Please try again later.'
            );
            expect(screen.getByLabelText('Email')).toBeInTheDocument();
        });
    });
});
