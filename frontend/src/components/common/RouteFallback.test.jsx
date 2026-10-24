import React from 'react';
import { render, screen } from '@testing-library/react';
import RouteFallback from './RouteFallback';

/**
 * The placeholder shown while a lazily loaded route component is still being
 * fetched. It has to look and read like the loading states the screens already
 * had, otherwise splitting a route out would change what the user sees.
 */
describe('RouteFallback', () => {
    it('announces that the screen is loading', () => {
        render(<RouteFallback />);

        const fallback = screen.getByRole('main');
        expect(fallback).toHaveTextContent('Loading…');
    });

    it('is a polite live region rather than an interrupting alert', () => {
        render(<RouteFallback />);

        const fallback = screen.getByRole('main');
        expect(fallback).toHaveAttribute('aria-live', 'polite');
        expect(fallback).not.toHaveAttribute('role', 'alert');
    });

    it('carries the id the skip link points at, so the link never dangles', () => {
        render(<RouteFallback />);

        expect(screen.getByRole('main')).toHaveAttribute('id', 'main-content');
    });

    it('uses the same class as the other loading screens', () => {
        render(<RouteFallback />);

        expect(screen.getByRole('main')).toHaveClass('auth-loading');
    });
});
