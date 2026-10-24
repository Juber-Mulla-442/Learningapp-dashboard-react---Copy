/**
 * Shared client side validation rules.
 *
 * <p>The sign up form and the password recovery form both check that an email address looks
 * like an email address. The rule lived in both files, so a change to it had to be made in two
 * places. It lives here now.
 */

/**
 * Tells whether a value looks like an email address.
 *
 * <p>The value is checked exactly as it is given. Callers that want a surrounding space to be
 * ignored trim the value first, which is what the two forms have always done.
 *
 * @param {string} value the value to check
 * @returns {boolean} true when the value looks like an email address
 */
export const isValidEmail = (value) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);

export default isValidEmail;
