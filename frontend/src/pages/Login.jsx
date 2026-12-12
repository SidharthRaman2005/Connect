import { memo, useCallback, useState } from "react";
import { GoogleLogin } from "@react-oauth/google";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { useTheme } from "../theme/ThemeProvider";
import BrandMark from "../components/BrandMark";
import LegalModal from "../components/LegalModal";
import { acceptTerms, clearTerms, hasAcceptedTerms } from "../lib/legal";

const FEATURES = [
  { icon: "⌕", title: "Find your people", text: "Discover students who share your interests, skills and ambitions." },
  { icon: "✦", title: "Build together", text: "Post an opportunity or join a project, hackathon or research team." },
  { icon: "✉", title: "Stay connected", text: "Message your connections and keep every conversation in one place." },
];

/** Landing / sign-in page. The backend verifies the Google token and enforces the college-email rule. */
export default function Login() {
  const { login, isAuthenticated, loading, authError, clearAuthError } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [accepted, setAccepted] = useState(() => hasAcceptedTerms());
  const [legalOpen, setLegalOpen] = useState(false);
  const [legalTab, setLegalTab] = useState("terms");
  const { mode, toggle } = useTheme();

  const handleSuccess = useCallback(async (credentialResponse) => {
    if (!accepted) {
      setError("Please accept the Terms & Conditions and Privacy Policy first.");
      return;
    }
    setError("");
    clearAuthError();
    setSubmitting(true);
    try {
      const res = await login(credentialResponse.credential);
      acceptTerms();
      const destination = location.state?.from?.pathname;
      if (res.newAccount || !res.student.profileCompleted) {
        navigate("/onboarding", { replace: true });
      } else {
        navigate(destination || "/dashboard", { replace: true });
      }
    } catch (caught) {
      setError(caught.message || "Sign-in failed. Please try again.");
    } finally {
      setSubmitting(false);
    }
  }, [accepted, clearAuthError, location.state, login, navigate]);

  const handleError = useCallback(() => {
    setError("Google sign-in was cancelled or failed.");
  }, []);

  if (!loading && isAuthenticated && accepted) return <Navigate to="/dashboard" replace />;

  return (
    <main className="auth-page">
      <button className="theme-toggle" onClick={toggle} type="button">
        <span aria-hidden="true">{mode === "dark" ? "☼" : "◐"}</span>
        {mode === "dark" ? "Light" : "Dark"}
      </button>
      <section className="auth-card">
        <div>
          <div className="auth-brand" aria-label="Connect">
            <span className="auth-brand__mark"><BrandMark /></span>
            <span>CONNECT</span>
          </div>
          <p className="auth-eyebrow">VIT-AP COMMUNITY</p>
          <h1>Your campus.<br />Your people.</h1>
          <p className="auth-subtitle">
            Meet the people who will build what comes next. One community, made for VIT-AP.
          </p>
        </div>
        <div className="auth-aside">
          <div className="auth-action">
            <p className="form-help">Sign in with your college Google account to continue.</p>
            <div className="terms-row">
              <label className="terms-check">
                <input
                  type="checkbox"
                  checked={accepted}
                  onChange={(event) => {
                    setAccepted(event.target.checked);
                    if (event.target.checked) acceptTerms();
                    else {
                      clearTerms();
                      setError("");
                    }
                  }}
                />
                <span>I agree to the</span>
              </label>
              <button type="button" className="link-button" onClick={() => { setLegalTab("terms"); setLegalOpen(true); }}>
                Terms &amp; Conditions
              </button>
              <span className="terms-row__text">and</span>
              <button type="button" className="link-button" onClick={() => { setLegalTab("privacy"); setLegalOpen(true); }}>
                Privacy Policy
              </button>
            </div>
            <div className={`auth-google-gate${accepted ? "" : " is-disabled"}`} aria-disabled={!accepted}>
              {submitting ? (
                <p className="auth-status">Signing you in…</p>
              ) : (
                <GoogleSignInButton onSuccess={handleSuccess} onError={handleError} />
              )}
            </div>
            {!accepted && <p className="terms-help">Accept the terms above to enable sign-in.</p>}
            {(error || authError) && <p className="auth-error" role="alert">{error || authError}</p>}
            <p className="auth-hint"><span aria-hidden="true">●</span> Only verified @vitapstudent.ac.in accounts can join</p>
          </div>
          <div className="auth-features">
            {FEATURES.map((item) => (
              <div className="auth-aside__item" key={item.title}>
                <span className="auth-aside__icon" aria-hidden="true">{item.icon}</span>
                <div><strong>{item.title}</strong><span>{item.text}</span></div>
              </div>
            ))}
          </div>
        </div>
      </section>
      <p className="auth-disclaimer">
        Unofficial website developed by a student of VIT-AP University. Not affiliated with or
        endorsed by VIT-AP. Provided “as is” — by signing in you accept that user data and content
        are the user&apos;s own responsibility and are not guaranteed or managed by the developer.
      </p>
      <LegalModal
        key={legalTab}
        open={legalOpen}
        initialTab={legalTab}
        onClose={() => setLegalOpen(false)}
        onAccept={() => {
          setAccepted(true);
          acceptTerms();
          setError("");
          setLegalOpen(false);
        }}
      />
    </main>
  );
}

const GoogleSignInButton = memo(function GoogleSignInButton({ onSuccess, onError }) {
  return <GoogleLogin onSuccess={onSuccess} onError={onError} text="continue_with" theme="filled_black" shape="pill" />;
});
