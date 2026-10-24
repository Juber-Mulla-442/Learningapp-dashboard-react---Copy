import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import { forgotPassword } from '../../api/authApi';
import { isValidEmail } from '../../utils/validation';

const ForgotPassword = () => {
    const [email, setEmail] = useState('');
    const [sent, setSent] = useState(false);
    const [error, setError] = useState('');
    const [submitting, setSubmitting] = useState(false);
    const navigate = useNavigate();

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');
        if (!email.trim()) {
            setError('Enter the email address you registered with.');
            return;
        }
        if (!isValidEmail(email.trim())) {
            setError('Enter a valid email address.');
            return;
        }

        setSubmitting(true);
        try {
            await forgotPassword(email.trim());
            setSent(true);
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <main className="auth-shell" id="main-content" tabIndex={-1}>
            <section className="auth-panel" aria-labelledby="forgot-password-title">
                <div className="auth-mark" aria-hidden="true">✦</div>
                <p className="auth-eyebrow">PASSWORD RECOVERY</p>
                <h1 id="forgot-password-title">Reset your password</h1>
                <p className="auth-intro">Enter your email address and we will send you a link to choose a new password.</p>

                {sent ? (
                    <div className="auth-form">
                        <p className="auth-success" role="status">
                            If an account exists for that email, a password reset link has been sent. Please check your inbox.
                        </p>
                        <button className="auth-submit" type="button" onClick={() => navigate('/login')}>
                            Back to sign in
                        </button>
                    </div>
                ) : (
                    <form className="auth-form" onSubmit={handleSubmit} noValidate>
                        <label htmlFor="forgot-email">Email</label>
                        <input
                            id="forgot-email"
                            name="email"
                            type="email"
                            autoComplete="email"
                            value={email}
                            onChange={(event) => setEmail(event.target.value)}
                            required
                        />

                        {error && <p className="auth-error" role="alert">{error}</p>}
                        <button className="auth-submit" type="submit" disabled={submitting}>
                            {submitting ? <><span className="auth-spinner" /> Sending…</> : 'Send reset link'}
                        </button>
                    </form>
                )}

                <p className="auth-switch">Remembered your password? <Link to="/login">Sign in</Link></p>
            </section>
        </main>
    );
};

export default ForgotPassword;
