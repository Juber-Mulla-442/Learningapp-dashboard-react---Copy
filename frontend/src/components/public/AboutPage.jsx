import React from 'react';
import AboutContent from './AboutContent';
import './publicPages.css';

const AboutPage = () => (
    <main className="public-page public-about-page" id="main-content" tabIndex={-1}>
        <section className="public-section public-about-section">
            <AboutContent />
        </section>
    </main>
);

export default AboutPage;