import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import type { Role, User } from "@/types";
import { api, errorMessage, tokenStore, UNAUTHORIZED_EVENT, ApiError } from "@/api/client";
import { toUser, type LoginResponseDto, type UserDto } from "@/api/mappers";

/*
 * Real login against the Spring Boot backend.
 *  - login():  POST /api/auth/login  -> JWT token, saved in localStorage
 *  - on page load: if a token is saved, GET /api/auth/me to find out who is signed in
 *  - any 401 from the server signs the user out
 */
interface AuthCtx {
  user: User | null;
  ready: boolean;
  login: (email: string, password: string) => Promise<{ ok: true; role: Role } | { ok: false; error: string }>;
  logout: () => void;
}

const AuthContext = createContext<AuthCtx | null>(null);

export const homeFor = (role: Role) => (role === "MANAGER" ? "/manager" : role === "WAITER" ? "/waiter" : "/chef");

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [ready, setReady] = useState(false);

  // On first load: is there a saved token that is still valid?
  useEffect(() => {
    let cancelled = false;
    const token = tokenStore.get();
    if (!token) { setReady(true); return; }
    api.get<UserDto>("/api/auth/me")
      .then((dto) => { if (!cancelled) setUser(toUser(dto)); })
      .catch((e: unknown) => {
        // Only forget the token if the server really rejected it; a network error should not log people out.
        if (e instanceof ApiError && (e.status === 401 || e.status === 403)) tokenStore.clear();
      })
      .finally(() => { if (!cancelled) setReady(true); });
    return () => { cancelled = true; };
  }, []);

  // The server said "token no longer valid" -> go back to signed out.
  useEffect(() => {
    const onUnauthorized = () => { tokenStore.clear(); setUser(null); };
    window.addEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, onUnauthorized);
  }, []);

  const login = useCallback<AuthCtx["login"]>(async (email, password) => {
    try {
      const res = await api.post<LoginResponseDto>("/api/auth/login", { email: email.trim(), password });
      tokenStore.set(res.token);
      const u = toUser(res.user);
      setUser(u);
      return { ok: true, role: u.role };
    } catch (e) {
      return { ok: false, error: errorMessage(e) };
    }
  }, []);

  const logout = useCallback(() => { tokenStore.clear(); setUser(null); }, []);

  const value = useMemo<AuthCtx>(() => ({ user, ready, login, logout }), [user, ready, login, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
  return ctx;
}

/** Inside a role layout the user is guaranteed. */
export function useCurrentUser(): User {
  const { user } = useAuth();
  if (!user) throw new Error("No signed-in user");
  return user;
}
