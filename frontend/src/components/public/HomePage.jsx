import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import AboutContent from './AboutContent';
import './publicPages.css';

const journeySteps = [
    ['Create an Account', 'Create your account to access the learning area.'],
    ['Start with Noorani Qaida', 'Begin with the Arabic alphabet and basic reading rules.'],
    ['Learn One Section at a Time', 'Follow the sections in order and build your foundation step by step.'],
    ['Practice', 'Repeat the examples and reading exercises regularly.'],
    ['Continue to Qur\'an', 'Continue your learning journey with Qur\'an content as it becomes available.'],
    ['Explore Hadith', 'Learn from authentic Hadith and the teachings of Prophet Muhammad ﷺ.'],
];

const HomePage = () => {
    const { isAuthenticated } = useAuth();
    const startLink = isAuthenticated ? '/learn' : '/register';
    const qaidaLink = isAuthenticated ? '/learn/noorani-qaida' : '/register';

    return (
        <main className="public-page" id="main-content" tabIndex={-1}>
            <section className="public-hero">
                <div className="public-hero-copy">
                    <p className="public-eyebrow">A THOUGHTFUL PLACE TO LEARN</p>
                    <h1>Darul Ilm</h1>
                    <p className="public-hero-subtitle">Learn. Understand. Practice.</p>
                    <p className="public-hero-description">A simple learning platform to help you build your knowledge of the Qur'an, Noorani Qaida, and Hadith step by step.</p>
                    <div className="public-hero-actions">
                        <Link className="public-button public-button-primary" to={startLink}>Start Learning <span aria-hidden="true">→</span></Link>
                        <Link className="public-button public-button-secondary" to="/login">Login</Link>
                    </div>
                </div>

                <aside className="hadith-card" aria-labelledby="hadith-title">
                    <p className="public-eyebrow">A DAILY REMINDER</p>
                    <h2 id="hadith-title">Hadith of the Day</h2>
                    <blockquote>“The best of you are those who learn the Qur'an and teach it.”</blockquote>
                    <p className="hadith-attribution">— Prophet Muhammad ﷺ</p>
                    <p className="hadith-reference">Sahih al-Bukhari, 5027</p>
                </aside>
            </section>

            <section className="public-section inside-section" aria-labelledby="inside-title">
                <header className="public-section-heading">
                    <p className="public-eyebrow">A CLEAR PATH FORWARD</p>
                    <h2 id="inside-title">What You'll Find Inside Darul Ilm</h2>
                    <p>Begin with the foundations, then continue as more learning paths become available.</p>
                </header>

                <div className="learning-path-grid">
                    <article className="public-subject-card qaida-public-card">
                        <div className="subject-card-heading">
                            <span className="subject-number">01</span>
                            <div>
                                <h3>Noorani Qaida</h3>
                                <p>Learn the foundations needed to read the Qur'an correctly.</p>
                            </div>
                        </div>
                        <p className="qaida-path-summary">14 ordered sections, from the Arabic alphabet through a review of the rules.</p>
                        <Link className="public-button public-button-primary subject-action" to={qaidaLink}>Start Noorani Qaida <span aria-hidden="true">→</span></Link>
                    </article>

                    <article className="public-subject-card coming-soon-card">
                        <span className="subject-number">02</span>
                        <h3>The Quran</h3>
                        <p>Learn and explore the Qur'an step by step.</p>
                        <span className="public-coming-label">Coming Soon</span>
                    </article>

                    <article className="public-subject-card coming-soon-card">
                        <span className="subject-number">03</span>
                        <h3>Hadith</h3>
                        <p>Explore authentic Hadith and learn from the teachings and example of Prophet Muhammad ﷺ.</p>
                        <span className="public-coming-label">Coming Soon</span>
                    </article>
                </div>
            </section>

            <section className="public-section journey-section" aria-labelledby="journey-title">
                <header className="public-section-heading">
                    <p className="public-eyebrow">SMALL STEPS, STEADY GROWTH</p>
                    <h2 id="journey-title">Your Learning Journey</h2>
                </header>
                <div className="journey-step-grid">
                    {journeySteps.map(([title, description], index) => (
                        <article className="journey-step-card" key={title}>
                            <span className="journey-step-number">Step {index + 1}</span>
                            <h3>{title}</h3>
                            <p>{description}</p>
                        </article>
                    ))}
                </div>
                <p className="journey-closing">Learn consistently, practice regularly, and grow step by step.</p>
            </section>

            <section className="public-section home-about-section" aria-label="About Darul Ilm">
                <AboutContent />
                <Link className="about-more-link" to="/about">More about Darul Ilm <span aria-hidden="true">→</span></Link>
            </section>
        </main>
    );
};

export default HomePage;