import { useEffect } from "react";
import AppRoutes from "./routes/AppRoutes";
import { clearLegacyTokens, removeTokens } from "./services/authService";

const LOGOUT_EVENT_KEY = "logout";

function App() {
  useEffect(() => {
    clearLegacyTokens();

    const handleStorage = (event) => {
      if (event.key === LOGOUT_EVENT_KEY) {
        removeTokens();
        window.location.href = "/login";
      }
    };

    window.addEventListener("storage", handleStorage);
    return () => window.removeEventListener("storage", handleStorage);
  }, []);

  return <AppRoutes />;
}

export default App;
