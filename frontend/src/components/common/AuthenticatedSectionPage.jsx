import React from 'react';

const AuthenticatedSectionPage = ({ title }) => (
    <main className="authenticated-section-page" id="main-content" tabIndex={-1}>
        <p className="card-kicker">YOUR LEARNING SPACE</p>
        <h1>{title}</h1>
        <p>This area is coming soon.</p>
    </main>
);

export default AuthenticatedSectionPage;