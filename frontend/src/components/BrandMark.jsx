export default function BrandMark() {
  return (
    <svg className="brand-mark__symbol" viewBox="0 0 100 100" aria-hidden="true" focusable="false">
      <path
        d="M27 27 46 46m27-19L54 46M27 73l19-19m27 19L54 54"
        fill="none"
        stroke="currentColor"
        strokeLinecap="round"
        strokeWidth="7"
      />
      <circle cx="27" cy="27" r="8" fill="currentColor" />
      <circle cx="73" cy="27" r="8" fill="currentColor" />
      <circle cx="27" cy="73" r="8" fill="currentColor" />
      <circle cx="73" cy="73" r="8" fill="currentColor" />
      <circle cx="50" cy="50" r="10" fill="currentColor" stroke="var(--accent)" strokeWidth="4" />
    </svg>
  );
}
