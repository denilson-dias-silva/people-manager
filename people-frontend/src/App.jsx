import { useEffect } from "react";
import AppRoutes from "./routes/AppRoutes";

const LOGOUT_EVENT_KEY = "logout";

function App() {
  useEffect(() => {
    const handleStorage = (event) => {
      if (event.key === LOGOUT_EVENT_KEY) {
        window.location.href = "/login";
      }
    };

    window.addEventListener("storage", handleStorage);
    return () => window.removeEventListener("storage", handleStorage);
  }, []);

  return <AppRoutes />;
}

export default App;
