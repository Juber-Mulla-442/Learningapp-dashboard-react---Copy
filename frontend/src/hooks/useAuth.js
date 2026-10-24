/**
 * A compatibility alias for the authentication hook.
 *
 * <p>The hook itself lives in `context/AuthContext`, next to the provider that owns the state it
 * reads. It used to be reached through this file as well, which meant the same hook could be
 * imported under two different paths. The application now imports it from
 * `context/AuthContext` everywhere; this module stays so that anything outside the application
 * that still reaches for the old path keeps working.
 */
export { useAuth as default, useAuth } from '../context/AuthContext';
