import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import { resetPassword } from '../../api/authApi';

const ResetPassword = () => {
    const [searchParams] = useSearchParams();
    const tokenFromUrl = searchParams.get('token') || '';
    const [token, setToken] = useState(tokenFromUrl);
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState('');
    const [done, setDone] = useState(false);
    const [submitting, setSubmitting] = useState(false);
    const navigate = useNavigate();

    useEffect(() => {
        setToken(tokenFromUrl);
    }, [tokenFromUrl]);

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');
        if (!token.trim()) {
            setError('This reset link is missing its token. Please request a new one.');
            return;
        }
        if (password.length < 8) {
            setError('Choose a password with at least 8 characters.');
            return;
        }
        if (password !== confirmPassword) {
            setError('The passwords do not match.');
            return;
        }

        setSubmitting(true);
        try {
            await resetPassword({ token: token.trim(), password, confirmPassword });
            setDone(true);
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <main className="auth-shell" id="main-content" tabIndex={-1}>
            <section className="auth-panel" aria-labelledby="reset-password-title">
                <div className="auth-mark" aria-hidden="true">✦</div>
                <p className="auth-eyebrow">PASSWORD RECOVERY</p>
                <h1 id="reset-password-title">Choose a new password</h1>
                <p className="auth-intro">Set a new password for your Learning App account.</p>

                {done ? (
                    <div className="auth-form">
                        <p className="auth-success" role="status">Your password has been reset. You can sign in now.</p>
                        <button className="auth-submit" type="button" onClick={() => navigate('/login', { replace: true })}>
                            Go to sign in
                        </button>
                    </div>
                ) : (
                    <form className="auth-form" onSubmit={handleSubmit} noValidate>
                        <label htmlFor="reset-token">Reset token</label>
                        <input
                            id="reset-token"
                            name="token"
                            type="text"
                            value={token}
                            onChange={(event) => setToken(event.target.value)}
                            required
                        />

                        <label htmlFor="reset-new-password">New password</label>
                        <div className="password-field">
                            <input
                                id="reset-new-password"
                                name="password"
                                type={showPassword ? 'text' : 'password'}
                                autoComplete="new-password"
                                value={password}
                                onChange={(event) => setPassword(event.target.value)}
                                required
                            />
                            <button
                                className="password-toggle"
                                type="button"
                                onClick={() => setShowPassword((visible) => !visible)}
                                aria-label={showPassword ? 'Hide password' : 'Show password'}
                            >
                                {showPassword ? 'Hide' : 'Show'}
                            </button>
                        </div>

                        <label htmlFor="reset-confirm-password">Confirm new password</label>
                        <input
                            id="reset-confirm-password"
                            name="confirmPassword"
                            type={showPassword ? 'text' : 'password'}
                            autoComplete="new-password"
                            value={confirmPassword}
                            onChange={(event) => setConfirmPassword(event.target.value)}
                            required
                        />

                        {error && <p className="auth-error" role="alert">{error}</p>}
                        <button className="auth-submit" type="submit" disabled={submitting}>
                            {submitting ? <><span className="auth-spinner" /> Updating…</> : 'Update password'}
                        </button>
                    </form>
                )}

                <p className="auth-switch">Need a new link? <Link to="/forgot-password">Request one</Link></p>
            </section>
        </main>
    );
};

export default ResetPassword;
