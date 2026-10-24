import { useEffect } from 'react';

/**
 * Runs an effect whose asynchronous work may still be in flight when the component goes away.
 *
 * <p>Several screens fetch data and then write the answer into state. When the user leaves the
 * screen before the answer arrives, writing to state of an unmounted component is a mistake the
 * React console complains about. The fix each of those screens used was the same three lines:
 * keep a local `active` flag, check it before every state write, and clear it in the cleanup
 * function. That pattern is here now.
 *
 * <p>The effect receives a function that tells it whether it is still running. The effect may
 * also return a cleanup function, which is called when the effect is about to run again or when
 * the component unmounts.
 *
 * @param {(isActive: () => boolean) => (void | (() => void))} effect the effect to run
 * @param {Array} dependencies the values the effect depends on, as for React's own useEffect
 */
const useSafeEffect = (effect, dependencies) => {
    useEffect(() => {
        let active = true;
        const isActive = () => active;

        const cleanup = effect(isActive);

        return () => {
            active = false;
            if (typeof cleanup === 'function') cleanup();
        };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, dependencies);
};

export default useSafeEffect;
