import React, { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import { useAuth } from '../../context/AuthContext';
import { isValidEmail } from '../../utils/validation';

const initialFields = {
    firstName: '',
    lastName: '',
    username: '',
    email: '',
    mobileNumber: '',
    password: '',
    confirmPassword: '',
};

const Register = () => {
    const { register, loading, isAuthenticated } = useAuth();
    const [fields, setFields] = useState(initialFields);
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState('');
    const [submitting, setSubmitting] = useState(false);
    const navigate = useNavigate();

    if (!loading && isAuthenticated) return <Navigate to="/dashboard" replace />;

    const updateField = (event) => {
        setFields((current) => ({ ...current, [event.target.name]: event.target.value }));
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');
        if (Object.values(fields).some((value) => !value.trim())) {
            setError('Complete every field to create your account.');
            return;
        }
        if (!isValidEmail(fields.email)) {
            setError('Enter a valid email address.');
            return;
        }
        if (fields.password.length < 8) {
            setError('Choose a password with at least 8 characters.');
            return;
        }
        if (fields.password !== fields.confirmPassword) {
            setError('The passwords do not match.');
            return;
        }

        setSubmitting(true);
        try {
            await register(fields);
            navigate('/dashboard', { replace: true });
        } catch (requestError) {
            setError(getApiErrorMessage(requestError));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <main className="auth-shell" id="main-content" tabIndex={-1}>
            <section className="auth-panel auth-panel-wide" aria-labelledby="register-title">
                <div className="auth-mark" aria-hidden="true">✦</div>
                <p className="auth-eyebrow">START YOUR JOURNEY</p>
                <h1 id="register-title">Create account</h1>
                <p className="auth-intro">A few details and you’re ready to learn.</p>

                <form className="auth-form register-form" onSubmit={handleSubmit} noValidate>
                    <label htmlFor="firstName">First name</label>
                    <input id="firstName" name="firstName" autoComplete="given-name" value={fields.firstName} onChange={updateField} required />
                    <label htmlFor="lastName">Last name</label>
                    <input id="lastName" name="lastName" autoComplete="family-name" value={fields.lastName} onChange={updateField} required />
                    <label htmlFor="register-username">Username</label>
                    <input id="register-username" name="username" autoComplete="username" value={fields.username} onChange={updateField} required />
                    <label htmlFor="register-email">Email</label>
                    <input id="register-email" name="email" type="email" autoComplete="email" value={fields.email} onChange={updateField} required />
                    <label htmlFor="mobileNumber">Mobile number</label>
                    <input id="mobileNumber" name="mobileNumber" type="tel" autoComplete="tel" value={fields.mobileNumber} onChange={updateField} required />
                    <label htmlFor="register-password">Password</label>
                    <div className="password-field">
                        <input id="register-password" name="password" type={showPassword ? 'text' : 'password'} autoComplete="new-password" value={fields.password} onChange={updateField} required />
                        <button className="password-toggle" type="button" onClick={() => setShowPassword((visible) => !visible)} aria-label={showPassword ? 'Hide password' : 'Show password'}>
                            {showPassword ? 'Hide' : 'Show'}
                        </button>
                    </div>
                    <label htmlFor="confirmPassword">Confirm password</label>
                    <input id="confirmPassword" name="confirmPassword" type={showPassword ? 'text' : 'password'} autoComplete="new-password" value={fields.confirmPassword} onChange={updateField} required />

                    {error && <p className="auth-error register-error" role="alert">{error}</p>}
                    <button className="auth-submit register-submit" type="submit" disabled={submitting || loading}>
                        {submitting ? <><span className="auth-spinner" /> Creating account…</> : 'Create account'}
                    </button>
                </form>

                <p className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></p>
            </section>
        </main>
    );
};

export default Register;