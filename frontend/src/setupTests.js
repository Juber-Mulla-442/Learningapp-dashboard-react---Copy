// Registers the custom matchers from @testing-library/jest-dom, e.g.
// `expect(element).toBeInTheDocument()`.
import '@testing-library/jest-dom';

// React 18's `act` environment flag keeps `useEffect` flushes deterministic
// when components are rendered outside of `act()`.
global.IS_REACT_ACT_ENVIRONMENT = true;
