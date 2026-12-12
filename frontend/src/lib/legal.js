// Acceptance is stored locally with a version so future policy changes can
// require users to agree again. This is a small, self-hosted app with no
// account-level consent record.
const KEY = "connect_terms_accepted";
const VERSION = "v1";

export function hasAcceptedTerms() {
  try {
    return localStorage.getItem(KEY) === VERSION;
  } catch {
    return false;
  }
}

export function acceptTerms() {
  try {
    localStorage.setItem(KEY, VERSION);
  } catch {
    // Storage may be unavailable; the session still works without persistence.
  }
}

export function clearTerms() {
  try {
    localStorage.removeItem(KEY);
  } catch {
    // Ignore storage failures.
  }
}
