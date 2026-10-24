/**
 * WCAG 2.1 AA contrast checks for the colours this phase touched.
 *
 * A contrast ratio is computed from the relative luminance of the two
 * colours:
 *
 *   L = 0.2126 * R + 0.7152 * G + 0.0722 * B
 *
 * where each channel is first linearised. The ratio between the lighter and
 * the darker of two colours is then (L1 + 0.05) / (L2 + 0.05).
 *
 * WCAG AA asks for 4.5:1 for normal-sized body text and 3:1 for large text.
 * The two colours this phase changed are both small labels, so they are held
 * to the 4.5:1 threshold.
 */
const channel = (c) => c / 255;

const linearise = (c) => {
    const v = channel(c);
    if (v <= 0.03928) return v / 12.92;
    return Math.pow((v + 0.055) / 1.055, 2.4);
};

const luminance = ([r, g, b]) =>
    0.2126 * linearise(r) + 0.7152 * linearise(g) + 0.0722 * linearise(b);

const contrast = (foreground, background) => {
    const lighter = Math.max(luminance(foreground), luminance(background));
    const darker = Math.min(luminance(foreground), luminance(background));
    return (lighter + 0.05) / (darker + 0.05);
};

const hex = (value) => [
    parseInt(value.slice(1, 3), 16),
    parseInt(value.slice(3, 5), 16),
    parseInt(value.slice(5, 7), 16),
];

const WCAG_AA_NORMAL_TEXT = 4.5;

describe('colour contrast', () => {
    describe('the colours this phase changed', () => {
        it('gives the inactive navigation tab label enough contrast', () => {
            // The label was #777187, which was 3.87:1 against the bar. It is
            // now #918aa0.
            const ratio = contrast(hex('#918aa0'), hex('#14102d'));

            expect(ratio).toBeGreaterThanOrEqual(WCAG_AA_NORMAL_TEXT);
        });

        it('gives the task count enough contrast', () => {
            // The count was #8f899f, which was 3.85:1 against the task card.
            // It is now #a29cb0.
            const ratio = contrast(hex('#a29cb0'), hex('#211b3b'));

            expect(ratio).toBeGreaterThanOrEqual(WCAG_AA_NORMAL_TEXT);
        });
    });

    describe('the colours that were left alone', () => {
        it.each([
            ['the body text', '#e6e6f3', '#0e0a1f'],
            ['the active tab label', '#ffffff', '#14102d'],
            ['the journey ring caption', '#c6bed6', '#211b3b'],
            ['the white task count', '#ffffff', '#211b3b'],
        ])('gives %s enough contrast', (_label, foreground, background) => {
            const ratio = contrast(hex(foreground), hex(background));

            expect(ratio).toBeGreaterThanOrEqual(WCAG_AA_NORMAL_TEXT);
        });
    });

    describe('the focus ring', () => {
        it('is visible against the darkest background the application uses', () => {
            // The focus ring is #c9a8f6 and it is drawn on top of whatever the
            // control sits on.
            const ratio = contrast(hex('#c9a8f6'), hex('#0e0a1f'));

            expect(ratio).toBeGreaterThanOrEqual(WCAG_AA_NORMAL_TEXT);
        });
    });
});
