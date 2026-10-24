/**
 * Jest configuration for the React frontend.
 *
 * The config lives here (not in package.json) so there is exactly one source
 * of truth for the test setup.
 */
module.exports = {
    // Component tests need a DOM, and the application CSS imports are handled
    // by the moduleNameMapper below.
    testEnvironment: 'jsdom',

    rootDir: '.',

    roots: ['<rootDir>/src'],

    moduleFileExtensions: ['js', 'jsx', 'json'],

    testMatch: ['<rootDir>/src/**/*.test.js', '<rootDir>/src/**/*.test.jsx'],

    setupFilesAfterEnv: ['<rootDir>/src/setupTests.js'],

    transform: {
        '^.+\\.(js|jsx)$': 'babel-jest',
    },

    // The application imports plain `.css` files, which Jest cannot parse.
    // Mapping them to a stub keeps the component imports intact.
    moduleNameMapper: {
        '\\.(css|less|sass|scss)$': '<rootDir>/src/__mocks__/styleMock.js',
    },

    // `react-router-dom` v6 ships ESM in some entry points; make sure Jest
    // transforms it rather than trying to load it as CommonJS.
    transformIgnorePatterns: ['/node_modules/(?!(react-router|react-router-dom)/)'],

    collectCoverageFrom: [
        'src/**/*.{js,jsx}',
        '!src/**/*.test.{js,jsx}',
        '!src/setupTests.js',
        '!src/__mocks__/**',
    ],

    coverageDirectory: '<rootDir>/coverage',

    clearMocks: true,
    restoreMocks: true,
};
