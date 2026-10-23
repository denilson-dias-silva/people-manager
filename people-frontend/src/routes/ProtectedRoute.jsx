import { Navigate } from "react-router-dom";
import { useState, useRef } from "react";
import { getToken, logout } from "../services/authService";
import useIdleTimeout from "../hooks/useIdleTimeout";
import { IDLE_TIMEOUT, WARNING_TIMEOUT } from "../constants/appConstants";
import SessionTimeoutModal from "../components/SessionTimeoutModal";

function ProtectedRoute({ children }) {
  const token = getToken();

  const [showModal, setShowModal] = useState(false);
  const logoutTimerRef = useRef(null);

  // 🔥 Dispara quando entra em idle (antes do logout)
  useIdleTimeout(
    () => {
      setShowModal(true);

      // inicia contagem final para logout
      logoutTimerRef.current = setTimeout(() => {
        logout();
      }, WARNING_TIMEOUT);
    },
    IDLE_TIMEOUT - WARNING_TIMEOUT,
    Boolean(token)
  );

  const handleContinue = () => {
    setShowModal(false);

    if (logoutTimerRef.current) {
      clearTimeout(logoutTimerRef.current);
    }

    // força reset da atividade simulando evento
    window.dispatchEvent(new Event("mousemove"));
  };

  if (!token) {
    return <Navigate to="/" />;
  }

  return (
    <>
      {children}
      {showModal && (
        <SessionTimeoutModal onContinue={handleContinue} />
      )}
    </>
  );
}

export default ProtectedRoute;