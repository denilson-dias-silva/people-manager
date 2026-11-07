import { createContext, useContext, useEffect, useState } from "react";
import { refreshTokenRequest, removeTokens, setToken } from "../services/authService";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    let active = true;

    const restoreSession = async () => {
      try {
        const data = await refreshTokenRequest();
        if (active) {
          setToken(data.accessToken);
          setUser(data.user);
        }
      } catch (error) {
        removeTokens();
        if (error.response?.status !== 401 && error.response?.status !== 403) {
          console.error("Não foi possível restaurar a sessão.", error);
        }
      } finally {
        if (active) setReady(true);
      }
    };

    restoreSession();
    return () => {
      active = false;
    };
  }, []);

  return (
    <AuthContext.Provider value={{ user, setUser, ready }}>
      {children}
    </AuthContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth deve ser usado dentro de AuthProvider");
  }

  return context;
}