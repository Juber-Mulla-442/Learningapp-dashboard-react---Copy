import React, { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { getApiErrorMessage } from '../../api/apiClient';
import { useAuth } from '../../context/AuthContext';

const Login = () => {
    const { login, loading, isAuthenticated } = useAuth();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState('');
    const [submitting, setSubmitting] = useState(false);
    const navigate = useNavigate();

    if (!loading && isAuthenticated) return <Navigate to="/dashboard" replace />;

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');
        if (!username.trim() || !password) {
            setError('Enter your username and password to continue.');
            return;
        }

        setSubmitting(true);
        try {
            await login({ username: username.trim(), password });
            navigate('/dashboard', { replace: true });
        } catch (requestError) {
            setError(requestError.response?.status === 401
                ? 'That username and password do not match.'
                : getApiErrorMessage(requestError));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <main className="auth-shell" id="main-content" tabIndex={-1}>
            <section className="auth-panel" aria-labelledby="login-title">
                <div className="auth-mark" aria-hidden="true">✦</div>
                <p className="auth-eyebrow">WELCOME BACK</p>
                <h1 id="login-title">Sign in</h1>
                <p className="auth-intro">Pick up where your learning journey left off.</p>

                <form className="auth-form" onSubmit={handleSubmit} noValidate>
                    <label htmlFor="login-username">Username</label>
                    <input
                        id="login-username"
                        name="username"
                        autoComplete="username"
                        value={username}
                        onChange={(event) => setUsername(event.target.value)}
                        aria-invalid={Boolean(error && !username.trim())}
                        required
                    />

                    <label htmlFor="login-password">Password</label>
                    <div className="password-field">
                        <input
                            id="login-password"
                            name="password"
                            type={showPassword ? 'text' : 'password'}
                            autoComplete="current-password"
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

                    {error && <p className="auth-error" role="alert">{error}</p>}
                    <button className="auth-submit" type="submit" disabled={submitting || loading}>
                        {submitting ? <><span className="auth-spinner" /> Signing in…</> : 'Login'}
                    </button>
                </form>

                <p className="auth-switch">Forgot your password? <Link to="/forgot-password">Reset it</Link></p>
                <p className="auth-switch">New to Learning App? <Link to="/register">Create new account</Link></p>
            </section>
        </main>
    );
};

export default Login;