import React from 'react';
import { Link } from 'react-router-dom';
import './learning.css';

const LearnPage = () => (
    <main className="learn-page" id="main-content" tabIndex={-1}>
        <header className="learn-heading">
            <p className="learn-eyebrow">YOUR LEARNING LIBRARY</p>
            <h1>Learn</h1>
            <p className="learn-intro">Choose a subject to continue.</p>
        </header>

        <section className="learn-subjects" aria-label="Learning subjects">
            <Link className="learn-subject-card noorani-card" to="/learn/noorani-qaida">
                <span className="learn-subject-mark" aria-hidden="true">01</span>
                <span className="learn-subject-copy">
                    <strong>Noorani Qaida</strong>
                    <small>Explore the learning sections</small>
                </span>
                <span className="learn-arrow" aria-hidden="true">→</span>
            </Link>

            <article className="learn-subject-card coming-card" aria-label="The Quran, Coming Soon">
                <span className="learn-subject-mark" aria-hidden="true">02</span>
                <span className="learn-subject-copy">
                    <strong>The Quran</strong>
                    <small>Coming Soon</small>
                </span>
                <span className="coming-label">Coming Soon</span>
            </article>

            <article className="learn-subject-card coming-card" aria-label="Hadith, Coming Soon">
                <span className="learn-subject-mark" aria-hidden="true">03</span>
                <span className="learn-subject-copy">
                    <strong>Hadith</strong>
                    <small>Coming Soon</small>
                </span>
                <span className="coming-label">Coming Soon</span>
            </article>
        </section>
    </main>
);

export default LearnPage;