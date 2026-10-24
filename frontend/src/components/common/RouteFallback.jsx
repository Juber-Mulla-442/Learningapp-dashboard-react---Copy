import React from 'react';

/**
 * The placeholder shown while a lazily loaded route component is still being
 * fetched.
 *
 * It deliberately uses the same wording and the same `role="status"` treatment
 * as the loading states the screens already had, so a route that is split out
 * looks the same while it loads as it did before it was split out.
 */
const RouteFallback = () => (
    <main className="auth-loading" id="main-content" aria-live="polite">Loading…</main>
);

export default RouteFallback;
