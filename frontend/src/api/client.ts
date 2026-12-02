/*
 * The only place that talks HTTP to the Spring Boot backend.
 * - Base address comes from VITE_API_URL (see .env.example), default http://localhost:8080
 * - The JWT token is kept in localStorage and sent as "Authorization: Bearer <token>"
 * - Errors are turned into a plain readable message (backend sends { message, fieldErrors })
 */
export const API_URL: string = (import.meta.env["VITE_API_URL"] as string | undefined)?.replace(/\/+$/, "") || "http://localhost:8080";

const TOKEN_KEY = "rms-token";

export const tokenStore = {
  get(): string | null {
    if (typeof window === "undefined") return null;
    try { return window.localStorage.getItem(TOKEN_KEY); } catch { return null; }
  },
  set(token: string) {
    try { window.localStorage.setItem(TOKEN_KEY, token); } catch { /* storage blocked */ }
  },
  clear() {
    try { window.localStorage.removeItem(TOKEN_KEY); } catch { /* storage blocked */ }
  },
};

/** Fired when the server says the token is no longer valid (expired, user deactivated...). */
export const UNAUTHORIZED_EVENT = "rms:unauthorized";

export class ApiError extends Error {
  status: number;
  constructor(message: string, status: number) {
    super(message);
    this.status = status;
  }
}

interface ErrorBody { message?: string; fieldErrors?: Record<string, string> }

function readableError(status: number, body: ErrorBody | null): string {
  if (body?.fieldErrors && Object.keys(body.fieldErrors).length > 0) {
    return Object.values(body.fieldErrors).join(". ");
  }
  if (body?.message) return body.message;
  if (status === 0) return `Cannot reach the server at ${API_URL}. Is the backend running?`;
  if (status === 401) return "Your session has expired. Please sign in again.";
  if (status === 403) return "You are not allowed to do this.";
  if (status >= 500) return "The server had a problem. Please try again.";
  return `Request failed (${status})`;
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = { Accept: "application/json" };
  const token = tokenStore.get();
  if (token) headers["Authorization"] = `Bearer ${token}`;
  const init: RequestInit = { method, headers };
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
    init.body = JSON.stringify(body);
  }

  let res: Response;
  try {
    res = await fetch(`${API_URL}${path}`, init);
  } catch {
    throw new ApiError(readableError(0, null), 0);
  }

  if (res.status === 204) return undefined as T;
  const text = await res.text();
  let data: unknown = null;
  if (text) { try { data = JSON.parse(text); } catch { data = null; } }

  if (!res.ok) {
    // A 401 on a normal request means the login is no longer valid. (A wrong password on /login is also 401,
    // but that has no token yet, so we do not treat it as "session expired".)
    if (res.status === 401 && token && typeof window !== "undefined") {
      window.dispatchEvent(new Event(UNAUTHORIZED_EVENT));
    }
    throw new ApiError(readableError(res.status, data as ErrorBody | null), res.status);
  }
  return data as T;
}

export const api = {
  get: <T>(path: string) => request<T>("GET", path),
  post: <T>(path: string, body?: unknown) => request<T>("POST", path, body ?? {}),
  put: <T>(path: string, body: unknown) => request<T>("PUT", path, body),
  patch: <T>(path: string, body?: unknown) => request<T>("PATCH", path, body ?? {}),
  delete: <T>(path: string) => request<T>("DELETE", path),
};

export const errorMessage = (e: unknown): string => (e instanceof Error ? e.message : "Something went wrong");
