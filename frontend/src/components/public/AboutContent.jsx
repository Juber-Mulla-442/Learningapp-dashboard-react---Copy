import React from 'react';

const features = [
    {
        icon: '📚',
        title: 'Structured Learning',
        description: 'Organized lessons and sections that make learning easier to follow.',
    },
    {
        icon: '🕌',
        title: 'Islamic Knowledge',
        description: 'Learning resources focused on Qur\'an, Hadith, and foundational Islamic education.',
    },
    {
        icon: '🌱',
        title: 'Step-by-Step Progress',
        description: 'Start with the basics and gradually build your knowledge.',
    },
    {
        icon: '📱',
        title: 'Accessible Learning',
        description: 'Learn from your device whenever and wherever it is convenient.',
    },
];

const AboutContent = () => (
    <>
        <header className="public-section-heading">
            <p className="public-eyebrow">OUR PURPOSE</p>
            <h2>About Darul Ilm</h2>
            <p>Darul Ilm is a learning platform designed to make Islamic learning simple, structured, and accessible.</p>
            <p>Our goal is to provide a structured learning experience where users can learn at their own pace, beginning with the fundamentals and progressing step by step.</p>
        </header>
        <div className="about-feature-grid">
            {features.map((feature) => (
                <article className="about-feature-card" key={feature.title}>
                    <span className="about-feature-icon" aria-hidden="true">{feature.icon}</span>
                    <h3>{feature.title}</h3>
                    <p>{feature.description}</p>
                </article>
            ))}
        </div>
    </>
);

export default AboutContent;