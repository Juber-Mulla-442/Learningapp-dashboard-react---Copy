import { isValidEmail } from './validation';

describe('isValidEmail', () => {
    it('accepts an ordinary email address', () => {
        expect(isValidEmail('learner@example.com')).toBe(true);
    });

    it('accepts an address with a subdomain and a plus sign', () => {
        expect(isValidEmail('first.last+tag@mail.example.co.uk')).toBe(true);
    });

    it('rejects an address without an at sign', () => {
        expect(isValidEmail('learner.example.com')).toBe(false);
    });

    it('rejects an address without a domain suffix', () => {
        expect(isValidEmail('learner@example')).toBe(false);
    });

    it('rejects an address with a space in it', () => {
        expect(isValidEmail('learner @example.com')).toBe(false);
    });

    it('rejects an address without a local part', () => {
        expect(isValidEmail('@example.com')).toBe(false);
    });

    it('rejects an empty value', () => {
        expect(isValidEmail('')).toBe(false);
    });
});
