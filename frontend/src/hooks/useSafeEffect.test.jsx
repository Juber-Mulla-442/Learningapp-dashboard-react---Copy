import React, { useState } from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import useSafeEffect from './useSafeEffect';

const WritingProbe = () => {
    const [value, setValue] = useState('pending');

    useSafeEffect((isActive) => {
        Promise.resolve('answer').then((answer) => {
            if (isActive()) setValue(answer);
        });
    }, []);

    return <span data-testid="value">{value}</span>;
};

const ReportingProbe = ({ onFinish }) => {
    useSafeEffect((isActive) => {
        onFinish(isActive);
    }, []);

    return null;
};

describe('useSafeEffect', () => {
    it('writes the answer of a request that is still running', async () => {
        render(<WritingProbe />);

        await waitFor(() => expect(screen.getByTestId('value')).toHaveTextContent('answer'));
    });

    it('reports the effect as still running while the component is mounted', () => {
        let reported = null;

        render(<ReportingProbe onFinish={(isActive) => { reported = isActive; }} />);

        expect(typeof reported).toBe('function');
        expect(reported()).toBe(true);
    });

    it('reports the effect as no longer running once the component is gone', () => {
        let isActive = null;
        const { unmount } = render(<ReportingProbe onFinish={(value) => { isActive = value; }} />);

        unmount();

        expect(isActive()).toBe(false);
    });

    it('runs the cleanup function when the component is gone', () => {
        const cleanup = jest.fn();
        const Component = () => {
            useSafeEffect(() => cleanup, []);
            return null;
        };

        const { unmount } = render(<Component />);
        expect(cleanup).not.toHaveBeenCalled();

        unmount();
        expect(cleanup).toHaveBeenCalledTimes(1);
    });

    it('does not write into state after the component is gone', async () => {
        const errors = [];
        const consoleError = jest.spyOn(console, 'error').mockImplementation((...args) => {
            errors.push(args);
        });

        const { unmount } = render(<WritingProbe />);
        unmount();

        await Promise.resolve();
        await Promise.resolve();

        expect(errors).toHaveLength(0);
        consoleError.mockRestore();
    });
});
