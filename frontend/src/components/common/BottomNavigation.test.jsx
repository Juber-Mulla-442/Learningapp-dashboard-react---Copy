import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import BottomNavigation from './BottomNavigation';

const renderBottomNavigation = (pathname = '/dashboard') =>
    render(
        <MemoryRouter
            initialEntries={[pathname]}
            future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
        >
            <BottomNavigation />
        </MemoryRouter>
    );

const tabs = ['Today', 'Learn', 'Coach', 'Discover', 'Progress'];

describe('BottomNavigation', () => {
    describe('structure', () => {
        it('renders the mobile navigation bar with every tab', () => {
            renderBottomNavigation();

            const nav = screen.getByRole('navigation', { name: 'Bottom navigation' });
            expect(nav).toBeInTheDocument();
            expect(nav).toHaveClass('bottom-nav');

            tabs.forEach((label) => {
                expect(screen.getByRole('link', { name: new RegExp(label) })).toBeInTheDocument();
            });
        });

        it('links each tab to its route', () => {
            renderBottomNavigation();

            expect(screen.getByRole('link', { name: /Today/ })).toHaveAttribute('href', '/dashboard');
            expect(screen.getByRole('link', { name: /Learn/ })).toHaveAttribute('href', '/learn');
            expect(screen.getByRole('link', { name: /Coach/ })).toHaveAttribute('href', '/coach');
            expect(screen.getByRole('link', { name: /Discover/ })).toHaveAttribute('href', '/discover');
            expect(screen.getByRole('link', { name: /Progress/ })).toHaveAttribute('href', '/progress');
        });

        it('renders all five tabs regardless of the current route', () => {
            renderBottomNavigation('/coach');

            tabs.forEach((label) => {
                expect(screen.getByRole('link', { name: new RegExp(label) })).toBeInTheDocument();
            });
        });
    });

    describe('active tab', () => {
        it.each([
            ['/dashboard', 'Today'],
            ['/lesson', 'Today'],
            ['/learn', 'Learn'],
            ['/learn/noorani-qaida', 'Learn'],
            ['/courses', 'Learn'],
            ['/coach', 'Coach'],
            ['/discover', 'Discover'],
            ['/progress', 'Progress'],
        ])('marks %s as the %s tab', (pathname, label) => {
            renderBottomNavigation(pathname);

            const active = screen.getByRole('link', { name: new RegExp(label) });
            expect(active).toHaveAttribute('aria-current', 'page');
            expect(active).toHaveClass('active');
        });

        it('leaves every tab inactive on an unrelated route', () => {
            renderBottomNavigation('/about');

            tabs.forEach((label) => {
                expect(screen.getByRole('link', { name: new RegExp(label) })).not.toHaveAttribute(
                    'aria-current'
                );
            });
        });
    });
});
