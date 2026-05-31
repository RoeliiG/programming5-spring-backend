// Reads the XSRF-TOKEN cookie set by Spring Security's CookieCsrfTokenRepository.
export function getCsrfToken() {
  const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
  return match ? decodeURIComponent(match[1]) : "";
}
