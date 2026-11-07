import { Navigate } from "react-router-dom";
import { useState, useRef, useEffect } from "react";
import { getToken, logout } from "../services/authService";
import { useAuth } from "../context/AuthContext";
import useIdleTimeout from "../hooks/useIdleTimeout";
import { LOGOUT_TIMEOUT, WARNING_TIMEOUT } from "../constants/appConstants";
import SessionTimeoutModal from "../components/SessionTimeoutModal";

function ProtectedRoute({ children }) {
  const { ready } = useAuth();
  const token = getToken();

  const [showModal, setShowModal] = useState(false);
  const logoutTimerRef = useRef(null);

  // 🔥 Dispara quando entra em idle (antes do logout)
  useIdleTimeout(
    () => {
      setShowModal(true);

      // inicia contagem final para logout
      logoutTimerRef.current = setTimeout(() => {
        void logout();
      }, LOGOUT_TIMEOUT);
    },
    WARNING_TIMEOUT,
    Boolean(token) && !showModal
  );

  useEffect(() => () => {
    if (logoutTimerRef.current) {
      clearTimeout(logoutTimerRef.current);
    }
  }, []);

  const handleContinue = () => {
    setShowModal(false);

    if (logoutTimerRef.current) {
      clearTimeout(logoutTimerRef.current);
      logoutTimerRef.current = null;
    }

    // força reset da atividade simulando evento
    window.dispatchEvent(new Event("mousemove"));
  };

  if (!ready) {
    return null;
  }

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