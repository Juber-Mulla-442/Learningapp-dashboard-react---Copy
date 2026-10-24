import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, useLocation } from 'react-router-dom';
import ResetPassword from './ResetPassword';
import { resetPassword } from '../../api/authApi';

jest.mock('../../api/authApi', () => ({
    resetPassword: jest.fn(),
}));

const LocationProbe = () => {
    const location = useLocation();
    return <span data-testid="location">{location.pathname}</span>;
};

const renderResetPassword = (initialEntry = '/reset-password?token=abc123') =>
    render(
        <MemoryRouter
            initialEntries={[initialEntry]}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <ResetPassword />
            <LocationProbe />
        </MemoryRouter>
    );

const submitButton = () => screen.getByRole('button', { name: 'Update password' });

describe('ResetPassword', () => {
    beforeEach(() => {
        resetPassword.mockReset();
    });

    describe('rendering', () => {
        it('renders the token, password and confirm-password fields', () => {
            renderResetPassword();

            expect(screen.getByRole('heading', { name: 'Choose a new password' })).toBeInTheDocument();
            expect(screen.getByLabelText('Reset token')).toBeInTheDocument();
            expect(screen.getByLabelText('New password')).toBeInTheDocument();
            expect(screen.getByLabelText('Confirm new password')).toBeInTheDocument();
            expect(submitButton()).toBeInTheDocument();
        });

        it('pre-fills the token from the query string', () => {
            renderResetPassword();

            expect(screen.getByLabelText('Reset token')).toHaveValue('abc123');
        });

        it('leaves the token empty when the query string has no token', () => {
            renderResetPassword('/reset-password');

            expect(screen.getByLabelText('Reset token')).toHaveValue('');
        });
    });

    describe('client-side validation', () => {
        it('does not call the API when the token is missing', async () => {
            const user = userEvent.setup();
            renderResetPassword('/reset-password');

            await user.type(screen.getByLabelText('New password'), 'secret123');
            await user.type(screen.getByLabelText('Confirm new password'), 'secret123');
            await user.click(submitButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'This reset link is missing its token. Please request a new one.'
            );
            expect(resetPassword).not.toHaveBeenCalled();
        });

        it('rejects a password shorter than 8 characters', async () => {
            const user = userEvent.setup();
            renderResetPassword();

            await user.type(screen.getByLabelText('New password'), 'short7c');
            await user.type(screen.getByLabelText('Confirm new password'), 'short7c');
            await user.click(submitButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'Choose a password with at least 8 characters.'
            );
            expect(resetPassword).not.toHaveBeenCalled();
        });

        it('rejects mismatched passwords', async () => {
            const user = userEvent.setup();
            renderResetPassword();

            await user.type(screen.getByLabelText('New password'), 'secret123');
            await user.type(screen.getByLabelText('Confirm new password'), 'different123');
            await user.click(submitButton());

            expect(await screen.findByRole('alert')).toHaveTextContent(
                'The passwords do not match.'
            );
            expect(resetPassword).not.toHaveBeenCalled();
        });
    });

    describe('successful submit', () => {
        it('calls resetPassword with the token and both passwords', async () => {
            const user = userEvent.setup();
            resetPassword.mockResolvedValue({});
            renderResetPassword();

            await user.type(screen.getByLabelText('New password'), 'secret123');
            await user.type(screen.getByLabelText('Confirm new password'), 'secret123');
            await user.click(submitButton());

            expect(resetPassword).toHaveBeenCalledTimes(1);
            expect(resetPassword).toHaveBeenCalledWith({
                token: 'abc123',
                password: 'secret123',
                confirmPassword: 'secret123',
            });
            expect(await screen.findByRole('status')).toHaveTextContent(
                'Your password has been reset. You can sign in now.'
            );
        });

        it('navigates to the login screen when the go-to-sign-in button is used', async () => {
            const user = userEvent.setup();
            resetPassword.mockResolvedValue({});
            renderResetPassword();

            await user.type(screen.getByLabelText('New password'), 'secret123');
            await user.type(screen.getByLabelText('Confirm new password'), 'secret123');
            await user.click(submitButton());

            await user.click(await screen.findByRole('button', { name: 'Go to sign in' }));

            await waitFor(() =>
                expect(screen.getByTestId('location')).toHaveTextContent('/login')
            );
        });
    });

    describe('failed submit', () => {
        it('shows the API error message and keeps the form on screen', async () => {
            const user = userEvent.setup();
            resetPassword.mockRejectedValue({ response: { status: 400, data: { message: 'Reset link expired.' } } });
            renderResetPassword();

            await user.type(screen.getByLabelText('New password'), 'secret123');
            await user.type(screen.getByLabelText('Confirm new password'), 'secret123');
            await user.click(submitButton());

            expect(await screen.findByRole('alert')).toHaveTextContent('Reset link expired.');
            expect(screen.getByLabelText('New password')).toBeInTheDocument();
        });
    });
});
