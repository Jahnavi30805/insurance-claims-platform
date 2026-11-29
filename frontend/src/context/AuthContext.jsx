import { useCallback, useEffect, useState } from "react";
import api, { getApiErrorMessage } from "../services/api.js";
import { AuthContext } from "./authContext.js";

function readTokenUser(token) {
  try {
    const encodedPayload = token.split(".")[1];
    const base64 = encodedPayload.replace(/-/g, "+").replace(/_/g, "/");
    const bytes = Uint8Array.from(atob(base64), (character) => character.charCodeAt(0));
    const payload = JSON.parse(new TextDecoder().decode(bytes));

    return {
      email: payload.sub,
      role: typeof payload.role === "string" ? payload.role.toUpperCase() : "",
    };
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem("token"));
  const [user, setUser] = useState(() => {
    const storedToken = localStorage.getItem("token");
    return storedToken ? readTokenUser(storedToken) : null;
  });
  const [profileError, setProfileError] = useState(null);

  const logout = useCallback(() => {
    localStorage.removeItem("token");
    setToken(null);
    setUser(null);
    setProfileError(false);
  }, []);

  const login = useCallback((nextToken) => {
    localStorage.setItem("token", nextToken);
    setToken(nextToken);
    setUser(readTokenUser(nextToken));
    setProfileError(false);
  }, []);

  useEffect(() => {
    const handleExpired = () => logout();
    window.addEventListener("auth:expired", handleExpired);

    return () => window.removeEventListener("auth:expired", handleExpired);
  }, [logout]);

  useEffect(() => {
    if (!token) return undefined;

    let active = true;

    api.get("/auth/me")
      .then(({ data }) => {
        if (active) {
          setUser({
            ...data,
            role: typeof data.role === "string" ? data.role.toUpperCase() : data.role,
          });
        }
      })
      .catch((error) => {
        if (active && error.response?.status !== 401) {
          setProfileError(getApiErrorMessage(error, "Profile"));
        }
      });

    return () => {
      active = false;
    };
  }, [token]);

  const value = { token, user, profileError, login, logout };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
