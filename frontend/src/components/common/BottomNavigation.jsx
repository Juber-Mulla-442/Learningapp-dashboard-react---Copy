import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import '../dashboard/dashboard.css';

const tabs = [
    { id: 'today', to: '/dashboard', icon: '⌂', label: 'Today' },
    { id: 'learn', to: '/learn', icon: '📖', label: 'Learn' },
    { id: 'coach', to: '/coach', icon: '🤖', label: 'Coach' },
    { id: 'discover', to: '/discover', icon: '✦', label: 'Discover' },
    { id: 'progress', to: '/progress', icon: '◈', label: 'Progress' },
];

const BottomNavigation = () => {
    const { pathname } = useLocation();
    const activeTab = pathname === '/dashboard' || pathname === '/lesson'
        ? 'today'
        : pathname === '/learn' || pathname.startsWith('/learn/') || pathname === '/courses'
            ? 'learn'
            : pathname.startsWith('/coach')
                ? 'coach'
                : pathname.startsWith('/discover')
                    ? 'discover'
                    : pathname.startsWith('/progress')
                        ? 'progress'
                        : null;

    return (
        <nav className="bottom-nav" aria-label="Bottom navigation">
            {tabs.map((tab) => (
                <Link
                    className={`nav-item${activeTab === tab.id ? ' active' : ''}`}
                    key={tab.id}
                    to={tab.to}
                    aria-current={activeTab === tab.id ? 'page' : undefined}
                >
                    <span>{tab.icon}</span>
                    <small>{tab.label}</small>
                </Link>
            ))}
        </nav>
    );
};

export default BottomNavigation;