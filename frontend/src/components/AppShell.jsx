import { useEffect, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { useTheme } from "../theme/ThemeProvider";
import { api, hasLocalMedia, resolveMediaUrl } from "../lib/api";
import NotificationBell from "./NotificationBell";
import BrandMark from "./BrandMark";

const navigation = [
  { to: "/dashboard", label: "Home", icon: "⌂", end: true },
  { to: "/discover", label: "Discover", icon: "⌕" },
  { to: "/connections", label: "Network", icon: "◎" },
  { to: "/collabs", label: "Collabs", icon: "✦" },
  { to: "/chat", label: "Chat", icon: "✉" },
  { to: "/blogs", label: "Blogs", icon: "▤" },
];

export default function AppShell() {
  const { student, logout } = useAuth();
  const { mode, toggle } = useTheme();
  const navigate = useNavigate();
  const initials = (student?.name || "S").charAt(0).toUpperCase();
  const displayName = stripRegistrationNumber(student?.name || "My profile");
  const [unreadMessages, setUnreadMessages] = useState(0);
  const [unreadCollabRequests, setUnreadCollabRequests] = useState(false);
  const [collapsed, setCollapsed] = useState(() => {
    try { return localStorage.getItem("connect_sidebar_collapsed") === "true"; }
    catch { return false; }
  });

  const toggleSidebar = () => {
    setCollapsed((current) => {
      const next = !current;
      try { localStorage.setItem("connect_sidebar_collapsed", String(next)); }
      catch { /* ignore storage failures */ }
      return next;
    });
  };

  useEffect(() => {
    let active = true;
    const loadUnread = () => {
      api.get("/chat/unread")
        .then((count) => active && setUnreadMessages(Number(count) || 0))
        .catch(() => {});
    };
    loadUnread();
    const onChatActivity = () => loadUnread();
    window.addEventListener("connect:chat-unread", onChatActivity);
    return () => {
      active = false;
      window.removeEventListener("connect:chat-unread", onChatActivity);
    };
  }, []);

  useEffect(() => {
    const onCollabActivity = (event) => setUnreadCollabRequests(Boolean(event.detail?.unread));
    window.addEventListener("connect:collab-activity", onCollabActivity);
    return () => window.removeEventListener("connect:collab-activity", onCollabActivity);
  }, []);

  const handleLogout = async () => {
    await logout();
    navigate("/", { replace: true });
  };

  return (
    <div className={`app-shell${collapsed ? " is-collapsed" : ""}`}>
      <aside className="app-sidebar">
        <NavBrand />
        <nav className="app-nav" aria-label="Main navigation">
          {navigation.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `app-nav__item${isActive ? " app-nav__item--active" : ""}`}
            >
              <span aria-hidden="true">{item.icon}</span>
              <span className="app-nav__label">{item.label}</span>
              {item.to === "/chat" && unreadMessages > 0 && (
                <span className="app-nav__dot" title={`${unreadMessages} unread messages`} aria-label={`${unreadMessages} unread messages`} />
              )}
              {item.to === "/collabs" && unreadCollabRequests && <span className="app-nav__dot" title="New collab request" aria-label="New collab request" />}
            </NavLink>
          ))}
        </nav>
        <div className="app-sidebar__footer">
          <button type="button" className="app-profile-link" onClick={() => navigate("/profile")}>
            <Avatar student={student} initials={initials} size="md" />
            <span className="app-profile-link__text">
              <strong title={displayName}>{displayName}</strong>
              <small>VIT-AP student</small>
            </span>
          </button>
          <div className="app-sidebar__actions">
            <button type="button" className="app-collapse" onClick={toggleSidebar}
              aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
              title={collapsed ? "Expand sidebar" : "Collapse sidebar"}>
              <svg viewBox="0 0 24 24" aria-hidden="true" fill="none">
                <path d="M12.5 6 7 12l5.5 6" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" />
                <path d="M18 6l-5.5 6L18 18" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
            <button type="button" className="app-logout" onClick={handleLogout} aria-label="Sign out" title="Sign out">
              <svg viewBox="0 0 24 24" aria-hidden="true" fill="none">
                <path d="M13 4H6.5A2.5 2.5 0 0 0 4 6.5v11A2.5 2.5 0 0 0 6.5 20H13" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" />
                <path d="M10 12h10m-4-4 4 4-4 4" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
          </div>
        </div>
      </aside>

      <main className="app-main">
        <header className="app-topbar">
          <div className="app-topbar__brand"><NavBrand /></div>
          <div className="app-topbar__actions">
            <button
              className="app-theme-toggle"
              onClick={toggle}
              type="button"
              aria-label={`Switch to ${mode === "dark" ? "light" : "dark"} mode`}
            >
              <span aria-hidden="true">{mode === "dark" ? "☼" : "◐"}</span>
              {mode === "dark" ? "Light" : "Dark"}
            </button>
            <NotificationBell />
            <button type="button" className="app-topbar__avatar" aria-label="Your profile" onClick={() => navigate("/profile")}>
              <Avatar student={student} initials={initials} size="sm" />
            </button>
          </div>
        </header>
        <nav className="app-mobile-nav" aria-label="Mobile navigation">
          {navigation.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end} className={({ isActive }) => isActive ? "is-active" : ""}>
              <span aria-hidden="true">{item.icon}</span>{item.label}
              {item.to === "/chat" && unreadMessages > 0 && <span className="app-mobile-nav__dot" aria-hidden="true" />}
              {item.to === "/collabs" && unreadCollabRequests && <span className="app-mobile-nav__dot" aria-hidden="true" />}
            </NavLink>
          ))}
        </nav>
        <div className="app-content"><Outlet /></div>
      </main>
    </div>
  );
}

/** Removes a trailing roll/registration number (e.g. "23MIC7142") from a name. */
function stripRegistrationNumber(name) {
  return name.replace(/\s+\d{2}[A-Z]{2,4}\d{3,}\s*$/i, "");
}

function NavBrand() {
  return (
    <div className="app-brand" aria-label="Connect">
      <span className="app-brand__mark"><BrandMark /></span>
      <span className="app-brand__text">CONNECT</span>
    </div>
  );
}

function Avatar({ student, initials, size }) {
  return hasLocalMedia(student?.pictureUrl) ? (
    <img className={`avatar avatar--${size}`} src={resolveMediaUrl(student.pictureUrl)} alt="" referrerPolicy="no-referrer" />
  ) : (
    <span className={`avatar avatar--${size}`}>{initials}</span>
  );
}
