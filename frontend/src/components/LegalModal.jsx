import { useEffect, useState } from "react";

const TABS = [
  { key: "terms", label: "Terms & Conditions" },
  { key: "privacy", label: "Privacy Policy" },
];

/** Read-only legal document viewer with an explicit accept action. */
export default function LegalModal({ open, initialTab = "terms", onClose, onAccept }) {
  const [tab, setTab] = useState(initialTab);

  useEffect(() => {
    if (!open) return undefined;
    const onKey = (event) => {
      if (event.key === "Escape") onClose?.();
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [open, onClose]);

  if (!open) return null;

  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div
        className="legal-modal"
        role="dialog"
        aria-modal="true"
        aria-label="Legal documents"
        onMouseDown={(event) => event.stopPropagation()}
      >
        <div className="legal-modal__head">
          <div>
            <p className="page-eyebrow">PLEASE READ</p>
            <h2>Connect — legal terms</h2>
          </div>
          <button type="button" className="btn btn--ghost btn--sm" onClick={onClose} aria-label="Close">✕</button>
        </div>

        <div className="legal-modal__tabs" role="tablist">
          {TABS.map((item) => (
            <button
              key={item.key}
              type="button"
              role="tab"
              aria-selected={tab === item.key}
              className={tab === item.key ? "is-active" : ""}
              onClick={() => setTab(item.key)}
            >
              {item.label}
            </button>
          ))}
        </div>

        <div className="legal-modal__body">
          {tab === "terms" ? <Terms /> : <Privacy />}
        </div>

        <div className="legal-modal__actions">
          <button type="button" className="btn btn--secondary" onClick={onClose}>Close</button>
          <button type="button" className="btn btn--primary" onClick={onAccept}>I agree</button>
        </div>
      </div>
    </div>
  );
}

function Terms() {
  return (
    <>
      <h3>1. About this website</h3>
      <p>
        Connect is an unofficial web application developed by a student of VIT-AP University.
        It is not affiliated with, endorsed by, or officially supported by VIT-AP University.
      </p>
      <h3>2. Who may use it</h3>
      <p>
        Access is limited to verified <strong>@vitapstudent.ac.in</strong> Google accounts. You must
        provide accurate profile information and are responsible for anything you post or send.
      </p>
      <h3>3. Acceptable use</h3>
      <p>
        Do not use Connect for harassment, spam, impersonation, illegal content, or anything that
        violates university rules or the law. You may not scrape, probe, or attempt to break the
        service. Misuse may result in loss of access.
      </p>
      <h3>4. Your content</h3>
      <p>
        You keep ownership of the messages, blog posts, collaboration posts and profile details you
        create. By posting, you allow other signed-in students to see the content you choose to share.
        Do not share material you do not have the right to share.
      </p>
      <h3>5. No warranty, limited liability</h3>
      <p>
        The service is provided “as is”, without guarantees of availability, accuracy or security.
        The developer is not liable for losses, disputes, or damages arising from your use of the
        site, including content or data submitted by other users.
      </p>
      <h3>6. Changes</h3>
      <p>
        These terms may be updated. If they change materially, you will be asked to accept them again
        before continuing to use the site.
      </p>
    </>
  );
}

function Privacy() {
  return (
    <>
      <h3>1. What is collected</h3>
      <p>
        When you sign in with Google, the app receives your Google account ID, verified email address,
        name and profile picture. It also stores what you add to your profile (branch, bio, skills,
        interests, clubs, visibility setting), your connections, messages, blog/collab posts and
        notifications.
      </p>
      <h3>2. How it is used</h3>
      <p>
        This data is used only to run the platform: identify you, show your profile to other students
        according to your visibility setting, and deliver messaging and collaboration features.
      </p>
      <h3>3. Storage and third parties</h3>
      <p>
        Data is stored in a self-hosted PostgreSQL database; uploaded profile pictures are stored on
        the same server. Sign-in is handled by Google, whose own policies apply to your Google account.
        The site may load fonts and fallback avatar images from third-party providers.
      </p>
      <h3>4. Your data</h3>
      <p>
        Your session token is kept in your browser. You can edit your profile and remove your profile
        picture at any time. Because this is a small student project, keep sensitive personal
        information out of the site — do not post personal addresses, phone numbers or documents.
      </p>
      <h3>5. Responsibility</h3>
      <p>
        This is an unofficial project with no institutional data protection guarantee. You choose
        what to share, and you are responsible for that content. The developer is not responsible for
        user-submitted data or for third-party services used during sign-in or page loading.
      </p>
    </>
  );
}
