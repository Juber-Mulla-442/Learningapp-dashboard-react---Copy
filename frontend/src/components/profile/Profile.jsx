import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const Profile = () => {
    const { user } = useAuth();
    const details = [
        ['Name', user?.name],
        ['Username', user?.username],
        ['Email', user?.email],
        ['Mobile', user?.mobile],
        ['Role', user?.role],
    ];

    return (
        <main className="profile-shell" id="main-content" tabIndex={-1}>
            <div className="profile-heading">
                <p className="auth-eyebrow">YOUR ACCOUNT</p>
                <h1>About you</h1>
            </div>
            <section className="profile-panel" aria-label="Your profile information">
                {details.map(([label, value]) => (
                    <div className="profile-row" key={label}>
                        <span>{label}</span>
                        <strong>{value || 'Not provided'}</strong>
                    </div>
                ))}
            </section>
            <Link className="profile-back" to="/dashboard">Back to dashboard</Link>
        </main>
    );
};

export default Profile;