import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getPublishedQaidaLessons, getQaidaSections } from '../../api/qaidaApi';
import './dashboard.css';

const days = ['Sat', 'Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri'];

const tasks = [
  { id: 'practice', icon: '📖', title: 'Practice Noorani Qaida', progress: '0/1', to: '/learn/noorani-qaida' },
  { id: 'surah', icon: '🕌', title: 'Read today’s Surah', progress: '0/1', to: '/learn' },
  { id: 'exercise', icon: '✍️', title: 'Complete today’s exercise', progress: '0/1', to: '/learn/noorani-qaida' },
];

const Dashboard = () => {
  const navigate = useNavigate();

  const handleTaskClick = async (event, task) => {
    if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
    event.preventDefault();

    try {
      const sections = await getQaidaSections();
      if (task.id === 'practice') {
        for (const section of sections) {
          const lessons = await getPublishedQaidaLessons(section.id);
          if (lessons.length) {
            navigate(`/learn/noorani-qaida/${section.id}`);
            return;
          }
        }
      }

      if (task.id === 'exercise') {
        const exerciseSection = sections.find((section) => section.title === 'Reading Practice / Exercises');
        if (exerciseSection) {
          navigate(`/learn/noorani-qaida/${exerciseSection.id}`);
          return;
        }
      }
    } catch {
      navigate('/learn/noorani-qaida');
      return;
    }

    navigate(task.to);
  };

  return (
    <main className="learning-dashboard" id="main-content" tabIndex={-1}>
      <header className="dashboard-header">
        <div>
          <p className="eyebrow">YOUR LEARNING SPACE</p>
          <h1>Today</h1>
        </div>
        <div className="dashboard-stats" aria-label="Learning statistics">
          <div><span>🔥</span><strong>0</strong></div>
          <div><span className="gem">◆</span><strong>10</strong></div>
          <div><span>🏆</span><strong>0</strong></div>
        </div>
      </header>

      <section className="week-progress" aria-label="Weekly progress">
        {days.map((day, index) => (
          <div className="week-day" key={day}>
            <div className={`progress-drop ${index === 2 ? 'today' : ''}`}>
              {index < 2 ? '✓' : '•'}
            </div>
            <span>{day}</span>
          </div>
        ))}
      </section>

      <section className="hero-card">
        <div className="hero-copy">
          <span className="card-kicker">CONTINUE LEARNING</span>
          <h2>Build your learning habit</h2>
          <p>Keep your daily progress going with a short lesson.</p>
          <Link className="primary-button" to="/learn/noorani-qaida">Start learning <span>→</span></Link>
        </div>
        <div className="hero-orbit" aria-hidden="true">
          <div className="orbit-glow" />
          <div className="book-illustration">📚</div>
        </div>
      </section>

      <section className="section-block">
        <div className="section-heading">
          <h2>✨ Today’s Tasks</h2>
          <span>3 tasks</span>
        </div>
        <div className="tasks-card">
          {tasks.map((task) => (
            <Link to={task.to} onClick={(event) => handleTaskClick(event, task)} className="task-row" key={task.title}>
              <div className="task-icon">{task.icon}</div>
              <div className="task-title">{task.title}</div>
              <div className="task-progress">{task.progress}<b>›</b></div>
            </Link>
          ))}
        </div>
      </section>

      <section className="journey-card">
        <div>
          <span className="card-kicker">YOUR JOURNEY</span>
          <h2>Track your progress</h2>
          <p>Complete lessons to unlock your learning journey.</p>
        </div>
        <div className="journey-ring"><span>0%</span></div>
      </section>

      <section className="section-block ai-section">
        <div className="section-heading">
          <h2>AI Tools</h2>
        </div>
        <button className="ai-card" type="button">
          <div className="ai-icon">🎤</div>
          <div className="ai-copy">
            <h2>Speech Analyzer</h2>
            <p>Practice speaking and get helpful feedback.</p>
          </div>
          <span className="ai-arrow">›</span>
        </button>
      </section>

    </main>
  );
};

export default Dashboard;
